package com.mayank.recyclehero

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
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
    private fun shell(c: String) = inst.uiAutomation.executeShellCommand(c).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    private fun shot(name: String, settle: Long = 900) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/recycle_screens"); shell("screencap -p /sdcard/recycle_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.enter("level_22"); val y = Yard(Levels.level(22)); d.wait("item_0"); d.step(1500); shot("3_belt", 300)
            repeat(3) { d.sort(y) }; d.wait("streak_3"); shot("4_streak", 400)
            val bad = y.level.bins.first { it != y.item!!.bin }; d.wait("ready"); d.tap("bin_${bad.name}"); d.wait("wrong"); shot("5_oops", 150)
            y.toss(bad); d.wait("item_${y.index}", 15_000)
            while (!y.done) d.sort(y)
            d.wait("result", 30_000); d.step(1500); shot("6_result", 300); d.release()
        }
    }
}
