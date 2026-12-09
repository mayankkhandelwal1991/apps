package com.mayank.sinkorfloat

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

    @Test fun fiveRightGuessesGiveThreeStars() {
        val l = Lab(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1")
            repeat(Levels.ROUNDS) { d.answer(l) }
            d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("q_0")
        }
    }

    @Test fun aWrongGuessExplainsAndThingsStayInTheTank() {
        val l = Lab(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1")
            val first = (l.current as Round.Predict).thing
            d.answer(l, correct = false); d.wait("in_${first.name}"); assertTrue(d.has("round_1"))
            while (!l.done) d.answer(l)
            d.wait("result"); assertEquals(2, sp.getInt("stars_1", 0))
        }
    }

    @Test fun pickWhichOneSinksOnLaterLevels() {
        sp.edit().putInt("stars_23", 3).commit()
        val l = Lab(Levels.level(24))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_24")
            assertEquals(3, l.level.rounds.count { it is Round.Pick })
            d.tap("say")
            while (!l.done) d.answer(l)
            d.wait("result"); assertEquals(3, sp.getInt("stars_24", 0))
        }
    }

    @Test fun dailyExperimentBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("q_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
