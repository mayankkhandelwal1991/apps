package com.mayank.littlecarracing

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
        shell("mkdir -p /sdcard/littlecarracing_screens"); shell("screencap -p /sdcard/littlecarracing_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).commit()
        for (n in 1..13) sp.edit().putInt("stars_$n", if (n % 5 == 0) 2 else 3).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_1"); shot("2_races")
            d.tap("level_12"); d.wait("race_go"); d.tap("car_2"); shot("3_garage")
            d.tap("race_go"); d.pass(3_000); d.pass(4_000); d.tap("steer_left"); d.pass(1_500); shot("4_race", 300)
            d.tap("steer_right"); d.pass(3_000); shot("5_race", 300)
            d.driveToFinish(); shot("6_result", 1500)
        }
    }
}
