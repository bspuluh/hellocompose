package com.example.ch06.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ch06.data.Article
import com.example.ch06.data.ArticleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ArticleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Daftar LENGKAP hasil load. Sengaja tidak di UiState:
    // UI hanya melihat hasil yang sudah difilter.
    private var allArticles: List<Article> = emptyList()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            runCatching { repository.getArticles() }
                .onSuccess { articles ->
                    allArticles = articles
                    // Pakai query yang SAAT INI ada, supaya ketikan selama loading tidak hilang
                    _uiState.update {
                        it.copy(isLoading = false, articles = filter(articles, it.query))
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat artikel"
                        )
                    }
                }
        }
    }

    // Event dari UI: TextField hanya melaporkan teks, filter dijalankan di sini
    fun onQueryChange(newQuery: String) {
        _uiState.update {
            it.copy(query = newQuery, articles = filter(allArticles, newQuery))
        }
    }

    // Cocok jika judul ATAU kategori mengandung query, tidak peka huruf besar/kecil.
    // Query kosong/blank = semua artikel.
    private fun filter(source: List<Article>, query: String): List<Article> {
        val q = query.trim()
        if (q.isEmpty()) return source
        return source.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true)
        }
    }
}
