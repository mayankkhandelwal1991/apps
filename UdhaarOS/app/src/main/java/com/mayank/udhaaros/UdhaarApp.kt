package com.mayank.udhaaros

import android.app.Application
import com.mayank.udhaaros.di.AppContainer

class UdhaarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        com.mayank.appkit.AppKit.init("UdhaarOS", BuildConfig.APPKIT_ADS)
        container = AppContainer(this)
    }
}
