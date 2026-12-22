package com.mayank.docsafe

import android.app.Application
import com.mayank.docsafe.di.AppContainer
import com.mayank.docsafe.reminders.Notifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** The Application: owns the dependency container and plans the daily reminder. */
class AppMain : Application() {
    lateinit var container: AppContainer
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        com.mayank.appkit.AppKit.init(Brand.NAME, BuildConfig.APPKIT_ADS)
        container = AppContainer(this)
        if (Brand.HAS_REMINDERS) {
            Notifier.createChannel(this)
            scope.launch {
                val p = container.preferences.prefs.first()
                container.reminders.schedule(p.remindersOn, p.reminderHour, replace = false)
                container.repository.tidyPhotos()
            }
        }
    }

    /** Tests swap in an in-memory database. */
    fun replaceContainer(c: AppContainer) { container = c }
}
