package com.example.ch07.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Satu objek = satu baris tabel "notes".
// v1: id, title, content, createdAt, isPinned -> v2: + updatedAt (lihat NoteDatabase)
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    // Kapan isi catatan terakhir diubah; catatan baru = waktu dibuat
    val updatedAt: Long = createdAt
    // TODO [T4.1] Tambah `tags: List<String> = emptyList()`.
)
