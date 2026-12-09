package com.mayank.coinshop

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

    @Test fun fiveCustomersPaidExactly() {
        val s = Shop(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("order_0")
            while (!s.done) d.serve(s)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("order_0")
        }
    }

    @Test fun tooMuchThenTakeACoinBack() {
        sp.edit().putInt("stars_9", 3).commit()
        val s = Shop(Levels.level(10))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_10"); d.wait("order_0")
            for (c in s.fewest(s.want)) d.coin(s, c)
            d.coin(s, 1); d.tap("give"); s.hand(); d.wait("wrong")
            d.tap("counter_${s.counter.lastIndex}"); s.remove(s.counter.lastIndex); d.wait("total_${s.total}")
            d.tap("give"); s.hand()
            while (!s.done) { d.wait("order_${s.order}", 15_000); d.wait("total_0"); d.serve(s) }
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_10", 0))
        }
    }

    @Test fun givingChangeOnLateDays() {
        sp.edit().putInt("stars_26", 3).commit()
        val s = Shop(Levels.level(27))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_27"); d.wait("order_0"); d.tap("say")
            while (!s.done) { if (s.current!!.mode == Mode.CHANGE) d.wait("given_${s.current!!.given}"); d.serve(s) }
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_27", 0))
        }
    }

    @Test fun dailyShopBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("order_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
