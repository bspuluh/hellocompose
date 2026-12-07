package com.example.ch09

import com.example.ch09.data.model.NewsCategory
import com.example.ch09.ui.news.NewsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class NewsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = FakeNewsRepository()

    @Test
    fun init_memuatHeadlineUmum() = runTest(mainRule.dispatcher) {
        val vm = NewsViewModel(repo)
        advanceUntilIdle()
        val s = vm.uiState.value
        assertEquals(2, s.articles.size)
        assertFalse(s.isLoading)
        assertEquals(listOf(NewsCategory.GENERAL), repo.headlineCalls)
    }

    @Test
    fun gantiKategori_memuatUlang() = runTest(mainRule.dispatcher) {
        val vm = NewsViewModel(repo)
        advanceUntilIdle()
        vm.onCategorySelected(NewsCategory.SPORTS)
        advanceUntilIdle()
        assertEquals(NewsCategory.SPORTS, repo.headlineCalls.last())
    }

    @Test
    fun pencarian_didebounce_hanyaQueryTerakhirDikirim() = runTest(mainRule.dispatcher) {
        val vm = NewsViewModel(repo)
        advanceUntilIdle()
        vm.onQueryChange("a")
        advanceTimeBy(200)
        vm.onQueryChange("an")
        advanceTimeBy(200)
        vm.onQueryChange("and")
        advanceTimeBy(NewsViewModel.SEARCH_DEBOUNCE_MS - 1)
        runCurrent()
        assertTrue(repo.searchCalls.isEmpty())     // belum 500 ms sejak ketikan terakhir
        advanceUntilIdle()
        assertEquals(listOf("and"), repo.searchCalls)
        assertEquals(1, vm.uiState.value.articles.size)
    }

    @Test
    fun error_lalu_retry_berhasil() = runTest(mainRule.dispatcher) {
        repo.headlines = Result.failure(IOException())
        val vm = NewsViewModel(repo)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.errorMessage!!.contains("internet"))

        repo.headlines = Result.success(listOf(article(1)))
        vm.retry()
        advanceUntilIdle()
        assertNull(vm.uiState.value.errorMessage)
        assertEquals(1, vm.uiState.value.articles.size)
    }

    @Test
    fun hasilKosong_isEmptyTrue() = runTest(mainRule.dispatcher) {
        repo.headlines = Result.success(emptyList())
        val vm = NewsViewModel(repo)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isEmpty)
    }

    // Tugas 3
    @Test
    fun refresh_daftarLamaTetapTampilSelamaMemuat() = runTest(mainRule.dispatcher) {
        val vm = NewsViewModel(repo)
        advanceUntilIdle()
        repo.headlines = Result.success(listOf(article(3), article(4), article(5)))
        repo.delayMs = 1_000

        vm.refresh()
        runCurrent()
        val during = vm.uiState.value
        assertTrue(during.isRefreshing)
        assertFalse(during.isLoading)           // bukan spinner layar penuh
        assertEquals(2, during.articles.size)   // daftar lama masih tampil

        advanceUntilIdle()
        val after = vm.uiState.value
        assertFalse(after.isRefreshing)
        assertEquals(3, after.articles.size)
    }
}
