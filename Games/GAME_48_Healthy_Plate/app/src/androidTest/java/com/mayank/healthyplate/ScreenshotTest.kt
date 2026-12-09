package com.mayank.healthyplate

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
        shell("mkdir -p /sdcard/plate_screens"); shell("screencap -p /sdcard/plate_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_20"); val k = Kitchen(Levels.level(20)); d.wait("round_0"); shot("3_empty_plate", 1000)
            val r = k.current as Round.Plate
            val all = r.need.flatMap { (g, c) -> r.shelf.filter { it.group == g }.take(c) }
            for (f in all.dropLast(2)) { d.food(k, f); d.wait("on_${f.name}") }; shot("4_filling", 800)
            d.wait("ready"); d.tap("food_${r.shelf.first { it.group == Group.TREAT }.name}"); d.wait("wrong"); shot("5_treat", 200)
            k.add(r.shelf.first { it.group == Group.TREAT }); d.wait("ready", 15_000)
            for (f in all.takeLast(2)) d.food(k, f)
            d.wait("round_1", 15_000); d.wait("ready", 15_000)
            while (k.current !is Round.Snack) d.meal(k)
            shot("6_snack", 900)
            while (!k.done) d.meal(k)
            d.wait("result", 30_000); shot("7_result", 1500)
        }
    }
}
