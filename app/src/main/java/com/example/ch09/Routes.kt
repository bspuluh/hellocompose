package com.example.ch09

import android.net.Uri

const val ARG_ARTICLE_URL = "articleUrl"

sealed class Routes(val route: String) {
    data object News : Routes("news")

    // Hanya URL yang dikirim, bukan objek Article. URL berisi "/", "?", "&",
    // jadi harus di-encode agar tidak merusak pola route.
    data object Detail : Routes("detail/{$ARG_ARTICLE_URL}") {
        fun createRoute(articleUrl: String) = "detail/${Uri.encode(articleUrl)}"
    }
}
