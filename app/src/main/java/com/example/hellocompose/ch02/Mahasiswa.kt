package com.example.hellocompose.ch02

// Latihan Collections (Pertemuan 2)

data class Mahasiswa(val nim: String, val nama: String, val ipk: Double)

// Sealed interface: compiler tahu semua kemungkinan hasil, jadi `when` exhaustive tanpa else
sealed interface Hasil<out T> {
    data class Success<T>(val data: T) : Hasil<T>
    data class Error(val message: String) : Hasil<Nothing>
}

val daftarMahasiswa = listOf(
    Mahasiswa("22001", "Eka", 3.62),
    Mahasiswa("22002", "Budi", 3.20),
    Mahasiswa("22003", "Cici", 3.91),
    Mahasiswa("22004", "Ali", 3.85),
    Mahasiswa("22005", "Dian", 3.48),
)

// Filter IPK >= 3.5, urutkan berdasarkan nama, bungkus dalam Hasil
fun cariCumlaude(daftar: List<Mahasiswa>): Hasil<List<Mahasiswa>> {
    if (daftar.isEmpty()) return Hasil.Error("Daftar mahasiswa kosong")

    val hasil = daftar
        .filter { it.ipk >= 3.5 }
        .sortedBy { it.nama }

    return if (hasil.isEmpty()) {
        Hasil.Error("Tidak ada mahasiswa dengan IPK >= 3.5")
    } else {
        Hasil.Success(hasil)
    }
}
