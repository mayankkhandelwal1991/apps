package com.mayank.worldmapexplorer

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

    @Test fun findingFiveContinentsFillsThePassport() {
        val t = Trip(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1")
            repeat(Levels.ROUNDS) { d.answer(t) }
            d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("q_0")
        }
    }

    @Test fun wrongPlaceSaysWhereThePlaneIs() {
        sp.edit().putInt("stars_5", 3).commit()
        val t = Trip(Levels.level(6))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_6"); d.wait("q_0"); d.wait("landed")
            val other = Place.entries.first { !it.ocean && it != t.question!!.answer }
            d.tapMap(other.pin.first, other.pin.second); t.tap(other.pin.first, other.pin.second)
            d.wait("wrong_${other.name}"); assertTrue(d.has("q_0")); assertTrue(d.has("empty_0"))
            repeat(Levels.ROUNDS) { d.answer(t) }
            d.wait("result"); assertEquals(2, sp.getInt("stars_6", 0))
        }
    }

    @Test fun landmarksAnimalsAndOceansLater() {
        sp.edit().putInt("stars_25", 3).commit()
        val t = Trip(Levels.level(26))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_26")
            assertTrue(t.level.questions.all { it.kind != Kind.NAME || it.answer.ocean })
            d.tap("say")
            repeat(Levels.ROUNDS) { d.answer(t) }
            d.wait("result"); assertEquals(3, sp.getInt("stars_26", 0))
        }
    }

    @Test fun dailyJourneyBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("q_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
