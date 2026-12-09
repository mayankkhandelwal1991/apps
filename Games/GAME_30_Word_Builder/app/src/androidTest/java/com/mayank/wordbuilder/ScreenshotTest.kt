package com.mayank.wordbuilder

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
        shell("mkdir -p /sdcard/wordbuilder_screens"); shell("screencap -p /sdcard/wordbuilder_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
        for (n in 1..21) sp.edit().putInt("stars_$n", 3 - n % 2).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("level_22"); shot("2_levels")
            d.tap("level_3"); val a = Spell(Levels.level(3)); d.wait("spelling")
            val i = a.next(); d.tap("tile_$i"); a.tap(i); d.wait("filled_1"); shot("3_spelling", 400)
            d.tap("word_back"); d.wait("level_22")
            d.tap("level_22"); val b = Spell(Levels.level(22)); d.wait("spelling")
            repeat(2) { val k = b.next(); d.tap("tile_$k"); b.tap(k) }; d.tap("hint"); shot("4_hint", 400)
            d.tap("word_back"); d.wait("level_22")
            d.tap("level_15"); val c = Spell(Levels.level(15))
            repeat(Levels.ROUNDS - 1) { d.spellWord(c) }
            d.wait("spelling"); while (c.filled < c.word.text.length - 1) { val k = c.next(); d.tap("tile_$k"); c.tap(k) }
            val k = c.next(); d.tap("tile_$k"); c.tap(k); d.wait("word_done"); shot("5_word_done", 500)
            d.wait("result"); shot("6_result", 1200)
        }
    }
}
