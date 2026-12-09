package com.mayank.watercycle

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
        shell("mkdir -p /sdcard/watercycle_screens"); shell("screencap -p /sdcard/watercycle_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_14"); val c = Cycle(Levels.level(14)); d.wait("stage_EVAPORATION")
            repeat(3) { d.step(c) }; shot("3_vapour", 800)
            while (c.stage != Stage.PRECIPITATION) d.step(c)
            d.step(c); shot("4_rain", 900)
            while (c.stage != Stage.COLLECTION) d.step(c)
            Thread.sleep(1200)   // (a shot here matched the quiz shot)
            c.collected(); d.wait("quiz", 15_000); shot("6_quiz", 600)
            val q = c.question!!; d.tap("choice_${q.stage.name}"); c.answer(q.stage)
            while (!c.done) d.cycle(c)
            d.wait("result", 30_000); shot("7_result", 1500)
        }
    }
}
