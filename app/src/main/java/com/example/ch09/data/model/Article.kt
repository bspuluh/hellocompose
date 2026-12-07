package com.example.ch09.data.model

// Domain model: bentuk data yang dipakai UI. Bebas dari detail JSON NewsAPI.
data class Article(
    val url: String,                // dipakai sebagai id unik artikel
    val title: String,
    val author: String?,
    val description: String?,
    val content: String?,
    val imageUrl: String?,
    val publishedAt: Long?,         // epoch millis; null jika tanggal tidak terbaca
    val sourceName: String
)
