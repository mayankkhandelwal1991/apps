package com.mayank.abctracing

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performTouchInput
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
        shell("mkdir -p /sdcard/abctracing_screens"); shell("screencap -p /sdcard/abctracing_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..9) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("grid"); shot("2_letters")
            d.tap("glyph_1"); d.wait("board"); val a = Alphabet.glyph(1)
            d.trace(a, 0); d.trace(a, 1, part = .6f); shot("3_tracing", 300)
            d.trace(a, 1); d.trace(a, 2); d.wait("finished"); shot("4_apple", 1600)
            d.wait("result"); d.tap("result_levels"); d.tap("tab_1"); d.tap("glyph_33"); d.wait("board")       // g
            rule.onAllNodesWithTag("crayon_3")[0].performTouchInput { down(center); up() }; d.trace(Alphabet.glyph(33), 0); d.trace(Alphabet.glyph(33), 1, part = .5f); shot("5_lowercase", 300)
            d.tap("trace_back"); d.tap("tab_2"); d.wait("grid"); d.tap("glyph_58"); d.wait("board"); d.traceAll(Alphabet.glyph(58)); d.wait("finished"); shot("6_number", 1600)
        }
    }
}
