package com.example.ch09.util

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR

// "baru saja", "5 menit lalu", "3 jam lalu", "2 hari lalu".
// Berita lebih dari seminggu cukup ditampilkan dalam hari.
fun formatRelativeTime(now: Long, then: Long): String {
    val elapsed = maxOf(0L, now - then)
    return when {
        elapsed < MINUTE -> "baru saja"
        elapsed < HOUR -> "${elapsed / MINUTE} menit lalu"
        elapsed < DAY -> "${elapsed / HOUR} jam lalu"
        else -> "${elapsed / DAY} hari lalu"
    }
}
