package com.example.ch09.data

import com.example.ch09.data.mapper.toDomain
import com.example.ch09.data.model.Article
import com.example.ch09.data.model.NewsCategory
import com.example.ch09.data.remote.NewsApiService
import com.example.ch09.data.remote.dto.ArticleDto
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.cancellation.CancellationException

// ViewModel hanya mengenal interface ini, tidak tahu soal Retrofit/JSON.
// Hasil dibungkus Result: sukses berisi data, gagal berisi exception.
interface NewsRepository {
    suspend fun getHeadlines(category: NewsCategory): Result<List<Article>>
    suspend fun searchArticles(query: String): Result<List<Article>>
    // Tugas 2: artikel yang pernah dimuat, dicari berdasarkan url
    fun getArticle(url: String): Article?
}

class NewsRepositoryImpl(
    private val api: NewsApiService
) : NewsRepository {

    // Tugas 2: cache di memori (url -> artikel) untuk layar detail.
    // Navigasi hanya mengirim URL, jadi detail mengambil datanya dari sini.
    private val loadedArticles = ConcurrentHashMap<String, Article>()

    override suspend fun getHeadlines(category: NewsCategory): Result<List<Article>> =
        fetch { api.getTopHeadlines(category = category.apiValue).articles }

    override suspend fun searchArticles(query: String): Result<List<Article>> =
        fetch { api.searchArticles(query = query).articles }

    override fun getArticle(url: String): Article? = loadedArticles[url]

    private suspend fun fetch(
        call: suspend () -> List<ArticleDto>
    ): Result<List<Article>> =
        try {
            val articles = call()
                .mapNotNull { it.toDomain() }
                .distinctBy { it.url }
            articles.forEach { loadedArticles[it.url] = it }
            Result.success(articles)
        } catch (e: CancellationException) {
            // Pembatalan coroutine (mis. query lama diganti) bukan error: lempar ulang
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
