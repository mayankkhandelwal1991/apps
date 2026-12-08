package com.mayank.sweetcandysort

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

    @Test fun perfectSortingGivesThreeStarsAndUnlocksLevel2() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("factory")
            d.sortAll(Levels.level(1).jars)
            assertEquals(3, sp.getInt("stars_1", 0))
            d.enter("result_next"); d.wait("factory")
        }
    }

    @Test fun wrongJarBouncesBackAndCostsAStar() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("factory")
            d.sortAll(Levels.level(1).jars, wrongFirst = true)
            assertEquals(2, sp.getInt("stars_1", 0))
        }
    }

    @Test fun missedCandiesComeBack() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("factory")
            d.pass(16_000)                                    // let the first candies roll off the belt
            assertTrue("candies still coming", d.candies().isNotEmpty() || run { d.pass(3_000); d.candies().isNotEmpty() })
            d.sortAll(Levels.level(1).jars)
            assertTrue(sp.getInt("stars_1", 0) in 1..2)
        }
    }

    @Test fun dailyTreatBackAndParentalGate() {
        val today = System.currentTimeMillis() / 86_400_000L
        launchGame().use {
            d.enter("menu_daily"); d.wait("factory")
            d.sortAll(Levels.level(Levels.DAILY, today).jars)
            assertTrue(sp.getInt("daily_$today", 0) >= 1)
            d.tap("result_levels"); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
