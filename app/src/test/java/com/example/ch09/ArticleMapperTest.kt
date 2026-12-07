package com.example.ch09

import com.example.ch09.data.mapper.toDomain
import com.example.ch09.data.remote.dto.ArticleDto
import com.example.ch09.data.remote.dto.SourceDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ArticleMapperTest {

    private val valid = ArticleDto(
        source = SourceDto(name = "Kompas"),
        author = " Budi ",
        title = "Judul",
        description = "Deskripsi",
        url = "https://contoh.com/a",
        imageUrl = "https://contoh.com/a.jpg",
        publishedAt = "2026-12-07T10:00:00Z",
        content = "Isi berita singkat [+1234 chars]"
    )

    @Test
    fun artikelValid_dipetakanLengkap() {
        val a = valid.toDomain()
        assertNotNull(a)
        assertEquals("Judul", a!!.title)
        assertEquals("Budi", a.author)
        assertEquals("Kompas", a.sourceName)
        assertEquals("Isi berita singkat", a.content)
        assertNotNull(a.publishedAt)
    }

    @Test
    fun tanpaUrlAtauJudul_dibuang() {
        assertNull(valid.copy(url = null).toDomain())
        assertNull(valid.copy(title = "  ").toDomain())
    }

    @Test
    fun artikelRemoved_dibuang() {
        assertNull(valid.copy(title = "[Removed]").toDomain())
    }

    @Test
    fun gambarBukanHttp_jadiNull_sumberKosong_diberiDefault() {
        val a = valid.copy(imageUrl = "null", source = null).toDomain()!!
        assertNull(a.imageUrl)
        assertEquals("Sumber tidak diketahui", a.sourceName)
    }
}
