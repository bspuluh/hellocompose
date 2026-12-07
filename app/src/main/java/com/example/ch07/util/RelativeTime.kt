package com.example.ch07.util

private const val SECOND = 1_000L
private const val MINUTE = 60 * SECOND
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR
private const val MONTH = 30 * DAY   // disederhanakan: 1 bulan = 30 hari
private const val YEAR = 365 * DAY

// Fungsi murni (tanpa Android), jadi bisa diuji langsung di JVM.
// now dan then dalam milidetik. Waktu di masa depan dianggap "baru saja".
fun formatRelativeTime(now: Long, then: Long): String {
    val elapsed = maxOf(0L, now - then)
    // Pasangan (satuan, label) dari yang terbesar; ambil yang pertama muat
    val units = listOf(YEAR to "tahun", MONTH to "bulan", DAY to "hari", HOUR to "jam", MINUTE to "menit")
    for ((size, label) in units) {
        if (elapsed >= size) return "${elapsed / size} $label lalu"
    }
    return "baru saja"
}
