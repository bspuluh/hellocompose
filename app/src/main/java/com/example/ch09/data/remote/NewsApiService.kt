package com.example.ch09.data.remote

import com.example.ch09.data.remote.dto.NewsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

// Retrofit membuat implementasi interface ini. API key dikirim lewat header
// oleh interceptor di NetworkModule, jadi tidak muncul di setiap fungsi.
interface NewsApiService {

    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("category") category: String,
        @Query("country") country: String = "us",
        @Query("pageSize") pageSize: Int = 30
    ): NewsResponseDto

    @GET("v2/everything")
    suspend fun searchArticles(
        @Query("q") query: String,
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("language") language: String = "en",
        @Query("pageSize") pageSize: Int = 30
    ): NewsResponseDto
}
