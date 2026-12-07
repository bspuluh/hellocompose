package com.example.ch10.di

import android.content.Context
import androidx.room.Room
import com.example.ch10.data.local.ArticleDao
import com.example.ch10.data.local.NewsDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// T2.1: pengganti NewsDatabase.getInstance()
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // @Singleton wajib: membuka database itu mahal, dan dua instance Room
    // untuk file yang sama bisa membuat data tidak sinkron.
    @Provides
    @Singleton
    fun provideNewsDatabase(@ApplicationContext context: Context): NewsDatabase =
        Room.databaseBuilder(context, NewsDatabase::class.java, NewsDatabase.NAME)
            .build()

    // Tanpa scope: DAO hanya "pintu" ke database yang sudah singleton,
    // jadi murah dibuat dan Room sendiri yang menyimpannya.
    @Provides
    fun provideArticleDao(database: NewsDatabase): ArticleDao = database.articleDao()
}
