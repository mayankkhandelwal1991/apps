package com.mayank.animalrescuepuzzle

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
        shell("mkdir -p /sdcard/animalrescuepuzzle_screens"); shell("screencap -p /sdcard/animalrescuepuzzle_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        val sp = inst.targetContext.getSharedPreferences("game", 0)
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).apply()
        for (n in 1..23) sp.edit().putInt("stars_$n", if (n % 5 == 0) 2 else 3).apply()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("levels"); shot("2_levels")
            d.tap("level_24"); d.wait("tile_0"); d.pass(600); shot("3_puzzle")
            val l = Levels.level(24)
            // Half the road joined (gold with paw prints) and a hint glowing.
            val half = l.path.take(l.path.size / 2)
            for (i in half) {
                val straight = l.solved[i] == (Dir.N or Dir.S) || l.solved[i] == (Dir.E or Dir.W)
                repeat(if (straight) (2 - l.turns[i] % 2) % 2 else (4 - l.turns[i]) % 4) { d.tap("tile_$i"); d.pass(120) }
            }
            d.tap("btn_hint"); d.pass(700); shot("4_joining", 400)
            // Finish: the baby walks home.
            d.tap("btn_restart"); d.pass(400); d.solve(l)
            d.wait("win_next", 15_000); shot("5_home", 1600)
        }
    }
}
