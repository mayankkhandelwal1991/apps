package com.mayank.jigsawpuzzlekids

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
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putBoolean("sound", false).commit()
    }

    @Test fun dragEveryPieceIntoPlaceGivesThreeStars() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("board")
            for (i in 0 until Levels.cut(1).count) d.drag(i)
            d.wait("finished"); d.pass(2_500); d.wait("result")
            assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("board")
        }
    }

    @Test fun pieceDroppedInTheWrongPlaceStaysLooseAndCostsAStar() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("board")
            d.drag(0, dx = 1f, dy = 1f)                   // diagonally opposite slot
            assertTrue("not finished", !d.has("finished"))
            for (i in 0 until 4) d.drag(i)
            d.wait("finished"); d.pass(2_500); d.wait("result")
            assertEquals(2, sp.getInt("stars_1", 0))
        }
    }

    @Test fun ghostToggleIsRemembered() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.tap("ghost"); d.pass(200)
            assertEquals(false, sp.getBoolean("ghost", true))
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
