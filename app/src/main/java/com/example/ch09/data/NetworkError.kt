package com.example.ch09.data

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

// Mengubah exception teknis menjadi pesan yang bisa dipahami pengguna.
// UI hanya menerima String ini, tidak pernah exception mentahnya.
fun Throwable.toUserMessage(): String = when (this) {
    is SocketTimeoutException -> "Server terlalu lama merespons. Coba lagi."
    is IOException -> "Tidak ada koneksi internet. Periksa jaringanmu lalu coba lagi."
    is HttpException -> when (code()) {
        401 -> "API key tidak valid atau belum diisi. Isi NEWS_API_KEY di local.properties."
        426 -> "Paket NewsAPI gratis tidak mengizinkan permintaan ini."
        429 -> "Kuota NewsAPI hari ini habis (100 permintaan/hari). Coba lagi besok."
        in 500..599 -> "Server NewsAPI sedang bermasalah (${code()}). Coba lagi nanti."
        else -> "Permintaan gagal (HTTP ${code()})."
    }
    is SerializationException -> "Format data dari server tidak dikenali."
    else -> message ?: "Terjadi kesalahan yang tidak diketahui."
}
