package com.mayank.colorecho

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
        shell("mkdir -p /sdcard/colorecho_screens"); shell("screencap -p /sdcard/colorecho_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_12"); val a = Echo(Levels.level(12)); d.echoRounds(a, 3); d.wait("listen"); shot("3_listen", 300)
            d.wait("your_turn"); shot("4_your_turn", 300)
            d.tap("echo_back"); d.wait("level_22")
            d.tap("level_22"); val b = Echo(Levels.level(22)); d.echoRounds(b, 2); d.wait("your_turn"); shot("5_five_birds", 300)
            d.tap("echo_back"); d.wait("level_22")
            d.tap("level_2"); val c = Echo(Levels.level(2)); d.echoRounds(c, c.level.target)
            d.wait("done"); d.wait("result"); shot("7_result", 1200)   // a "Bravo" shot would only catch the result card: waitForIdle runs the clock past it
        }
    }
}
