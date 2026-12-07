package com.example.hellocompose.ch04

import java.util.Locale

// Logika murni (tanpa UI) supaya mudah dites dengan unit test

// ---------- BMI ----------

fun hitungBmi(beratKg: Float, tinggiCm: Float): Float {
    val tinggiMeter = tinggiCm / 100f
    return beratKg / (tinggiMeter * tinggiMeter)
}

enum class KategoriBmi(val label: String, val rentang: String) {
    KURUS("Kurus", "< 18,5"),
    NORMAL("Normal", "18,5 – 24,9"),
    GEMUK("Gemuk", "25,0 – 29,9"),
    OBESITAS("Obesitas", "≥ 30,0"),
}

fun kategoriBmi(bmi: Float): KategoriBmi = when {
    bmi < 18.5f -> KategoriBmi.KURUS
    bmi < 25.0f -> KategoriBmi.NORMAL
    bmi < 30.0f -> KategoriBmi.GEMUK
    else -> KategoriBmi.OBESITAS
}

// ---------- Konversi Suhu ----------

enum class Skala(val label: String, val simbol: String) {
    CELSIUS("Celsius", "°C"),
    FAHRENHEIT("Fahrenheit", "°F"),
    KELVIN("Kelvin", "K"),
}

const val NOL_MUTLAK_CELSIUS = -273.15

fun keCelsius(nilai: Double, dari: Skala): Double = when (dari) {
    Skala.CELSIUS -> nilai
    Skala.FAHRENHEIT -> (nilai - 32) * 5 / 9
    Skala.KELVIN -> nilai - 273.15
}

fun dariCelsius(celsius: Double, ke: Skala): Double = when (ke) {
    Skala.CELSIUS -> celsius
    Skala.FAHRENHEIT -> celsius * 9 / 5 + 32
    Skala.KELVIN -> celsius + 273.15
}

// Terima koma atau titik sebagai desimal ("36,6" atau "36.6")
fun parseAngka(teks: String): Double? = teks.trim().replace(',', '.').toDoubleOrNull()

// Maksimal 2 angka di belakang koma, tanpa nol berlebih: 100.0 -> "100", 98.6 -> "98.6"
fun formatAngka(nilai: Double): String =
    String.format(Locale.US, "%.2f", nilai).trimEnd('0').trimEnd('.')

// ---------- Validasi Form Registrasi ----------

private val polaEmail = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun errorNama(nama: String): String? = when {
    nama.isBlank() -> "Nama wajib diisi"
    nama.trim().length < 3 -> "Nama minimal 3 huruf"
    else -> null
}

fun errorEmail(email: String): String? = when {
    email.isBlank() -> "Email wajib diisi"
    !polaEmail.matches(email.trim()) -> "Format email tidak valid"
    else -> null
}

fun errorPassword(password: String): String? = when {
    password.length < 8 -> "Password minimal 8 karakter"
    password.none { it.isDigit() } -> "Password harus mengandung angka"
    else -> null
}

fun errorKonfirmasi(password: String, konfirmasi: String): String? = when {
    konfirmasi.isEmpty() -> "Konfirmasi password wajib diisi"
    konfirmasi != password -> "Konfirmasi tidak sama dengan password"
    else -> null
}

fun formValid(nama: String, email: String, password: String, konfirmasi: String): Boolean =
    errorNama(nama) == null &&
        errorEmail(email) == null &&
        errorPassword(password) == null &&
        errorKonfirmasi(password, konfirmasi) == null
