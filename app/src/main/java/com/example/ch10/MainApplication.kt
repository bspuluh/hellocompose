package com.example.ch10

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// T1.1: @HiltAndroidApp membuat SingletonComponent (wadah dependency selama
// aplikasi hidup). Dependency tidak lagi dirakit manual.
@HiltAndroidApp
class MainApplication : Application()
