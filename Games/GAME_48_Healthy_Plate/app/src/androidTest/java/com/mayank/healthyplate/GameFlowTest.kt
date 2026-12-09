package com.mayank.healthyplate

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

    @Test fun fillFourHealthyPlates() {
        val k = Kitchen(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("round_0")
            while (!k.done) d.meal(k)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("round_0")
        }
    }

    @Test fun treatsAndTooMuchAreOops() {
        sp.edit().putInt("stars_5", 3).commit()
        val k = Kitchen(Levels.level(6))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_6"); d.wait("round_0")
            val r = k.current as Round.Plate
            d.food(k, r.shelf.first { it.group == Group.TREAT }); d.wait("wrong")
            val fruit = r.shelf.filter { it.group == Group.FRUIT }
            d.food(k, fruit[0]); d.wait("on_${fruit[0].name}"); d.food(k, fruit[1]); d.wait("wrong")
            for ((g, c) in r.need) if (g != Group.FRUIT) for (f in r.shelf.filter { it.group == g }.take(c)) d.food(k, f)
            d.wait("round_1", 15_000)
            while (!k.done) d.meal(k)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_6", 0))
        }
    }

    @Test fun fullPlateWithDairyAndASnackRound() {
        sp.edit().putInt("stars_21", 3).commit()
        val k = Kitchen(Levels.level(22))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_22"); d.wait("round_0"); d.tap("say")
            while (!k.done) d.meal(k)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_22", 0))
        }
    }

    @Test fun dailyLunchBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("round_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
