package com.mayank.animalhomes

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

    @Test fun deliveringEveryAnimalGivesThreeStars() {
        val t = Trip(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("over_OCEAN")
            d.deliver(t, byBalloon = true)
            while (!t.done) d.deliver(t)
            d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("delivered_0")
        }
    }

    @Test fun swipingMovesTheWorldAndAWrongHomeBouncesBack() {
        val t = Trip(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("over_OCEAN")
            d.swipeWorld(); d.wait("over_DESERT")
            val a = t.animal!!; val wrong = t.level.homes.first { it != a.home }
            d.deliver(t, wrong); assertTrue(d.has("wrong")); assertTrue(d.has("delivered_0")); assertTrue(t.animal == a)
            while (!t.done) d.deliver(t)
            d.wait("result"); assertEquals(2, sp.getInt("stars_1", 0))
        }
    }

    @Test fun sixHomesWithoutNames() {
        sp.edit().putInt("stars_20", 3).commit()
        val t = Trip(Levels.level(21))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_21"); d.wait("delivered_0")
            assertEquals(6, t.level.homes.size); for (h in t.level.homes) d.wait("map_${h.name}")
            d.tap("say")
            while (!t.done) d.deliver(t)
            d.wait("result"); assertEquals(3, sp.getInt("stars_21", 0))
        }
    }

    @Test fun dailyTripBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("delivered_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
