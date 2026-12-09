package com.mayank.slidepuzzle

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

    @Test fun solvingWithFewMovesGivesThreeStars() {
        val b = Levels.board(1)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("board")
            d.slide(b, b.solution())
            d.wait("solved"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("moves_0")
        }
    }

    @Test fun tilesAwayFromTheGapDoNotMove() {
        val b = Levels.board(1)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("board")
            val blank = b.blankPos()
            val far = (0 until 9).first { it / 3 != blank / 3 && it % 3 != blank % 3 }
            d.tap("tile_${b.cells[far]}"); assertTrue(d.has("moves_0"))
        }
    }

    @Test fun fourByFourWithPeekAndNumbers() {
        sp.edit().putInt("stars_20", 3).commit()
        val b = Levels.board(21)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_21"); d.wait("board")
            d.tap("peek"); d.wait("peeking"); d.gone("peeking")
            d.tap("numbers")
            d.slide(b, b.solution())
            d.wait("solved"); d.wait("result"); assertEquals(3, sp.getInt("stars_21", 0))
        }
    }

    @Test fun dailyPuzzleBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("board")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
