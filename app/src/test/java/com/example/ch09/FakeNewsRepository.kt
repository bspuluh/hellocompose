package com.example.ch09

import com.example.ch09.data.NewsRepository
import com.example.ch09.data.model.Article
import com.example.ch09.data.model.NewsCategory
import kotlinx.coroutines.delay

fun article(n: Int) = Article(
    url = "https://contoh.com/$n",
    title = "Judul $n",
    author = null,
    description = "Deskripsi $n",
    content = null,
    imageUrl = null,
    publishedAt = null,
    sourceName = "Sumber $n"
)

class FakeNewsRepository : NewsRepository {
    var headlines: Result<List<Article>> = Result.success(listOf(article(1), article(2)))
    var searchResult: Result<List<Article>> = Result.success(listOf(article(9)))

    // Simulasi jaringan lambat agar state "sedang memuat" bisa diperiksa
    var delayMs = 0L

    val headlineCalls = mutableListOf<NewsCategory>()
    val searchCalls = mutableListOf<String>()

    override suspend fun getHeadlines(category: NewsCategory): Result<List<Article>> {
        headlineCalls += category
        delay(delayMs)
        return headlines
    }

    override suspend fun searchArticles(query: String): Result<List<Article>> {
        searchCalls += query
        return searchResult
    }

    override fun getArticle(url: String): Article? =
        (headlines.getOrNull().orEmpty() + searchResult.getOrNull().orEmpty())
            .firstOrNull { it.url == url }
}
