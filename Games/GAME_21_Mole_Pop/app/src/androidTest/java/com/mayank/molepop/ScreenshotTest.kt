package com.mayank.molepop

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
        shell("mkdir -p /sdcard/molepop_screens"); shell("screencap -p /sdcard/molepop_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..19) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_20"); shot("2_levels")
            // a busy moment: several creatures up, one just booped
            val lv = Levels.level(20); d.enter("level_20")
            fun up() = (0 until lv.holes).count { i -> Kind.entries.any { d.has("up_${i}_${it.name}") } }
            d.wait("ready"); var guard = 0
            while (up() < 2 && guard++ < 400) d.step(100)
            d.step(150)
            (0 until lv.holes).firstOrNull { d.has("up_${it}_MOLE") }?.let { d.tap("hole_$it"); d.step(120) }
            shot("3_round", 300)
            d.play(lv.holes); d.wait("result"); d.step(1_600); shot("4_result", 300)
            d.release()
        }
    }
}
