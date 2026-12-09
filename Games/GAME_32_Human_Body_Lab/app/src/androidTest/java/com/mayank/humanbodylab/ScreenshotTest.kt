package com.mayank.humanbodylab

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
        shell("mkdir -p /sdcard/humanbody_screens"); shell("screencap -p /sdcard/humanbody_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_2"); val a = Scan(Levels.level(2)); d.wait("clue_${a.target.name}"); shot("3_clue", 600)
            val other = Part.entries.first { it.view == a.view && it != a.target }
            d.look(a, other); d.wait("under_${other.name}"); shot("4_xray_lens", 700)
            val t = a.target; d.look(a); a.look(t.centre.first, t.centre.second); d.wait("found_${t.name}"); shot("5_found", 700)
            d.tap("body_back"); d.wait("level_22")
            d.tap("level_13"); val b = Scan(Levels.level(13))
            repeat(Levels.ROUNDS) { d.find(b) }
            d.wait("result"); shot("6_result", 1500)
        }
    }
}
