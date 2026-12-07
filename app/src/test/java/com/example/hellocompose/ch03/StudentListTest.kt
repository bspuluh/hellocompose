package com.example.hellocompose.ch03

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentListTest {
    @Test
    fun daftarStudent_minimal10DanNimUnik() {
        assertTrue(daftarStudent.size >= 10)
        // key LazyColumn = nim, jadi nim wajib unik
        assertEquals(daftarStudent.size, daftarStudent.map { it.nim }.toSet().size)
    }

    @Test
    fun kategoriIpk_batasNilai() {
        assertEquals(KategoriIpk.CUMLAUDE, kategoriIpk(3.5))
        assertEquals(KategoriIpk.SANGAT_MEMUASKAN, kategoriIpk(3.49))
        assertEquals(KategoriIpk.SANGAT_MEMUASKAN, kategoriIpk(3.0))
        assertEquals(KategoriIpk.MEMUASKAN, kategoriIpk(2.99))
    }
}
