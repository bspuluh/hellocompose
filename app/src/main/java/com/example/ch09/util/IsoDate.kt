package com.example.ch09.util

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// NewsAPI mengirim tanggal ISO-8601 UTC, mis. "2026-12-07T10:15:30Z"
// (kadang dengan milidetik). Hasil: epoch millis, atau null jika tidak terbaca.
// Memakai SimpleDateFormat (bukan java.time) supaya jalan di minSdk 24.
fun parseIsoDate(text: String?): Long? {
    if (text.isNullOrBlank()) return null
    val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
    for (pattern in patterns) {
        val format = SimpleDateFormat(pattern, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        try {
            return format.parse(text)?.time
        } catch (_: ParseException) {
            // coba pola berikutnya
        }
    }
    return null
}
