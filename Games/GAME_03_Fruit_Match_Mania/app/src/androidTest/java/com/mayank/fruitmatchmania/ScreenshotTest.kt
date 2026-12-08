package com.mayank.fruitmatchmania

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Store screenshots of real gameplay. Run with -Pandroid.testInstrumentationRunnerArguments.screenshots=true. */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val inst = InstrumentationRegistry.getInstrumentation()
    private fun shell(c: String) = inst.uiAutomation.executeShellCommand(c).use { java.io.FileInputStream(it.fileDescriptor).readBytes() }
    private fun shot(name: String, settle: Long = 900) {
        rule.waitForIdle(); Thread.sleep(settle)
        shell("mkdir -p /sdcard/fruitmatchmania_screens"); shell("screencap -p /sdcard/fruitmatchmania_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        val sp = inst.targetContext.getSharedPreferences("game", 0)
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).apply()
        for (n in 1..17) sp.edit().putInt("stars_$n", if (n % 5 == 0) 2 else 3).apply()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("levels"); shot("2_levels")
            d.tap("level_18"); d.wait("cell_0"); d.pass(1200)
            val s = Shadow(Levels.level(18))
            repeat(3) { d.play(s, s.best()) }
            shot("3_play", 600)
            // The juicy moment: fruits popping with juice.
            val m = s.best(); s.apply(m)
            rule.mainClock.autoAdvance = false
            d.tap("cell_${m.first}"); d.tap("cell_${m.second}"); rule.mainClock.advanceTimeBy(330); shot("4_pop", 300)
            rule.mainClock.autoAdvance = true; d.pass(3_000)
            while (!s.won && s.moves > 0) d.play(s, s.best())
            d.wait("win_next", 10_000); shot("5_win", 1600)
        }
    }
}
