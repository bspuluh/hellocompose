package com.example.ch07.ui.list

import com.example.ch07.data.NoteEntity
import com.example.ch07.testutil.FakeNoteRepository
import com.example.ch07.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun note(
        id: Int, title: String, content: String = "", pinned: Boolean = false
    ) = NoteEntity(id, title, content, createdAt = id.toLong(), isPinned = pinned)

    // uiState memakai stateIn(WhileSubscribed): harus ada yang mengumpulkan
    private fun TestScope.start(vm: NoteListViewModel) {
        backgroundScope.launch { vm.uiState.collect { } }
        runCurrent()
    }

    @Test fun `catatan yang disematkan tampil paling atas`() = runTest {
        val vm = NoteListViewModel(FakeNoteRepository(listOf(note(1, "A"), note(2, "B", pinned = true))))
        start(vm)

        assertEquals(listOf("B", "A"), vm.uiState.value.notes.map { it.title })
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test fun `pencarian ditunda 300 ms lalu memfilter judul atau isi`() = runTest {
        val vm = NoteListViewModel(FakeNoteRepository(listOf(
            note(1, "Belanja", "susu"), note(2, "Kuliah", "bab Room"), note(3, "Ide", "aplikasi")
        )))
        start(vm)

        vm.onQueryChange("room")
        runCurrent()
        assertEquals("teks langsung tampil di TextField", "room", vm.uiState.value.query)
        advanceTimeBy(299); runCurrent()
        assertEquals("belum difilter sebelum 300 ms", 3, vm.uiState.value.notes.size)

        advanceTimeBy(2); runCurrent()
        assertEquals(listOf("Kuliah"), vm.uiState.value.notes.map { it.title })
        assertTrue(vm.uiState.value.isFiltering)

        vm.onQueryChange("")           // kosong = tanpa jeda, semua tampil lagi
        runCurrent()
        assertEquals(3, vm.uiState.value.notes.size)
    }

    @Test fun `hapus menghilangkan catatan dari daftar`() = runTest {
        val target = note(1, "A")
        val repo = FakeNoteRepository(listOf(target, note(2, "B")))
        val vm = NoteListViewModel(repo)
        start(vm)

        vm.deleteNote(target); runCurrent()

        assertEquals(listOf(2), repo.current.map { it.id })
        assertEquals(listOf("B"), vm.uiState.value.notes.map { it.title })
    }

    @Test fun `sematkan memindahkan catatan ke atas`() = runTest {
        val a = note(1, "A")
        val vm = NoteListViewModel(FakeNoteRepository(listOf(a, note(2, "B"))))
        start(vm)

        vm.togglePin(a); runCurrent()

        assertEquals(listOf("A", "B"), vm.uiState.value.notes.map { it.title })
        assertTrue(vm.uiState.value.notes.first().isPinned)
    }

    // ---- Tugas 2: undo hapus ----

    @Test fun `hapus lalu batalkan mengembalikan catatan yang sama`() = runTest {
        val target = note(5, "Penting", "isi", pinned = true)
        val repo = FakeNoteRepository(listOf(target, note(6, "Lain")))
        val vm = NoteListViewModel(repo)
        start(vm)

        vm.deleteNote(target); runCurrent()
        assertEquals(target, vm.uiState.value.recentlyDeleted)
        assertEquals(listOf(6), repo.current.map { it.id })

        vm.undoDelete(); runCurrent()
        assertNull(vm.uiState.value.recentlyDeleted)
        assertTrue("id, isi, dan pin ikut kembali", target in repo.current)
        assertEquals(listOf("Penting", "Lain"), vm.uiState.value.notes.map { it.title })
    }

    @Test fun `snackbar hilang tanpa batalkan - hapus permanen`() = runTest {
        val target = note(1, "A")
        val repo = FakeNoteRepository(listOf(target))
        val vm = NoteListViewModel(repo)
        start(vm)

        vm.deleteNote(target); runCurrent()
        vm.onUndoDismissed(); runCurrent()
        vm.undoDelete(); runCurrent()   // tidak ada yang bisa dibatalkan lagi

        assertNull(vm.uiState.value.recentlyDeleted)
        assertTrue(repo.current.isEmpty())
    }

    // ---- Tugas 3: updatedAt ----

    @Test fun `menyematkan tidak mengubah updatedAt`() = runTest {
        val n = NoteEntity(1, "A", "", createdAt = 100L, updatedAt = 500L)
        val repo = FakeNoteRepository(listOf(n))
        val vm = NoteListViewModel(repo)
        start(vm)

        vm.togglePin(n); runCurrent()

        assertTrue(repo.current.single().isPinned)
        assertEquals(500L, repo.current.single().updatedAt)
    }
}
