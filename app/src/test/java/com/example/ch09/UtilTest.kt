package com.example.ch09

import com.example.ch09.util.formatRelativeTime
import com.example.ch09.util.parseIsoDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UtilTest {

    @Test
    fun parseIsoDate_denganDanTanpaMilidetik() {
        assertEquals(1_000L, parseIsoDate("1970-01-01T00:00:01Z"))
        assertEquals(1_500L, parseIsoDate("1970-01-01T00:00:01.500Z"))
    }

    @Test
    fun parseIsoDate_tidakValid_null() {
        assertNull(parseIsoDate(null))
        assertNull(parseIsoDate(""))
        assertNull(parseIsoDate("kemarin"))
    }

    @Test
    fun formatRelativeTime_semuaRentang() {
        val now = 10L * 24 * 60 * 60 * 1000
        assertEquals("baru saja", formatRelativeTime(now, now - 30_000))
        assertEquals("5 menit lalu", formatRelativeTime(now, now - 5 * 60_000))
        assertEquals("3 jam lalu", formatRelativeTime(now, now - 3 * 3_600_000))
        assertEquals("2 hari lalu", formatRelativeTime(now, now - 2 * 86_400_000))
        assertEquals("baru saja", formatRelativeTime(now, now + 60_000)) // jam HP maju
    }
}
