package com.mayank.fruitmatchmania

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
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

    @Test fun winLevelOneWithRealSwaps() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("cell_0")
            val s = Shadow(Levels.level(1))
            while (!s.won) { assertTrue("ran out of moves", s.moves > 0); d.play(s, s.best()) }
            d.wait("win_next", 10_000)
        }
        assertTrue(sp.getInt("stars_1", 0) >= 1)
        launchGame().use { d.tap("menu_play"); d.tap("level_2"); d.wait("cell_0") }      // level 2 open after restart
    }

    @Test fun swapThatMatchesNothingCostsNoMove() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("cell_0")
            val s = Shadow(Levels.level(1))
            val good = s.board.moves().toSet()
            val bad = (0 until Levels.W * Levels.H - 1).first { it % Levels.W < Levels.W - 1 && (it to it + 1) !in good }
            d.tap("cell_$bad"); d.tap("cell_${bad + 1}"); d.pass(700)
            rule.onAllNodesWithTag("moves")[0].assertTextEquals("${Levels.level(1).moves}")
        }
    }

    @Test fun runningOutOfMovesOffersTryAgain() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("cell_0")
            val s = Shadow(Levels.level(1))
            while (s.moves > 0 && !s.won) d.play(s, s.worst())
            if (s.won) return@use                                   // a lucky cascade won anyway: nothing to check
            d.wait("lose_retry", 10_000); d.tap("lose_retry")
            d.wait("cell_0"); rule.onAllNodesWithTag("moves")[0].assertTextEquals("${Levels.level(1).moves}")
        }
    }

    @Test fun backPausesAndDailyStarts() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("cell_0")
            Espresso.pressBack(); d.tap("pause_resume"); d.wait("cell_0")
            Espresso.pressBack(); d.tap("pause_levels"); d.wait("menu_play")
        }
    }

    @Test fun parentalGateAndExitDialog() {
        launchGame().use {
            d.tap("menu_share"); d.wait("gate_answer")
            d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
