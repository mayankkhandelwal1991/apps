package com.mayank.babypianomusic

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
        shell("mkdir -p /sdcard/babypianomusic_screens"); shell("screencap -p /sdcard/babypianomusic_screens/$name.png")
    }
    /** Holds keys down while the screenshot is taken so the animals are singing. */
    private fun holdAndShoot(keys: List<Int>, name: String) {
        for (k in keys) rule.onAllNodesWithTag("key_$k")[0].performTouchInput { down(center) }
        rule.waitForIdle(); shot(name, 350)
        for (k in keys) rule.onAllNodesWithTag("key_$k")[0].performTouchInput { up() }
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).commit()
        for (i in Songs.all.indices) sp.edit().putBoolean("heard_$i", true).putInt("stars_${i + 1}", if (i < 6) 3 - i % 2 else 0).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.wait("home_songs"); shot("2_home")
            d.tap("home_instr_0"); d.wait("key_0"); holdAndShoot(listOf(2, 5), "3_piano")
            d.tap("instr_1"); holdAndShoot(listOf(3), "4_xylophone")
            d.tap("instr_2"); holdAndShoot(listOf(1, 6), "5_bells")
            d.tap("free_back"); d.tap("home_songs"); d.wait("songbook"); shot("6_songbook")
            d.tap("song_3"); d.wait("key_0"); for (n in Songs.all[3].notes.take(9)) d.key(n); shot("7_song", 500)
        }
    }
}
