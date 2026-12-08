package com.mayank.tinychefworld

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
        shell("mkdir -p /sdcard/tinychefworld_screens"); shell("screencap -p /sdcard/tinychefworld_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).commit()
        for (n in 1..17) sp.edit().putInt("stars_$n", if (n % 4 == 0) 2 else 3).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_1"); shot("2_days")
            // A burger half built
            d.tap("level_5"); d.wait("kitchen"); d.pass(1_000)
            val b = Kitchen.level(5)[0]
            for (ing in b.layers.take(b.layers.size - 2)) { d.tap("ing_${ing.name}"); d.pass(if (ing.cook) 1_600 else 700) }
            shot("3_burger")
            d.tap("shift_back"); d.wait("level_6")
            // The pizza in the oven
            d.tap("level_8"); d.wait("kitchen"); d.pass(1_000)
            val pz = Kitchen.level(8)[0]
            for (ing in pz.layers) { d.tap("ing_${ing.name}"); d.pass(700) }
            rule.mainClock.autoAdvance = false; rule.mainClock.advanceTimeBy(500); shot("4_oven", 200); rule.mainClock.autoAdvance = true
            d.pass(3_500); d.tap("shift_back"); d.wait("level_6")
            // Ice cream almost done
            d.tap("level_12"); d.wait("kitchen"); d.pass(1_000)
            val ic = Kitchen.level(12)[0]
            for (ing in ic.layers.dropLast(1)) { d.tap("ing_${ing.name}"); d.pass(700) }
            shot("5_icecream")
            d.tap("shift_back"); d.wait("level_6")
            d.tap("level_1"); d.wait("kitchen")
            for (o in Kitchen.level(1)) d.cook(o)
            d.wait("result_next"); shot("6_result", 1500)
        }
    }
}
