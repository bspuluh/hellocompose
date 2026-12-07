package com.example.ch07.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// v1 -> v2: kolom updatedAt. SQLite butuh nilai default untuk kolom NOT NULL,
// lalu catatan lama diisi updatedAt = createdAt. Tanpa UPDATE itu, catatan lama
// punya updatedAt = 0 (1 Januari 1970) dan tampil sebagai "56 tahun lalu".
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE notes ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE notes SET updatedAt = createdAt")
    }
}

// TODO [T4.2] Daftarkan Converters dengan @TypeConverters.
// TODO [T4.3] Naikkan versi (2 -> 3) + Migration kolom tags (TEXT NOT NULL DEFAULT '[]').
@Database(
    entities = [NoteEntity::class],
    version = 2,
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
                    // Migration eksplisit, bukan fallbackToDestructiveMigration():
                    // data pengguna tidak boleh hilang saat versi naik.
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
