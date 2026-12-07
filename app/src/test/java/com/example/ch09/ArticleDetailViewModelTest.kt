package com.example.ch09

import com.example.ch09.ui.detail.ArticleDetailViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Tugas 2
class ArticleDetailViewModelTest {

    private val repo = FakeNewsRepository()

    @Test
    fun urlDikenal_artikelTampil() {
        val vm = ArticleDetailViewModel(repo, "https://contoh.com/2")
        assertEquals("Judul 2", vm.uiState.value.article?.title)
        assertNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun urlTidakDikenal_pesanError() {
        val vm = ArticleDetailViewModel(repo, "https://tidak-ada.com")
        assertNull(vm.uiState.value.article)
        assertEquals("Artikel tidak ditemukan", vm.uiState.value.errorMessage)
    }
}
