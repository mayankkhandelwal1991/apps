package com.mayank.animalhomes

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
        shell("mkdir -p /sdcard/animalhomes_screens"); shell("screencap -p /sdcard/animalhomes_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_4"); val a = Trip(Levels.level(4)); d.wait("delivered_0"); shot("3_balloon", 800)
            d.deliver(a); d.deliver(a); d.tap("map_${a.animal!!.home.name}"); d.wait("over_${a.animal!!.home.name}"); shot("4_animals_home", 900)
            d.tap("homes_back"); d.wait("level_22")
            d.tap("level_18"); val b = Trip(Levels.level(18))
            val wrong = b.level.homes.first { it != b.animal!!.home }
            d.deliver(b, wrong); shot("5_wrong_home", 300)
            while (!b.done) d.deliver(b)
            d.wait("result"); shot("6_result", 1500)
        }
    }
}
