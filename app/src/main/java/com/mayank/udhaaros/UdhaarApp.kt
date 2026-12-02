package com.mayank.udhaaros

import android.app.Application
import com.mayank.udhaaros.di.AppContainer

class UdhaarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
