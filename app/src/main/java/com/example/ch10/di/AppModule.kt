package com.example.ch10.di

import com.example.ch10.util.Clock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// T1.4: Clock adalah fun interface tanpa class implementasi, jadi
// disediakan lewat @Provides (jam sistem sungguhan).
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideClock(): Clock = Clock { System.currentTimeMillis() }
}
