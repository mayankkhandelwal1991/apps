package com.mayank.skyhop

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
    private fun shot(name: String, settle: Long = 500) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/skyhop_screens"); shell("screencap -p /sdcard/skyhop_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..17) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_18"); shot("2_levels")
            d.enter("level_9"); d.wait("tap_to_fly"); shot("3_ready")
            d.tap("sky"); d.pilot(until = { d.has("passed_2") }); d.pilot(maxMs = 600, until = { false }); shot("4_flying", 200)
            d.release(); d.tap("sky_back"); d.wait("level_18")
            d.enter("level_17"); d.tap("sky"); d.pilot(until = { d.has("passed_4") }); d.pilot(maxMs = 300, until = { false }); shot("5_sunset", 200)
            d.pilot(); d.wait("landed"); d.step(800); shot("6_nest", 200); d.wait("result"); d.step(1_800); shot("7_result", 300)
            d.release()
        }
    }
}
