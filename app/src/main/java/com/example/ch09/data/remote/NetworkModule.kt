package com.example.ch09.data.remote

import com.example.ch09.BuildConfig
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkModule {

    const val BASE_URL = "https://newsapi.org/"

    // ignoreUnknownKeys: field JSON baru dari server tidak membuat aplikasi crash
    val json = Json { ignoreUnknownKeys = true }

    fun createOkHttpClient(apiKey: String = BuildConfig.NEWS_API_KEY): OkHttpClient =
        OkHttpClient.Builder()
            // Key dikirim di header, bukan di URL, supaya tidak tercatat di log URL
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("X-Api-Key", apiKey)
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                    else HttpLoggingInterceptor.Level.NONE
                }
            )
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

    fun createApiService(
        baseUrl: String = BASE_URL,
        client: OkHttpClient = createOkHttpClient()
    ): NewsApiService =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(NewsApiService::class.java)
}
