package com.mayank.tinychefworld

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

    @Test fun perfectBurgerDayGivesThreeStarsAndUnlocksDay2() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("kitchen")
            for (o in Kitchen.level(1)) d.cook(o)
            d.wait("result_next")
            assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("kitchen")
            assertTrue(d.has("ing_BUN_BOTTOM"))
        }
    }

    @Test fun wrongIngredientBouncesOffAndCostsAStar() {
        val orders = Kitchen.level(1)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("kitchen")
            d.tap("ing_BUN_TOP"); d.pass(400); d.tap("ing_CHEESE"); d.pass(400)
            d.wait("need_0")
            for (o in orders) d.cook(o)
            d.wait("result_levels")
            assertEquals(2, sp.getInt("stars_1", 0))
            d.tap("result_levels"); d.wait("level_2")
        }
    }

    @Test fun pizzaIsBakedInTheOven() {
        for (n in 1..5) sp.edit().putInt("stars_$n", 3).commit()
        launchGame().use {
            d.tap("menu_play"); d.tap("level_6"); d.wait("kitchen")
            assertTrue(d.has("ing_DOUGH"))
            for (o in Kitchen.level(6)) d.cook(o)
            d.wait("result_next")
            assertEquals(3, sp.getInt("stars_6", 0))
        }
    }

    @Test fun dailySpecialBackAndParentalGate() {
        val today = System.currentTimeMillis() / 86_400_000L
        launchGame().use {
            d.tap("menu_daily"); d.wait("kitchen")
            for (o in Kitchen.level(Kitchen.DAILY, today)) d.cook(o)
            d.wait("result_levels")
            assertEquals(3, sp.getInt("daily_$today", 0))
            d.tap("result_levels"); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
