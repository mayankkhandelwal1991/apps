package com.mayank.billbuddy

import android.Manifest
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.billbuddy.data.prefs.DataStorePreferences
import com.mayank.billbuddy.di.AppContainer
import kotlinx.coroutines.runBlocking
import java.time.Clock

object TestSupport {
    private val inst get() = InstrumentationRegistry.getInstrumentation()

    /** Fresh in-memory database + cleared preferences, installed into the app before an Activity starts. */
    fun freshApp(onboarded: Boolean = true, clock: Clock = Clock.systemDefaultZone()): AppContainer {
        val app = inst.targetContext.applicationContext as BillApp
        val c = AppContainer(app, inMemoryDb = true, clock = clock)
        runBlocking {
            (c.preferences as DataStorePreferences).clearAll()
            if (onboarded) c.preferences.setOnboarded()
        }
        allowNotifications()
        app.replaceContainer(c)
        return c
    }

    /** Grants the notification permission (revoking would kill the app process, so tests never do). */
    fun allowNotifications() {
        if (Build.VERSION.SDK_INT >= 33) inst.uiAutomation.grantRuntimePermission(inst.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
    }

    /** Per-app language through the system (Android 13+), like Settings → App languages. */
    fun setLocale(lang: String) {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            inst.uiAutomation.executeShellCommand("cmd locale set-app-locales ${inst.targetContext.packageName} --locales $lang")
                .use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
        } else {
            // Android 9-12 (e.g. the USB phone): the same AppCompat per-app locale the in-app switch uses.
            inst.runOnMainSync {
                androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(androidx.core.os.LocaleListCompat.forLanguageTags(lang))
            }
        }
        Thread.sleep(1200)
    }

    fun shell(cmd: String) {
        inst.uiAutomation.executeShellCommand(cmd).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    }
}
