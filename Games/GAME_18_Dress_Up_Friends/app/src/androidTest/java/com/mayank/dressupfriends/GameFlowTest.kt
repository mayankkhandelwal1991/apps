package com.mayank.dressupfriends

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    @Test fun dressingRightForTheDayGivesThreeStars() {
        val c = Levels.challenge(1)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("stage")
            for (cat in c.needs) { d.wait("need_${cat.name}"); d.wear(d.right(c, cat)); d.wait("need_${cat.name}_ok") }
            d.tap("ready"); d.wait("dressed"); d.wait("result")
            assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("stage")
        }
    }

    @Test fun readyTooSoonThenHintCostsStars() {
        sp.edit().putInt("stars_6", 3).commit()
        val c = Levels.challenge(7)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_7"); d.wait("stage")
            d.wrong(c, c.needs[0])?.let { d.wear(it); assertTrue(d.has("item_${it.id}_worn")) }
            d.tap("ready"); assertFalse(d.has("dressed"))
            d.tap("hint")
            for (cat in c.needs) d.wear(d.right(c, cat))
            d.tap("ready"); d.wait("result"); assertEquals(1, sp.getInt("stars_7", 0))
        }
    }

    @Test fun tappingAgainTakesItOffAndClearEmptiesAll() {
        val c = Levels.challenge(1); val a = d.right(c, c.needs[0]); val b = d.right(c, c.needs[1])
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("stage")
            d.wear(a); d.wait("item_${a.id}_worn"); d.wear(a); d.wait("item_${a.id}"); assertFalse(d.has("item_${a.id}_worn"))
            d.wear(a); d.wear(b); d.wait("need_${c.needs[1].name}_ok")
            d.tap("clear"); d.wait("need_${c.needs[0].name}"); d.wait("need_${c.needs[1].name}")
        }
    }

    @Test fun dailyOutfitBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("stage"); d.tap("tab_EXTRA")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
