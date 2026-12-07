package com.example.ch07.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ch07.data.NoteEntity
import com.example.ch07.data.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NoteListUiState(
    val isLoading: Boolean = false,
    val notes: List<NoteEntity> = emptyList(),
    val query: String = "",
    // Catatan yang baru saja dihapus; selama tidak null, Snackbar "Batalkan" tampil
    val recentlyDeleted: NoteEntity? = null,
    // TODO [T4.6] Tambah `availableTags` dan `selectedTag`.
    val errorMessage: String? = null
) {
    // Turunan: sedang mencari atau tidak (menentukan pesan kosong)
    // TODO [T4.6] isFiltering ikut memperhitungkan selectedTag.
    val isFiltering: Boolean
        get() = query.isNotBlank()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class NoteListViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    // Teks yang sedang diketik (langsung tampil di TextField)
    private val queryText = MutableStateFlow("")
    private val recentlyDeleted = MutableStateFlow<NoteEntity?>(null)
    private val loadError = MutableStateFlow<String?>(null)

    // Query ke database ditunda 300 ms setelah pengguna berhenti mengetik
    // (debounce), dan hanya query TERBARU yang diamati (flatMapLatest).
    // Query kosong tidak ditunda: daftar penuh tampil segera.
    private val searchResults: Flow<List<NoteEntity>> = queryText
        .debounce { query -> if (query.isBlank()) 0L else 300L }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) repository.getAllNotes()
            else repository.searchNotes(query)
        }
        .catch { e ->
            loadError.value = e.message ?: "Gagal memuat catatan"
            emit(emptyList())
        }

    // UiState DITURUNKAN dari beberapa sumber (pola Chapter 6): hasil Room,
    // teks query, catatan yang baru dihapus, dan error.
    val uiState: StateFlow<NoteListUiState> = combine(
        searchResults,
        queryText,
        recentlyDeleted,
        loadError
    ) { results, query, deleted, error ->
        NoteListUiState(
            notes = results,
            query = query,
            recentlyDeleted = deleted,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteListUiState(isLoading = true)
    )

    fun onQueryChange(newQuery: String) {
        queryText.value = newQuery
    }

    // TODO [T4.6] onTagSelected(tag): ketuk tag aktif = lepas filter.

    // Hapus dulu dari database, lalu ingat catatannya supaya bisa dibatalkan
    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            recentlyDeleted.value = note
        }
    }

    // "Batalkan": masukkan kembali objek yang SAMA. Karena id-nya ikut dan DAO
    // memakai REPLACE, catatan kembali persis seperti sebelum dihapus
    // (isi, status pin, createdAt, posisi di daftar).
    fun undoDelete() {
        val note = recentlyDeleted.value ?: return
        recentlyDeleted.value = null
        viewModelScope.launch { repository.insertNote(note) }
    }

    // Snackbar hilang tanpa "Batalkan": hapusnya jadi permanen
    fun onUndoDismissed() {
        recentlyDeleted.value = null
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }
}
