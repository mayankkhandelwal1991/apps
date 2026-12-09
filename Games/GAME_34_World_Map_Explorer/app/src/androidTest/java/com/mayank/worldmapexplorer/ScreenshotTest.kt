package com.mayank.worldmapexplorer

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
        shell("mkdir -p /sdcard/worldmap_screens"); shell("screencap -p /sdcard/worldmap_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_2"); val a = Trip(Levels.level(2)); d.wait("q_0"); shot("3_question_with_labels", 800)
            d.answer(a); d.answer(a)
            val q = a.question!!.answer; d.tapMap(q.pin.first, q.pin.second); a.tap(q.pin.first, q.pin.second); d.wait("right_${q.name}"); shot("4_stamp_and_fact", 700)
            d.tap("map_back"); d.wait("level_22")
            d.tap("level_17"); val b = Trip(Levels.level(17)); d.wait("q_0")   // (a shot here repeated the first question screen)
            repeat(Levels.ROUNDS) { d.answer(b) }
            d.wait("result"); shot("6_result", 1500)
        }
    }
}
