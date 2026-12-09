package com.mayank.sinkorfloat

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
        shell("mkdir -p /sdcard/sinkfloat_screens"); shell("screencap -p /sdcard/sinkfloat_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_6"); val a = Lab(Levels.level(6)); d.wait("q_0"); shot("3_guess", 700)
            d.answer(a); d.answer(a); d.wait("q_2"); shot("4_tank", 700)
            val cur = a.current as Round.Predict; d.tap(if (cur.thing.floats) "float" else "sink"); a.guess(cur.thing.floats); d.wait("right"); shot("5_reveal", 300)
            d.tap("lab_back"); d.wait("level_22")
            d.tap("level_15"); val b = Lab(Levels.level(15))
            while (!b.done) d.answer(b)
            d.wait("result"); shot("6_result", 1500)
        }
    }
}
