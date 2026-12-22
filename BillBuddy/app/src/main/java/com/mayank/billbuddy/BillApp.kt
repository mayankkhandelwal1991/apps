package com.mayank.billbuddy

import android.app.Application
import com.mayank.billbuddy.di.AppContainer
import com.mayank.billbuddy.reminders.Notifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BillApp : Application() {
    lateinit var container: AppContainer
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        com.mayank.appkit.AppKit.init("BillBuddy", BuildConfig.APPKIT_ADS)
        container = AppContainer(this)
        Notifier.createChannel(this)
        scope.launch {
            val p = container.preferences.prefs.first()
            container.reminders.schedule(p.remindersOn, p.reminderHour, replace = false)
        }
    }

    /** Tests swap in an in-memory database. */
    fun replaceContainer(c: AppContainer) { container = c }
}
