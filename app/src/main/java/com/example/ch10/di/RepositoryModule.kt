package com.example.ch10.di

import com.example.ch10.data.NewsRepository
import com.example.ch10.data.NewsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// T2.2: mengikat interface ke implementasinya. @Binds (bukan @Provides)
// karena NewsRepositoryImpl sudah punya @Inject constructor; @Binds harus
// abstract, jadi module-nya abstract class.
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNewsRepository(impl: NewsRepositoryImpl): NewsRepository
}
