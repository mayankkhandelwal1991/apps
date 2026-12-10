package com.mayank.macaronstacks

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
        shell("mkdir -p /sdcard/saga_screens"); shell("screencap -p /sdcard/saga_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).putBoolean("music", false).putInt("coins", 320).commit()
        for (n in 1..200) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        for (n in listOf(48, 128, 201)) sp.edit().putInt("stars_$n", if (n == 201) 0 else 1).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("levels"); shot("2_levels")
        }
        for ((i, n) in listOf(5, 48, 128, 201).withIndex()) {
            sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).putBoolean("music", false).putInt("coins", 320).commit()
            for (k in 1 until n) sp.edit().putInt("stars_$k", 3).commit()
            launchGame().use { d.tap("menu_play"); d.tap("level_$n"); d.wait("table"); if (i % 2 == 1) d.midway(n); shot("${i + 3}_level$n") }
        }
        launchGame().use { d.tap("menu_play"); d.tap("level_2"); d.solve(2); d.wait("result"); shot("7_result", 1800) }
    }
}
