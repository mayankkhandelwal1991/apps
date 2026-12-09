package com.mayank.monumentbuilder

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
        shell("mkdir -p /sdcard/monument_screens"); shell("screencap -p /sdcard/monument_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_11"); val b = Build(Levels.level(11)); d.wait("placed_0")
            repeat(3) { val i = b.nextBuildable()!!; d.put(b, i, i); d.wait("placed_${b.placed.size}") }
            d.tap("piece_${b.nextBuildable()!!}"); shot("3_building", 900); d.tap("piece_${b.nextBuildable()!!}")
            while (!b.built) { val i = b.nextBuildable()!!; d.put(b, i, i); d.wait("placed_${b.placed.size}") }
            d.wait("built")   // (a "built" shot matched the quiz shot)
            d.wait("quiz", 15_000); shot("5_quiz", 600)
            d.tap("country_${b.m.country.replace(' ', '_')}"); b.answer(b.m.country)
            d.wait("result", 30_000); shot("6_result", 1500)
        }
    }
}
