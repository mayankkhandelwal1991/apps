package com.mayank.medremind

import android.app.Application
import com.mayank.medremind.di.AppContainer
import com.mayank.medremind.reminders.DoseAlarms
import com.mayank.medremind.reminders.Notifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** The Application: owns the dependency container, plans the daily reminder and keeps the next dose alarm set. */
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
            }
            DoseAlarms.createChannel(this)
            // Every change to the medicines (and app start) re-plans the next dose alarm.
            scope.launch { container.repository.medicines.collect { container.doses.reschedule() } }
        }
    }

    /** Tests swap in an in-memory database. */
    fun replaceContainer(c: AppContainer) { container = c }
}
