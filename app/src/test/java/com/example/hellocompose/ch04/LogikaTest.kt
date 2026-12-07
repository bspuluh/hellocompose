package com.example.hellocompose.ch04

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogikaTest {
    @Test
    fun bmi_hitungDanKategori() {
        assertEquals(22.04f, hitungBmi(60f, 165f), 0.01f)
        assertEquals(KategoriBmi.KURUS, kategoriBmi(18.4f))
        assertEquals(KategoriBmi.NORMAL, kategoriBmi(18.5f))
        assertEquals(KategoriBmi.GEMUK, kategoriBmi(25f))
        assertEquals(KategoriBmi.OBESITAS, kategoriBmi(30f))
    }

    @Test
    fun suhu_konversiBolakBalik() {
        assertEquals(212.0, dariCelsius(100.0, Skala.FAHRENHEIT), 1e-9)
        assertEquals(373.15, dariCelsius(100.0, Skala.KELVIN), 1e-9)
        assertEquals(37.0, keCelsius(98.6, Skala.FAHRENHEIT), 1e-9)
        assertEquals(0.0, keCelsius(273.15, Skala.KELVIN), 1e-9)
        // Fahrenheit -> Kelvin lewat Celsius
        assertEquals(310.15, dariCelsius(keCelsius(98.6, Skala.FAHRENHEIT), Skala.KELVIN), 1e-9)
    }

    @Test
    fun suhu_parseDanFormat() {
        assertEquals(36.6, parseAngka("36,6")!!, 1e-9)
        assertNull(parseAngka("abc"))
        assertEquals("100", formatAngka(100.0))
        assertEquals("98.6", formatAngka(98.6))
        assertEquals("-17.78", formatAngka(-17.7777))
    }

    @Test
    fun registrasi_validasi() {
        assertNotNull(errorNama(""))
        assertNotNull(errorNama("Al"))
        assertNull(errorNama("Ali"))
        assertNotNull(errorEmail("ali@"))
        assertNull(errorEmail("ali@example.com"))
        assertNotNull(errorPassword("pendek1"))
        assertNotNull(errorPassword("tanpaangka"))
        assertNull(errorPassword("rahasia123"))
        assertNotNull(errorKonfirmasi("rahasia123", "rahasia124"))
        assertNull(errorKonfirmasi("rahasia123", "rahasia123"))

        assertTrue(formValid("Ali", "ali@example.com", "rahasia123", "rahasia123"))
        assertFalse(formValid("Ali", "ali@example.com", "rahasia123", "beda12345"))
    }
}
