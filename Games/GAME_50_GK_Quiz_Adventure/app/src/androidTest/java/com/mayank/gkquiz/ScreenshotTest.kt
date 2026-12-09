package com.mayank.gkquiz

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
        shell("mkdir -p /sdcard/quiz_screens"); shell("screencap -p /sdcard/quiz_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_14"); val t = Trip(Levels.level(14)); d.wait("pos_0"); shot("3_board", 1000)
            // roll until a question opens, and capture it before answering
            while (true) {
                d.wait("ready"); d.tap("roll"); val step = t.roll(); d.wait("pos_${t.pos}", 20_000)
                if (step == Step.ASK) break
            }
            val q = t.question!!; d.wait("q_${q.id}"); shot("4_question", 900)
            d.tapHeld("opt_${q.answer}"); t.answer(q.answer); shot("5_right", 200); d.release()
            d.gone("q_${q.id}"); if (!t.done) d.wait("ready", 15_000)
            repeat(2) { if (!t.done) d.turn(t) }; shot("6_progress", 600)
            while (!t.done) d.turn(t)
            d.wait("result", 30_000); shot("7_result", 1500)
        }
    }
}
