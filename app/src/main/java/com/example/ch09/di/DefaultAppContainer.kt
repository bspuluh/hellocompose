package com.example.ch09.di

import com.example.ch09.data.NewsRepository
import com.example.ch09.data.NewsRepositoryImpl
import com.example.ch09.data.remote.NetworkModule
import com.example.ch09.data.remote.NewsApiService

class DefaultAppContainer : AppContainer {

    private val apiService: NewsApiService by lazy { NetworkModule.createApiService() }

    override val newsRepository: NewsRepository by lazy { NewsRepositoryImpl(apiService) }
}
