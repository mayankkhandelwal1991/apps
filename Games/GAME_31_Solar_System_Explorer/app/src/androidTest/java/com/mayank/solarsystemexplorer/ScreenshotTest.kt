package com.mayank.solarsystemexplorer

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
        shell("mkdir -p /sdcard/solarsystem_screens"); shell("screencap -p /sdcard/solarsystem_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_3"); d.wait("instruct"); d.tap("tray_${Levels.level(3).toPlace.first().name}"); shot("3_pick_a_planet", 600)
            d.tap("solar_back"); d.wait("level_22")
            d.tap("level_14"); val a = Mission(Levels.level(14))
            repeat(3) { d.place(a, a.tray.first()) }; shot("4_planet_fact", 1200)
            d.placeAll(a); d.wait("question_0"); shot("5_question", 900)
            d.tap("solar_back"); d.wait("level_22")
            d.tap("level_22"); val b = Mission(Levels.level(22))
            d.placeAll(b); d.answerAll(b)
            d.wait("result"); shot("6_result", 1500)
        }
    }
}
