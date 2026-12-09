package com.mayank.dressupfriends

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
        shell("mkdir -p /sdcard/dressupfriends_screens"); shell("screencap -p /sdcard/dressupfriends_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            // a snow day half dressed, a beach day fully dressed, a party with the wardrobe open
            for ((n, all) in listOf(13 to false, 20 to true, 22 to true)) {
                d.tap("level_$n"); d.wait("stage"); val c = Levels.challenge(n)
                val cats = if (all) Cat.entries.filter { cat -> Wardrobe.of(cat).any { c.theme in it.fits } } else c.needs.take(2)
                for (cat in cats) d.wear(d.right(c, cat))
                shot("3_${c.theme.name.lowercase()}", 600)
                if (n == 20) { d.tap("ready"); d.wait("dressed"); shot("4_dressed", 700); d.wait("result"); shot("5_result", 1200); d.tap("result_levels"); d.wait("level_22") }
                else { d.tap("dress_back"); d.wait("level_22") }
            }
        }
    }
}
