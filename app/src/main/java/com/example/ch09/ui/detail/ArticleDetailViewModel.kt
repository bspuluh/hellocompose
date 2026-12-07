package com.example.ch09.ui.detail

import androidx.lifecycle.ViewModel
import com.example.ch09.data.NewsRepository
import com.example.ch09.data.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ArticleDetailUiState(
    val article: Article? = null,
    val errorMessage: String? = null
)

// Tugas 2: navigasi hanya mengirim URL; artikelnya diambil dari repository.
class ArticleDetailViewModel(
    repository: NewsRepository,
    articleUrl: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        repository.getArticle(articleUrl)
            ?.let { ArticleDetailUiState(article = it) }
            ?: ArticleDetailUiState(errorMessage = "Artikel tidak ditemukan")
    )
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()
}
