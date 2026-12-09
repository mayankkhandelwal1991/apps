package com.mayank.towerstack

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
    private fun shot(name: String, settle: Long = 600) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/towerstack_screens"); shell("screencap -p /sdcard/towerstack_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..17) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_18"); shot("2_levels")
            d.enter("level_18")
            d.dropAligned(); d.dropAligned(); d.step(500); shot("3_start")
            repeat(5) { d.dropAligned() }; d.step(700); shot("4_tower")
            d.step(250); d.tap("stack"); d.step(250); shot("5_trim", 200); d.step(700)
            while (!d.has("built")) d.dropAligned()
            d.wait("built"); d.step(300); shot("6_built", 200)
            d.wait("result"); d.step(500); shot("7_result", 300)
            d.release()
        }
    }
}
