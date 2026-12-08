package com.mayank.animalrescuepuzzle

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test fun fewestTurnsGiveThreeStarsAndOpenLevelTwo() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("tile_0")
            d.solve(Levels.level(1)); d.pass(8_000)
            d.wait("win_next", 10_000)
        }
        assertEquals(3, sp.getInt("stars_1", 0))
        launchGame().use { d.tap("menu_play"); d.tap("level_2"); d.wait("tile_0") }
    }

    @Test fun notDoneUntilTheLastTileTurns() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("tile_0")
            d.solve(Levels.level(1), skipLast = true); d.pass(3_000)
            assertFalse(d.has("win_next"))
            val min = Puzzle(Levels.level(1)).minTaps
            rule.onAllNodesWithTag("taps")[0].assertTextEquals("Turns ${min - 1}")
        }
    }

    @Test fun rocksDoNotTurnAndRestartResets() {
        launchGame().use {
            val l = Levels.level(1)
            d.tap("menu_play"); d.tap("level_1"); d.wait("tile_0")
            val rock = l.solved.indexOfFirst { it == 0 }
            if (rock >= 0) { d.tap("tile_$rock"); rule.onAllNodesWithTag("taps")[0].assertTextEquals("Turns 0") }
            d.tap("tile_${l.path[0]}"); rule.onAllNodesWithTag("taps")[0].assertTextEquals("Turns 1")
            d.tap("btn_restart"); rule.onAllNodesWithTag("taps")[0].assertTextEquals("Turns 0")
            d.tap("btn_hint"); d.pass(500)                     // hint only lights a tile, it costs no turn
            rule.onAllNodesWithTag("taps")[0].assertTextEquals("Turns 0")
        }
    }

    @Test fun dailyRescueCanBeFinished() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("tile_0")
            d.solve(Levels.daily(System.currentTimeMillis() / 86_400_000L)); d.pass(10_000)
            d.wait("win_levels", 10_000)
        }
    }

    @Test fun backPausesParentalGateAndExit() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("tile_0")
            Espresso.pressBack(); d.tap("pause_resume"); d.wait("tile_0")
            Espresso.pressBack(); d.tap("pause_levels"); d.wait("levels")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_rate"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
