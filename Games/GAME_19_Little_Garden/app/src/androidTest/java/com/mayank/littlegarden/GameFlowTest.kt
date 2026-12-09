package com.mayank.littlegarden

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

    @Test fun growAndPickTheWholeBasket() {
        val g = Garden(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("plot_0_empty")
            d.solve(g)
            d.wait("harvested"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("plot_0_empty")
        }
    }

    @Test fun wrongToolsShakeAndCostStars() {
        sp.edit().putInt("stars_7", 3).commit()
        val g = Garden(Levels.level(8))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_8"); d.wait("plot_0_empty")
            d.use(g, Tool.Water, 0)                                        // nothing to water: not a mistake
            d.use(g, Tool.Seed(g.level.order.keys.first()), 0); d.wait("plot_0_need_WATER")
            repeat(3) { d.use(g, Tool.Sun, 0) }                             // seeds always want water first
            d.wait("plot_0_need_WATER"); assertEquals(3, g.mistakes)
            d.solve(g); d.wait("result"); assertEquals(2, sp.getInt("stars_8", 0))
        }
    }

    @Test fun readThePlantLevelsStillGrow() {
        sp.edit().putInt("stars_15", 3).commit()
        val g = Garden(Levels.level(16))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_16"); d.wait("plot_0_empty")
            val c = g.level.order.keys.first()
            d.use(g, Tool.Seed(c), 0)
            while (!g.plots[0].ripe) d.use(g, g.toolFor(g.plots[0].need!!), 0)
            d.wait("plot_0_ripe"); d.use(g, Tool.Hand, 0); d.wait("plot_0_empty")
            d.wait("want_${c.name}_${g.wanted(c)}")
        }
    }

    @Test fun dailyGardenBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("plot_0_empty")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
