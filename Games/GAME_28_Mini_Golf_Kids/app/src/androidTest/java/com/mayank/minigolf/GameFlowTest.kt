package com.mayank.minigolf

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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

    @Test fun straightHoleInAPuttOrTwo() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("course")
            val putts = d.playHole(Levels.course(1))
            d.wait("sunk"); d.wait("result"); assertTrue(putts <= 2); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("strokes_0")
        }
    }

    @Test fun pullingBackMovesTheBallAndCountsAPutt() {
        launchGame().use {
            sp.edit().putInt("stars_2", 3).commit(); d.tap("menu_play"); d.tap("level_3"); d.wait("course")
            val before = d.ball()
            d.putt(0f, .5f); assertTrue(d.has("strokes_0"))           // too gentle: nothing
            d.putt(6f, -6f); d.wait("strokes_1")
            assertNotEquals(before, d.ball())
            d.wait("help")  // help button appears after two putts
            d.putt(-3f, 3f); d.wait("strokes_2"); d.tap("help")
            d.playHole(Levels.course(3)); d.wait("result")
        }
    }

    @Test fun bumpersSandAndMirroredLaterHole() {
        sp.edit().putInt("stars_25", 3).commit()
        launchGame().use {
            d.tap("menu_play"); d.tap("level_26"); d.wait("course")
            d.playHole(Levels.course(26), max = 10)
            d.wait("sunk"); d.wait("result"); assertTrue(sp.getInt("stars_26", 0) >= 1)
        }
    }

    @Test fun dailyHoleBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("course")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
