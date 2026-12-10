package com.mayank.bubblebrigade

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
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
        seed(60)
        launchGame().use { d.wait("menu_play"); shot("1_menu", 1500); d.tap("menu_play"); d.wait("levels"); shot("2_levels") }
        for ((i, n) in listOf(3, 30, 75, 110).withIndex()) { seed(n); launchGame().use { d.tap("menu_play"); d.enter("level_$n"); d.begin(n); d.until(9_000, "never_", each = {}, quiet = true); d.keepBuilding(n); d.step(5_000); shot("${i + 3}_level$n", 300); d.free0() } }
    }
}
