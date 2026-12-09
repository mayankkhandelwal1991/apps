package com.mayank.gkquiz

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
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

    @Test fun rollToTheTrophyAnsweringEverything() {
        val t = Trip(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("pos_0")
            while (!t.done) d.turn(t)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("pos_0")
        }
    }

    @Test fun wrongAnswersShowTheRightOne() {
        sp.edit().putInt("stars_11", 3).commit()
        val t = Trip(Levels.level(12))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_12"); d.wait("pos_0")
            var wrongs = 0
            while (!t.done) { val before = t.wrong; d.turn(t, wrong = wrongs < 3); if (t.wrong > before) wrongs++ }
            d.wait("result", 30_000); assertEquals(t.stars, sp.getInt("stars_12", 0))
        }
    }

    @Test fun hardQuestionsLate() {
        sp.edit().putInt("stars_24", 3).commit()
        val t = Trip(Levels.level(25))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_25"); d.wait("pos_0")
            while (!t.done) d.turn(t)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_25", 0))
        }
    }

    @Test fun dailyAdventureBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("pos_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
