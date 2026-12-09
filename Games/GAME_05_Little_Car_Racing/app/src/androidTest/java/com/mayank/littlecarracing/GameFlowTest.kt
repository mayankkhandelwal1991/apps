package com.mayank.littlecarracing

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putBoolean("sound", false).commit()
    }

    @Test fun countdownThenRaceToTheFinishAndUnlockRace2() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.go()
            d.step(700); d.wait("countdown"); d.step(3_000); d.wait("steer_left")
            d.step(1_000); assertFalse("GO! must clear once the race is on", d.has("countdown"))
            d.driveToFinish()
            assertTrue(sp.getInt("stars_1", 0) >= 1)
            d.tap("result_next"); d.wait("race_go")
        }
    }

    @Test fun steeringButtonsChangeLanesWithinTheRoad() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.go(); d.step(3_000); d.wait("steer_left")
            d.wait("lane_1")
            d.tap("steer_right"); d.step(100); d.wait("lane_2")
            d.tap("steer_right"); d.step(100); d.wait("lane_2")
            d.tap("steer_left"); d.tap("steer_left"); d.step(100); d.wait("lane_0")
            d.tap("steer_left"); d.step(100); d.wait("lane_0")
            rule.mainClock.autoAdvance = true
        }
    }

    @Test fun lockedCarCannotBePickedUnlockedCanAndIsRemembered() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("car_1")
            d.tap("car_1"); assertEquals(0, sp.getInt("car", 0))
        }
        for (n in 1..4) sp.edit().putInt("stars_$n", 3).commit()
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.tap("car_1"); d.pass(200)
            assertEquals(1, sp.getInt("car", 0))
        }
    }

    @Test fun dailyRaceBackAndParentalGate() {
        val today = System.currentTimeMillis() / 86_400_000L
        launchGame().use {
            d.tap("menu_daily"); d.go(); d.step(3_000)
            d.driveToFinish()
            assertTrue(sp.getInt("daily_$today", 0) >= 1)
            d.tap("result_levels"); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
