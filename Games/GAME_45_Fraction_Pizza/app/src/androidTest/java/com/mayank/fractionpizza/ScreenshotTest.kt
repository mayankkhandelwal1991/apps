package com.mayank.fractionpizza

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
        shell("mkdir -p /sdcard/pizza_screens"); shell("screencap -p /sdcard/pizza_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_16"); val k = Kitchen(Levels.level(16)); d.wait("order_0"); shot("3_order", 900)
            val o = k.order as Order.CutAndTop
            d.wait("ready"); d.tap("cut_${o.frac.d}"); k.cut(o.frac.d); d.wait("topped_0_of_${o.frac.d}")
            repeat(k.need) { d.slice(k, it) }; shot("4_topped", 800)
            d.tap("serve"); k.serve()
            while (k.order !is Order.Compare) { d.wait("order_${k.index}", 15_000); d.serve(k) }
            d.wait("ask_${k.index}"); shot("5_compare", 900)
            while (!k.done) d.serve(k)
            d.wait("result", 30_000); shot("6_result", 1500)
        }
    }
}
