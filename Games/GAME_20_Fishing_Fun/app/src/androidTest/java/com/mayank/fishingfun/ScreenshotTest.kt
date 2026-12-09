package com.mayank.fishingfun

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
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
        shell("mkdir -p /sdcard/fishingfun_screens"); shell("screencap -p /sdcard/fishingfun_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..24) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_25"); shot("2_levels")
            for (n in listOf(11, 14, 24)) {
                val p = Pond(Levels.level(n)); d.tap("level_$n"); d.wait("want_0_${p.left(0)}"); shot("3_pond_$n", 600)
                if (n == 14) {   // the hook on its way down
                    rule.mainClock.autoAdvance = false
                    rule.onAllNodesWithTag("fish_${p.fish.first { p.wantIndex(it) != null }.id}")[0].performClick()
                    rule.mainClock.advanceTimeBy(300); shot("4_hook", 300); rule.mainClock.autoAdvance = true; rule.waitForIdle()
                }
                d.tap("fish_back"); d.wait("level_25")
            }
            val p = Pond(Levels.level(12)); d.tap("level_12"); d.wait("want_0_${p.left(0)}"); d.catchAll(p)
            d.wait("caught_all"); d.wait("result"); shot("5_result", 1200)
        }
    }
}
