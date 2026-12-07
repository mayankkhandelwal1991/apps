package com.mayank.shaadiplanner

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.shaadiplanner.data.prefs.DataStorePreferences
import com.mayank.shaadiplanner.di.AppContainer
import kotlinx.coroutines.runBlocking
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

object TestSupport {
    private val inst get() = InstrumentationRegistry.getInstrumentation()
    val zone: ZoneId = ZoneId.systemDefault()
    /** Screenshots use a fixed "today" so dates in the demo data always look the same. */
    val today: LocalDate = LocalDate.of(2026, 12, 3)
    val fixedClock: Clock get() = Clock.fixed(today.atTime(10, 0).atZone(zone).toInstant(), zone)

    /** Fresh in-memory database + cleared preferences, installed into the app before an Activity starts. */
    fun freshApp(onboarded: Boolean = true, clock: Clock = Clock.systemDefaultZone()): AppContainer {
        val app = inst.targetContext.applicationContext as AppMain
        val c = AppContainer(app, inMemoryDb = true, clock = clock)
        runBlocking {
            (c.preferences as DataStorePreferences).clearAll()
            if (onboarded) c.preferences.setOnboarded()
        }
        allowNotifications()
        app.replaceContainer(c)
        return c
    }

    fun allowNotifications() {
        if (Build.VERSION.SDK_INT >= 33) inst.uiAutomation.grantRuntimePermission(inst.targetContext.packageName, Manifest.permission.POST_NOTIFICATIONS)
    }

    /** Per-app language through the system (Android 13+), like Settings -> App languages. */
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

/** Small helper for store screenshots: wait for a test tag, tap it, capture the screen to /sdcard/[dir]. */
@OptIn(ExperimentalTestApi::class)
class Shooter(private val rule: ComposeTestRule, private val dir: String) {
    fun waitTag(tag: String, ms: Long = 20_000) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), ms)

    fun tap(tag: String) {
        // Lazy lists compose only what is on screen: scroll the first scrollable container to the tag if needed.
        if (!runCatching { waitTag(tag, 4_000); true }.getOrDefault(false)) {
            runCatching { rule.onAllNodes(androidx.compose.ui.test.hasScrollToNodeAction())[0].performScrollToNode(hasTestTag(tag)) }
            waitTag(tag)
        }
        val n = rule.onAllNodesWithTag(tag)[0]
        runCatching { n.performScrollTo() }
        // Click near the upper-left, not the centre: a list row at the bottom edge can sit under the FAB.
        n.performTouchInput { click(androidx.compose.ui.geometry.Offset(width * 0.15f, height * 0.3f)) }
    }

    fun shot(name: String) {
        rule.waitForIdle(); Thread.sleep(900)
        TestSupport.shell("mkdir -p /sdcard/$dir")
        TestSupport.shell("screencap -p /sdcard/$dir/$name.png")
    }

    /** Starts the app and waits for [firstTag]; recreates once if the language change restarted it mid-launch. */
    fun launch(firstTag: String): ActivityScenario<MainActivity> {
        val sc = ActivityScenario.launch(MainActivity::class.java)
        sc.onActivity { it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
        if (!runCatching { waitTag(firstTag, 8_000); true }.getOrDefault(false)) { sc.recreate(); waitTag(firstTag, 30_000) }
        return sc
    }
}
