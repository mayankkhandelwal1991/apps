package com.mayank.skyhop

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

    @Test fun carefulFlyingReachesTheNest() {
        val gaps = Levels.level(1).gaps.size
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("tap_to_fly")
            d.tap("sky"); d.pilot()
            d.wait("landed"); d.wait("passed_$gaps"); d.wait("result")
            assertTrue(sp.getInt("stars_1", 0) >= 2)
            d.enter("result_next"); d.wait("tap_to_fly")
        }
    }

    @Test fun nothingMovesUntilTheFirstTap() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("tap_to_fly")
            d.step(3_000); assertTrue(d.has("tap_to_fly")); assertTrue(d.has("passed_0"))
        }
    }

    @Test fun bumpingCloudsNeverEndsTheFlight() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.tap("sky")
            var t = 0L; while (!d.has("landed") && t < 120_000) { d.step(50); t += 50 }   // no flapping at all
            d.wait("landed"); d.wait("result"); assertEquals(1, sp.getInt("stars_1", 0))
        }
    }

    @Test fun dailyFlightBackAndParentalGate() {
        launchGame().use {
            d.enter("menu_daily"); d.wait("tap_to_fly")
            Espresso.pressBack(); d.release(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
