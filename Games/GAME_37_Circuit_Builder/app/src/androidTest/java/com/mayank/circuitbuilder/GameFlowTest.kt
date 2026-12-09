package com.mayank.circuitbuilder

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
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).commit()
    }

    @Test fun lightTheFirstBulbWithFewestTurns() {
        val b = Board(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("goal")
            d.wireUp(b); d.wait("lit"); assertTrue(b.solved())
            d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("goal")
        }
    }

    @Test fun switchMustBeClosed() {
        sp.edit().putInt("stars_14", 3).commit()
        val b = Board(Levels.level(15))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_15"); d.wait("switch_open")
            d.wireUp(b, closeSwitch = false); assertFalse(d.has("lit")); assertTrue(d.has("goal"))
            d.wireUp(b); d.wait("switch_closed"); d.wait("lit")
            d.wait("result"); assertEquals(3, sp.getInt("stars_15", 0))
        }
    }

    @Test fun extraTurnsCostAStar() {
        sp.edit().putInt("stars_8", 3).commit()
        val b = Board(Levels.level(9))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_9"); d.wait("goal")
            val i = b.tiles.indexOfFirst { it.turns }
            repeat(8) { d.cell(b, i / b.cols, i % b.cols) }
            d.tap("say"); d.wireUp(b); d.wait("lit")
            d.wait("result"); assertEquals(2, sp.getInt("stars_9", 0))
        }
    }

    @Test fun dailyCircuitBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("goal")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
