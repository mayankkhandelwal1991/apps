package com.mayank.timemachine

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

    @Test fun buildTheFirstTimelinePerfectly() {
        val tl = Timeline(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("placed_1")
            d.placeAll(tl)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            assertTrue(tl.placed.zipWithNext().all { (a, b) -> a.ago > b.ago })
            d.tap("result_next"); d.wait("placed_1")
        }
    }

    @Test fun wrongGapIsExplained() {
        sp.edit().putInt("stars_5", 3).commit()
        val tl = Timeline(Levels.level(6))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_6"); d.wait("now_${tl.current!!.name}")
            val g = tl.rightGap(); val bad = if (g == 0) 1 else 0
            d.tap("gap_$bad"); tl.place(bad); d.wait("wrong"); assertTrue(d.has("placed_1"))
            d.placeAll(tl)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_6", 0))
        }
    }

    @Test fun sevenMomentsWithoutYears() {
        sp.edit().putInt("stars_24", 3).commit()
        val tl = Timeline(Levels.level(25))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_25"); d.wait("placed_1"); d.tap("say")
            d.placeAll(tl)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_25", 0))
            d.wait("row_6_${tl.placed[6].name}")
        }
    }

    @Test fun dailyTripBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("placed_1")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
