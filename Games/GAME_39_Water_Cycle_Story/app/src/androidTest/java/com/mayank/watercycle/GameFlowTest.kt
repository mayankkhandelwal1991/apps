package com.mayank.watercycle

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

    @Test fun oneCycleFillsTheDuckLake() {
        val c = Cycle(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("stage_EVAPORATION")
            d.cycle(c, swipe = true)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("stage_EVAPORATION")
        }
    }

    @Test fun wrongTapGivesAHint() {
        sp.edit().putInt("stars_1", 3).commit()
        val c = Cycle(Levels.level(2))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_2"); d.wait("stage_EVAPORATION")
            d.tap("cloud"); c.act(Action.CLOUD); d.wait("hint"); d.tap("wind"); c.act(Action.WIND)
            d.cycle(c)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_2", 0))
        }
    }

    @Test fun snowyQuizLevelNeedsMelting() {
        sp.edit().putInt("stars_11", 3).commit()
        val c = Cycle(Levels.level(12))
        assertTrue(c.level.snow && c.level.quiz)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_12"); d.wait("stage_EVAPORATION")
            while (c.stage != Stage.MELTING) d.step(c)
            d.wait("stage_MELTING")
            while (!c.done) d.cycle(c)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_12", 0))
        }
    }

    @Test fun dailyStoryBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("stage_EVAPORATION")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
