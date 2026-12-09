package com.mayank.littlegarden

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
        shell("mkdir -p /sdcard/littlegarden_screens"); shell("screencap -p /sdcard/littlegarden_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..22) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_23"); shot("2_levels")
            // a busy garden: every patch at a different stage
            d.tap("level_21"); d.wait("plot_0_empty"); val g = Garden(Levels.level(21))
            val crops = g.level.crops
            for (i in g.plots.indices) {
                d.use(g, Tool.Seed(crops[i % crops.size]), i)
                repeat(minOf(4, i)) { d.use(g, g.toolFor(g.plots[i].need!!), i) }
            }
            shot("3_garden", 600)
            d.use(g, g.toolFor(g.plots[1].need!!), 1); shot("4_growing", 250)
            d.tap("garden_back"); d.wait("level_23")
            // a finished basket
            d.tap("level_13"); d.wait("plot_0_empty"); val g5 = Garden(Levels.level(13)); d.solve(g5)
            d.wait("harvested"); shot("5_harvest", 500); d.wait("result"); shot("6_result", 1200)
        }
    }
}
