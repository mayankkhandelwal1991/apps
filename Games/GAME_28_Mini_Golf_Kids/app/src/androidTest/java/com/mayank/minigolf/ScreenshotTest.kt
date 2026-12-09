package com.mayank.minigolf

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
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
        shell("mkdir -p /sdcard/minigolf_screens"); shell("screencap -p /sdcard/minigolf_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            for (n in listOf(16, 15, 22)) {
                d.tap("level_$n"); d.wait("course")
                if (n == 16) {   // mid-aim: finger held down, arrow showing
                    val box = rule.onNodeWithTag("course").fetchSemanticsNode().boundsInRoot
                    rule.onNodeWithTag("course").performTouchInput { down(center); moveTo(center + Offset(box.width * .12f, box.width * .3f)) }
                    shot("3_aim_$n", 400)
                    rule.onNodeWithTag("course").performTouchInput { up() }; rule.waitForIdle()
                } else shot("3_hole_$n", 400)
                d.tap("golf_back"); d.wait("level_22")
            }
            d.tap("level_7"); d.playHole(Levels.course(7))
            d.wait("sunk"); d.wait("result"); shot("5_result", 1200)   // a "sunk" shot would only catch the result card
        }
    }
}
