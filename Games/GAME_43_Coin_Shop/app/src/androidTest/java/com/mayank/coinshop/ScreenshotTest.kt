package com.mayank.coinshop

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
        shell("mkdir -p /sdcard/coinshop_screens"); shell("screencap -p /sdcard/coinshop_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..29) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_12"); val s = Shop(Levels.level(12)); d.wait("order_0"); shot("3_shop", 800)
            val coins = s.fewest(s.want); for (c in coins.dropLast(1)) d.coin(s, c)   // (a "counting" shot matched the shop shot)
            d.coin(s, coins.last()); d.tap("give"); s.hand(); shot("5_paid", 500)
            d.tap("shop_back"); d.wait("level_22")
            d.tap("level_25"); val c = Shop(Levels.level(25)); d.wait("order_0")
            d.serve(c); d.wait("given_${c.current!!.given}"); shot("6_change", 800)
            while (!c.done) d.serve(c)
            d.wait("result", 30_000); shot("7_result", 1500)
        }
    }
}
