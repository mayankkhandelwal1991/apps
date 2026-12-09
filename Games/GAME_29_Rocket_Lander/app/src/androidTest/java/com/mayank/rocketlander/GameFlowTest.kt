package com.mayank.rocketlander

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val sp = InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("game", 0)

    @Before fun fresh() {
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
    }

    @Test fun gentleLandingDeliversTheParcel() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("ready")
            d.pilot()
            d.wait("all_delivered"); d.wait("result", 10_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.enter("result_next"); d.wait("delivered_0"); d.release()
        }
    }

    @Test fun droppingWithoutTheEngineBouncesThenLands() {
        launchGame().use {
            sp.edit().putInt("stars_1", 3).commit(); d.tap("menu_play"); d.enter("level_2"); d.wait("ready")
            d.hold(true); d.step(50); d.hold(false)     // start, then just fall
            var k = 0; while (!d.has("landed") && !d.has("all_delivered") && k++ < 600) d.step(50)
            assertTrue(d.has("landed") || d.has("all_delivered"))   // a hard fall bounces (boing), then it settles
            d.pilot(); d.wait("result", 10_000); assertTrue(sp.getInt("stars_2", 0) in 1..2)
            d.release()
        }
    }

    @Test fun windyThreePadFlightWithASlidingPad() {
        sp.edit().putInt("stars_23", 3).commit()
        launchGame().use {
            d.tap("menu_play"); d.enter("level_24"); d.wait("ready")
            d.pilot(until = { d.has("delivered_1") }); d.wait("delivered_1")
            d.pilot(); d.wait("all_delivered"); d.wait("result", 10_000); assertTrue(sp.getInt("stars_24", 0) >= 2)
            d.release()
        }
    }

    @Test fun dailyFlightBackAndParentalGate() {
        launchGame().use {
            d.enter("menu_daily"); d.wait("ready")
            Espresso.pressBack(); d.release(); rule.waitUntil(10_000) { d.has("menu_play") }
            d.tap("menu_share"); rule.waitUntil(10_000) { d.has("gate_answer") }; d.tap("gate_1"); d.tap("gate_✔"); rule.waitUntil(10_000) { d.has("gate_answer") }
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); rule.waitUntil(10_000) { d.has("menu_play") }
        }
    }
}
