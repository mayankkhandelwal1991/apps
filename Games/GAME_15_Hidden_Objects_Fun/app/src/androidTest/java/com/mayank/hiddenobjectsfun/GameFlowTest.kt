package com.mayank.hiddenobjectsfun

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

    @Test fun findEverythingForThreeStars() {
        val (t, _) = Levels.layout(1)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("scene")
            for ((i, p) in t.withIndex()) { d.wait("find_$i"); d.find(p); d.wait("found_$i") }
            d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("find_0")
        }
    }

    @Test fun tappingEmptySpotsAndDecoysFindsNothing() {
        val (t, dc) = Levels.layout(1)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("scene")
            d.tapScene(.5f, .03f); for (x in dc.take(3)) d.find(x)
            for (i in t.indices) assertTrue(d.has("find_$i"))
        }
    }

    @Test fun hintsShowOneThingAndCostStars() {
        sp.edit().putInt("stars_2", 1).commit()
        val (t, _) = Levels.layout(3)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_3"); d.wait("hints_3")
            d.tap("hint"); d.wait("hints_2"); d.tap("hint"); d.wait("hints_1")
            for (p in t) d.find(p)
            d.wait("result"); assertEquals(1, sp.getInt("stars_3", 0))
        }
    }

    @Test fun dailyHuntAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("scene"); d.wait("find_6")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
