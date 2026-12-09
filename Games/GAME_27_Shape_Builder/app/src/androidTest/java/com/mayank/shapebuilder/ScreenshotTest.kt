package com.mayank.shapebuilder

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
        shell("mkdir -p /sdcard/shapebuilder_screens"); shell("screencap -p /sdcard/shapebuilder_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            for ((n, k) in listOf(19 to 2, 15 to 3, 22 to 2)) {
                d.tap("level_$n"); d.wait("board"); val b = Build(Levels.level(n))
                for (p in b.pieces.take(k)) d.placeByTaps(b, p)
                b.pieces.firstOrNull { it.slot < 0 }?.let { d.tap("piece_${it.id}") }
                shot("3_build_$n", 500); d.tap("shape_back"); d.wait("level_22")
            }
            d.tap("level_12"); val b = Build(Levels.level(12)); d.solve(b)
            d.wait("built"); d.wait("result")   // a "built" shot only ever caught the result card; shot("5_result", 1200)
        }
    }
}
