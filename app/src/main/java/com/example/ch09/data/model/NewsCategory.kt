package com.example.ch09.data.model

// apiValue = nilai parameter `category` di endpoint /v2/top-headlines
enum class NewsCategory(val label: String, val apiValue: String) {
    GENERAL("Umum", "general"),
    TECHNOLOGY("Teknologi", "technology"),
    BUSINESS("Bisnis", "business"),
    SCIENCE("Sains", "science"),
    HEALTH("Kesehatan", "health"),
    SPORTS("Olahraga", "sports"),
    ENTERTAINMENT("Hiburan", "entertainment"),
}
