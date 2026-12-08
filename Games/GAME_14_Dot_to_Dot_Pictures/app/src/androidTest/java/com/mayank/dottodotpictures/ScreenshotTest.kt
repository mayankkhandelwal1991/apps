package com.mayank.dottodotpictures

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
        shell("mkdir -p /sdcard/dottodotpictures_screens"); shell("screencap -p /sdcard/dottodotpictures_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..23) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_1"); shot("2_pictures")
            val fish = Pictures.all[4]
            d.tap("level_5"); d.wait("next_1"); d.slide(fish, 0, 5); shot("3_joining", 300)
            d.slide(fish, 5, fish.dots.size - 1); d.wait("finished"); shot("4_fish", 1700)
            d.wait("result"); d.tap("result_levels"); d.tap("level_20"); d.wait("next_1")
            val bf = Pictures.all[19]; d.slide(bf, 0, 9); shot("5_butterfly", 300)
            d.slide(bf, 9, bf.dots.size - 1); d.wait("finished"); shot("6_butterfly_done", 1700)
            d.wait("result"); d.tap("result_levels"); d.tap("level_24"); d.wait("next_1")
            val tr = Pictures.all[23]; d.slide(tr, 0, 7); shot("7_letters", 300)
        }
    }
}
