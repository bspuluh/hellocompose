package com.example.ch09

import com.example.ch09.data.NewsRepositoryImpl
import com.example.ch09.data.model.NewsCategory
import com.example.ch09.data.remote.NetworkModule
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Menguji Retrofit + parsing JSON + repository tanpa internet sungguhan
class NewsApiServiceTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: NewsRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val api = NetworkModule.createApiService(
            baseUrl = server.url("/").toString(),
            client = OkHttpClient()
        )
        repository = NewsRepositoryImpl(api)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun headline_diparse_artikelRemovedDibuang_danMasukCache() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """
                {"status":"ok","totalResults":2,"fieldBaru":true,"articles":[
                  {"source":{"id":null,"name":"Kompas"},"title":"Berita A",
                   "url":"https://contoh.com/a","urlToImage":"https://contoh.com/a.jpg",
                   "publishedAt":"2026-12-07T10:00:00Z"},
                  {"source":{"name":"[Removed]"},"title":"[Removed]","url":"https://removed.com"}
                ]}
                """.trimIndent()
            )
        )

        val result = repository.getHeadlines(NewsCategory.TECHNOLOGY)

        val articles = result.getOrThrow()
        assertEquals(1, articles.size)
        assertEquals("Berita A", articles[0].title)
        assertEquals("https://contoh.com/a.jpg", articles[0].imageUrl)
        assertNotNull(repository.getArticle("https://contoh.com/a"))

        val path = server.takeRequest().path!!
        assertTrue(path.startsWith("/v2/top-headlines"))
        assertTrue(path.contains("category=technology"))
    }

    @Test
    fun http401_menjadiFailure() = runTest {
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"status":"error"}"""))
        val result = repository.searchArticles("android")
        assertTrue(result.isFailure)
        assertTrue(server.takeRequest().path!!.startsWith("/v2/everything?q=android"))
    }
}
