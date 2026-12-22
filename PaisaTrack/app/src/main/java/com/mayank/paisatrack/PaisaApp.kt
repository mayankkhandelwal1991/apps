package com.mayank.paisatrack

import android.app.Application
import com.mayank.paisatrack.di.AppContainer

class PaisaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        com.mayank.appkit.AppKit.init("PaisaTrack", BuildConfig.APPKIT_ADS)
        container = AppContainer(this)
    }

    /** Tests swap in an in-memory database. */
    fun replaceContainer(c: AppContainer) { container = c }
}
