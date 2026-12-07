package com.example.ch07.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// TODO [T3.2] Naikkan versi + buat Migration yang menambah kolom updatedAt
//   (INTEGER NOT NULL DEFAULT 0) lalu `UPDATE notes SET updatedAt = createdAt`.
// TODO [T4.2] Daftarkan Converters dengan @TypeConverters.
// TODO [T4.3] Naikkan versi + Migration kolom tags (TEXT NOT NULL DEFAULT '[]').
@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = true          // JSON skema -> app/schemas/ (lihat build.gradle.kts)
)
abstract class NoteDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao

    companion object {
        // @Volatile: INSTANCE selalu dibaca dari memori utama, bukan cache thread
        @Volatile
        private var INSTANCE: NoteDatabase? = null

        // synchronized: mencegah dua thread membuat instance bersamaan
        fun getInstance(context: Context): NoteDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoteDatabase::class.java,
                    "note_database"
                )
                    // TODO [T3.2] Ganti dengan addMigrations(...): fallback ini
                    //   MENGHAPUS data pengguna saat versi naik.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
