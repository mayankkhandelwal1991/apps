package com.mayank.jigsawpuzzlekids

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
        shell("mkdir -p /sdcard/jigsawpuzzlekids_screens"); shell("screencap -p /sdcard/jigsawpuzzlekids_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", if (n % 5 == 0) 2 else 3).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_1"); shot("2_levels")
            d.tap("level_9"); d.wait("board")
            for (i in listOf(0, 1, 2, 3, 6)) d.drag(i)
            shot("3_puzzle")
            d.tap("puzzle_back"); d.tap("level_20"); d.wait("board")
            for (i in 0 until 7) d.drag(i)
            shot("4_big_puzzle")
            d.tap("puzzle_back"); d.tap("level_2"); d.wait("board")
            for (i in 0 until 3) d.drag(i)
            rule.mainClock.autoAdvance = false                        // hold the clock: catch the picture coming alive before the panel
            d.drag(3); rule.mainClock.advanceTimeBy(900); Thread.sleep(400)
            shell("screencap -p /sdcard/jigsawpuzzlekids_screens/5_alive.png")
            rule.mainClock.autoAdvance = true
            d.pass(2_500); d.wait("result"); shot("6_result", 1200)
        }
    }
}
