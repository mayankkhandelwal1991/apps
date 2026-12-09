package com.mayank.slidepuzzle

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
        shell("mkdir -p /sdcard/slidepuzzle_screens"); shell("screencap -p /sdcard/slidepuzzle_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            for ((n, solve) in listOf(12 to 3, 15 to 0, 22 to 8)) {
                d.tap("level_$n"); d.wait("board"); val b = Levels.board(n)
                if (n == 15) d.tap("numbers")
                d.slide(b, b.solution().take(solve)); shot("3_puzzle_$n", 500)
                d.tap("slide_back"); d.wait("level_22")
            }
            d.tap("level_14"); d.wait("board"); val b = Levels.board(14); d.slide(b, b.solution())
            d.wait("solved"); shot("4_solved", 1200); d.wait("result"); shot("5_result", 1200)
        }
    }
}
