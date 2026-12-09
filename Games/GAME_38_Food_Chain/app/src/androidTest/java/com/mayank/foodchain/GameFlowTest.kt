package com.mayank.foodchain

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

    @Test fun dragArrowsToBuildTheFieldChain() {
        val c = Chain(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("link_0")
            val h = c.habitat.chain
            for (i in 1 until h.size) { d.drag(c.level, h[i - 1], h[i]); c.link(h[i - 1], h[i]); if (!c.done) d.wait("link_$i") }
            d.wait("chain_done"); d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("link_0")
        }
    }

    @Test fun wrongEaterIsExplainedAndCostsAStar() {
        sp.edit().putInt("stars_6", 3).commit()
        val c = Chain(Levels.level(7))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_7"); d.wait("link_0")
            val wrong = c.level.cards.first { it.being != Being.SUN && it.being != c.next }.being
            d.link(Being.SUN, wrong); c.link(Being.SUN, wrong); d.wait("wrong"); assertTrue(d.has("link_0"))
            d.buildAll(c)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_7", 0))
        }
    }

    @Test fun longPondChainWithLabels() {
        sp.edit().putInt("stars_26", 3).commit()
        val n = (21..30).first { Levels.level(it).habitat == Habitat.POND }
        sp.edit().putInt("stars_${n - 1}", 3).commit()
        val c = Chain(Levels.level(n))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_$n"); d.wait("link_0"); d.tap("say")
            d.buildAll(c)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_$n", 0))
        }
    }

    @Test fun dailyChainBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("link_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
