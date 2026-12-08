package com.mayank.happypetworld

import androidx.compose.ui.geometry.Offset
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
        shell("mkdir -p /sdcard/happypetworld_screens"); shell("screencap -p /sdcard/happypetworld_screens/$name.png")
    }

    @Test fun captureStoreScreenshots() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("screenshots") == "true")
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).commit()
        launchGame().use {
            d.wait("menu_play"); shot("1_menu", 1500)
            d.tap("menu_play"); d.tap("adopt_kind_0"); d.wait("adopt_go"); shot("2_adopt")
            d.tap("adopt_go"); d.wait("room")
        }
        sp.edit().putString("pet", Pet(0, "Buddy", 35, 30, 70, 80, 120, 85, setOf("hat_none", "room_sky", "hat_party", "hat_bow", "room_peach"), "hat_party", "room_peach", System.currentTimeMillis()).encode()).commit()
        launchGame().use {
            d.tap("menu_play"); d.wait("room"); d.pat(); shot("3_room", 300)
            d.tap("act_feed")
            rule.mainClock.autoAdvance = false
            d.tap("food_0"); rule.mainClock.advanceTimeBy(820); shot("4_feed", 200)
            rule.mainClock.autoAdvance = true; d.pass(1_500); d.tap("mode_done")
            d.tap("act_bath")
            rule.onAllNodesWithTag("room")[0].performTouchInput {
                val s = minOf(width, height) * .2f; val cx = width / 2f; val cy = height * .55f
                down(Offset(cx - s, cy - s)); for (row in 0 until 4) for (k in 0..10) moveTo(Offset(cx + (if (row % 2 == 0) -1f + k * .2f else 1f - k * .2f) * s, cy + (-1f + row * .4f) * s), 16); up()
            }
            shot("5_bath", 400)
            d.tap("mode_done"); d.tap("act_shop"); d.wait("shop_close"); shot("6_shop")
            d.tap("shop_close"); d.tap("act_sleep"); shot("7_sleep", 1600)
        }
    }
}
