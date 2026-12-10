package com.mayank.honeyhive

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Store screenshots of real use. Run with -Pandroid.testInstrumentationRunnerArguments.screenshots=true. */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val sp = inst.targetContext.getSharedPreferences("game", 0)
    private fun seed(n: Int) { rule.mainClock.autoAdvance = true; sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).putBoolean("music", false).putInt("coins", 320).commit(); for (k in 1 until n) sp.edit().putInt("stars_$k", 3).commit() }
    private fun shell(c: String) = inst.uiAutomation.executeShellCommand(c).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    private fun shot(name: String, settle: Long = 900) { rule.waitForIdle(); Thread.sleep(settle); shell("mkdir -p /sdcard/saga_screens"); shell("screencap -p /sdcard/saga_screens/$name.png") }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        fun hive(f: Hive.() -> Unit) = sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).putBoolean("music", false).putString("hive", Hive().apply(f).apply { checkGoals() }.save()).commit()
        rule.mainClock.autoAdvance = true; hive { honey = 46.0; level[0] = 8; level[1] = 1 }; launchGame().use { d.wait("menu_play"); shot("1_menu", 1500); rule.mainClock.autoAdvance = false; d.hit("menu_play"); d.until(5000, "places"); d.hit("pot_0"); d.step(500); shot("2_start", 300) }
        val mid: Hive.() -> Unit = { honey = 3.4e7; total = 9e7; for (i in 0..5) { level[i] = 120 - i * 18; helper[i] = i < 5 } }
        rule.mainClock.autoAdvance = true; hive(mid); launchGame().use { d.wait("menu_play"); rule.mainClock.autoAdvance = false; d.hit("menu_play"); d.until(5000, "places"); d.step(1500); shot("3_growing", 300); d.hit("goals"); d.step(900); shot("4_goals", 300) }
        rule.mainClock.autoAdvance = true; hive { honey = 6.1e13; total = 2.6e13; queens = 14; for (i in 0..10) { level[i] = 300 - i * 24; helper[i] = true } }
        launchGame().use { d.wait("menu_play"); rule.mainClock.autoAdvance = false; d.hit("menu_play"); d.until(5000, "places"); repeat(2) { rule.onNodeWithTag("places").performTouchInput { swipeUp() }; d.step(1500) }; shot("5_empire", 300); d.hit("queen"); d.step(900); shot("6_queen", 300) }
    }
}
