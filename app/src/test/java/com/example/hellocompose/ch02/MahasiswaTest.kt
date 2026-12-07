package com.example.hellocompose.ch02

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MahasiswaTest {
    @Test
    fun cariCumlaude_filterDanUrutNama() {
        val hasil = cariCumlaude(daftarMahasiswa)
        assertTrue(hasil is Hasil.Success)
        val nama = (hasil as Hasil.Success).data.map { it.nama }
        assertEquals(listOf("Ali", "Cici", "Eka"), nama)
    }

    @Test
    fun cariCumlaude_listKosongJadiError() {
        assertTrue(cariCumlaude(emptyList()) is Hasil.Error)
    }

    @Test
    fun cariCumlaude_tidakAdaYangLolosJadiError() {
        val hasil = cariCumlaude(listOf(Mahasiswa("1", "Budi", 3.2)))
        assertTrue(hasil is Hasil.Error)
    }
}
