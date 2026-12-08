package com.mayank.bubblepopfriends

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
        shell("mkdir -p /sdcard/bubblepopfriends_screens"); shell("screencap -p /sdcard/bubblepopfriends_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        val sp = inst.targetContext.getSharedPreferences("game", 0)
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).apply()
        for (n in 1..20) sp.edit().putInt("stars_$n", if (n % 6 == 0) 2 else 3).apply()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("levels"); shot("2_levels")
            d.tap("level_21"); d.wait("board"); d.pass(800)
            val m = Mirror(Levels.level(21))
            // Aiming: the dotted guide with a wall bounce.
            val a = m.best(); m.game.shoot(a)
            d.shootAt(a) { d.pass(300); shot("3_aim", 500) }
            repeat(2) { val b = m.best(); m.game.shoot(b); d.shootAt(b) }
            // The pop moment: freeze the clock just after the bubble lands.
            val b = m.best(); m.game.shoot(b)
            rule.mainClock.autoAdvance = false
            d.shootAtFrozen(b, 820) { shot("4_pop", 300) }
            rule.mainClock.autoAdvance = true; d.pass(2_000)
            while (!m.game.won && m.game.shotsLeft > 0) { val c = m.best(); m.game.shoot(c); d.shootAt(c) }
            d.wait("win_next", 10_000); shot("5_win", 1600)
        }
    }
}
