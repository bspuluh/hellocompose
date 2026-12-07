package com.example.ch09

import com.example.ch09.data.toUserMessage
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class NetworkErrorTest {

    private fun http(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))

    @Test
    fun pesanSesuaiJenisError() {
        assertTrue(SocketTimeoutException().toUserMessage().contains("terlalu lama"))
        assertTrue(IOException().toUserMessage().contains("internet"))
        assertTrue(http(401).toUserMessage().contains("API key"))
        assertTrue(http(429).toUserMessage().contains("Kuota"))
        assertTrue(http(503).toUserMessage().contains("503"))
        assertEquals("Permintaan gagal (HTTP 404).", http(404).toUserMessage())
    }
}
