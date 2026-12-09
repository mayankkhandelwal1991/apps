package com.mayank.monumentbuilder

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

    @Test fun buildThePyramidBottomUp() {
        val b = Build(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("placed_0")
            d.buildAll(b); d.wait("flag")
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("placed_0")
        }
    }

    @Test fun topPieceFirstNeedsSupport() {
        sp.edit().putInt("stars_2", 3).commit()
        val b = Build(Levels.level(3))   // Taj Mahal
        launchGame().use {
            d.tap("menu_play"); d.tap("level_3"); d.wait("placed_0")
            val top = b.m.parts.lastIndex
            d.put(b, top, top); d.wait("wrong"); assertTrue(d.has("placed_0"))
            d.buildAll(b)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_3", 0))
        }
    }

    @Test fun decoyPieceAndCountryQuiz() {
        sp.edit().putInt("stars_22", 3).commit()
        val b = Build(Levels.level(23))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_23"); d.wait("placed_0")
            d.put(b, Levels.DECOY, b.nextBuildable()!!); d.wait("wrong"); d.gone("piece_DECOY")
            d.tap("say"); d.buildAll(b)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_23", 0))
        }
    }

    @Test fun dailyMonumentBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("placed_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
