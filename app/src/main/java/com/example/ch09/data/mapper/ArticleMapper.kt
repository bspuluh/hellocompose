package com.example.ch09.data.mapper

import com.example.ch09.data.model.Article
import com.example.ch09.data.remote.dto.ArticleDto
import com.example.ch09.util.parseIsoDate

// NewsAPI menandai artikel yang sudah ditarik dengan judul "[Removed]"
private const val REMOVED = "[Removed]"

// DTO -> domain. Mengembalikan null untuk artikel yang tidak layak tampil
// (tanpa url/judul, atau sudah dihapus), sehingga bisa dipakai dengan mapNotNull.
fun ArticleDto.toDomain(): Article? {
    val url = url?.takeIf { it.isNotBlank() } ?: return null
    val title = title?.trim()?.takeIf { it.isNotEmpty() && it != REMOVED } ?: return null
    return Article(
        url = url,
        title = title,
        author = author?.trim()?.takeIf { it.isNotEmpty() },
        description = description?.trim()?.takeIf { it.isNotEmpty() && it != REMOVED },
        // NewsAPI memotong isi dan menambah "[+1234 chars]" di akhir
        content = content?.replace(Regex("""\s*\[\+\d+ chars]$"""), "")?.trim()
            ?.takeIf { it.isNotEmpty() && it != REMOVED },
        imageUrl = imageUrl?.takeIf { it.startsWith("http") },
        publishedAt = parseIsoDate(publishedAt),
        sourceName = source?.name?.trim()?.takeIf { it.isNotEmpty() } ?: "Sumber tidak diketahui"
    )
}
