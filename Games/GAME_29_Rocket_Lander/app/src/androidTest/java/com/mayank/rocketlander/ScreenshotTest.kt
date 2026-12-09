package com.mayank.rocketlander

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
        shell("mkdir -p /sdcard/rocketlander_screens"); shell("screencap -p /sdcard/rocketlander_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            rule.waitUntil(10_000) { d.has("menu_play") }; shot("1_menu", 1500)
            d.tap("menu_play"); rule.waitUntil(10_000) { d.has("level_22") }; shot("2_levels")
            d.enter("level_22"); d.wait("ready"); d.step(300); shot("3_ready", 300)
            d.pilot(maxMs = 2_500); d.hold(true); d.step(120); shot("4_flying", 200)        // engine on, mid-flight
            d.pilot(until = { d.has("delivered_1") }); d.step(200); shot("5_delivered", 200)
            d.pilot(); d.wait("all_delivered"); d.step(500); shot("6_all_delivered", 200)
            d.wait("result", 10_000); d.step(1_500); shot("7_result", 200)
            d.release()
        }
    }
}
