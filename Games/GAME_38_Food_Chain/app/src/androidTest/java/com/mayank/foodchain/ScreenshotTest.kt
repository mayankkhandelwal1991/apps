package com.mayank.foodchain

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
        shell("mkdir -p /sdcard/foodchain_screens"); shell("screencap -p /sdcard/foodchain_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..29) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        val n = (21..30).first { Levels.level(it).habitat == Habitat.OCEAN }
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_$n"); val c = Chain(Levels.level(n)); d.wait("link_0"); shot("3_ocean", 800)
            val h = c.habitat.chain
            d.link(h[0], h[1]); c.link(h[0], h[1]); d.wait("link_1"); d.link(h[1], h[2]); c.link(h[1], h[2]); d.wait("link_2"); shot("4_arrows", 1500)
            d.buildAll(c); d.wait("chain_done"); shot("5_done", 3000)
            d.wait("result", 30_000); shot("6_result", 1500)
        }
    }
}
