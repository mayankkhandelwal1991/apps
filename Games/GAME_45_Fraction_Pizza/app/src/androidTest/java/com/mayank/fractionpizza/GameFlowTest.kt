package com.mayank.fractionpizza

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

    @Test fun cutTopAndServeFivePizzas() {
        val k = Kitchen(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("order_0")
            while (!k.done) d.serve(k)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("order_0")
        }
    }

    @Test fun wrongCutAndTooManySlices() {
        sp.edit().putInt("stars_9", 3).commit()
        val k = Kitchen(Levels.level(10))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_10"); d.wait("order_0")
            val o = k.order as Order.CutAndTop
            val bad = Levels.CUTS.first { it != o.frac.d }
            d.wait("ready"); d.tap("cut_$bad"); k.cut(bad); d.wait("wrong")
            d.tap("cut_${o.frac.d}"); k.cut(o.frac.d); d.wait("topped_0_of_${o.frac.d}")
            repeat(k.need + 1) { d.slice(k, it) }
            d.tap("serve"); k.serve(); d.wait("wrong")
            d.slice(k, k.need); d.tap("serve"); k.serve()
            while (!k.done) { d.wait("order_${k.index}", 15_000); d.serve(k) }
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_10", 0))
        }
    }

    @Test fun equivalentSlicesAndComparing() {
        sp.edit().putInt("stars_22", 3).commit()
        val k = Kitchen(Levels.level(23))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_23"); d.wait("order_0"); d.tap("say")
            while (!k.done) d.serve(k)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_23", 0))
        }
    }

    @Test fun dailyPizzasBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("order_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
