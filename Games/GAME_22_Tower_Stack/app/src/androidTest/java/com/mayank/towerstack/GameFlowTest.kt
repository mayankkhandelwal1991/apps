package com.mayank.towerstack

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

    @Test fun perfectDropsBuildTheTowerForThreeStars() {
        val target = Levels.level(1).target
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1")
            repeat(target) { i -> d.dropAligned(); d.wait("height_${i + 1}") }
            d.wait("built"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.enter("result_next"); d.wait("height_0")
        }
    }

    @Test fun offCentreDropsStillStack() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1")
            // drop as soon as possible: the first block starts at the far side, so most drops are trimmed or missed
            var k = 0; while (!d.has("built") && k++ < 40) { d.step(300); d.dropNow() }
            if (!d.has("built")) while (!d.has("built")) d.dropAligned()
            d.wait("result"); assertTrue(sp.getInt("stars_1", 0) in 1..3)
        }
    }

    @Test fun droppingStraightAwayIsTrimmedNotPerfect() {
        sp.edit().putInt("stars_4", 3).commit()
        launchGame().use {
            d.tap("menu_play"); d.enter("level_5")
            d.tap("stack"); d.step(100)                       // the block starts at the edge of its swing
            assertFalse(d.has("word_Perfect!")); d.step(300); d.wait("height_1")
            d.dropAligned(); d.wait("height_2")
        }
    }

    @Test fun dailyTowerBackAndParentalGate() {
        launchGame().use {
            d.enter("menu_daily"); d.wait("height_0")
            Espresso.pressBack(); d.release(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
