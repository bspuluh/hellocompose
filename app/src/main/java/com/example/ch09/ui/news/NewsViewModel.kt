package com.example.ch09.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ch09.data.NewsRepository
import com.example.ch09.data.model.Article
import com.example.ch09.data.model.NewsCategory
import com.example.ch09.data.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewsUiState(
    val category: NewsCategory = NewsCategory.GENERAL,
    val query: String = "",
    val articles: List<Article> = emptyList(),
    // Muat pertama / ganti kategori: spinner besar, daftar diganti
    val isLoading: Boolean = false,
    // Tugas 3: tarik untuk memuat ulang, daftar lama tetap tampil
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
) {
    val isSearching: Boolean get() = query.isNotBlank()

    // Turunan: berhasil dimuat tapi tidak ada artikel
    val isEmpty: Boolean
        get() = !isLoading && !isRefreshing && errorMessage == null && articles.isEmpty()
}

class NewsViewModel(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewsUiState())
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    // Hanya satu permintaan aktif: permintaan baru membatalkan yang lama
    private var loadJob: Job? = null

    init {
        load(refreshing = false)
    }

    fun onCategorySelected(category: NewsCategory) {
        val current = _uiState.value
        if (category == current.category && !current.isSearching) return
        // Memilih kategori keluar dari mode pencarian
        _uiState.update { it.copy(category = category, query = "") }
        load(refreshing = false)
    }

    // Debounce: request baru dikirim 500 ms setelah pengguna berhenti mengetik,
    // supaya kuota NewsAPI gratis (100 request/hari) tidak habis per huruf.
    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        loadJob?.cancel()
        if (newQuery.isBlank()) {
            load(refreshing = false)          // kembali ke headline tanpa menunggu
        } else {
            loadJob = viewModelScope.launch {
                delay(SEARCH_DEBOUNCE_MS)
                runLoad(refreshing = false)
            }
        }
    }

    // Tombol "Coba Lagi" di layar error
    fun retry() = load(refreshing = false)

    // Tugas 3: pull-to-refresh. isLoading tetap false sehingga daftar lama
    // tidak diganti spinner; yang tampil hanya indikator tarik.
    fun refresh() = load(refreshing = true)

    private fun load(refreshing: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { runLoad(refreshing) }
    }

    private suspend fun runLoad(refreshing: Boolean) {
        _uiState.update {
            if (refreshing) it.copy(isRefreshing = true, isLoading = false, errorMessage = null)
            else it.copy(isLoading = true, isRefreshing = false, errorMessage = null, articles = emptyList())
        }
        val state = _uiState.value
        val result = if (state.isSearching) {
            repository.searchArticles(state.query.trim())
        } else {
            repository.getHeadlines(state.category)
        }
        _uiState.update { current ->
            result.fold(
                onSuccess = { articles ->
                    current.copy(isLoading = false, isRefreshing = false, articles = articles)
                },
                onFailure = { error ->
                    current.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = error.toUserMessage()
                    )
                }
            )
        }
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 500L
    }
}
