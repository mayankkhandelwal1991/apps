package com.mayank.recyclehero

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

    @Test fun flickEverythingIntoTheRightBins() {
        val y = Yard(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("right_0")
            while (!y.done) d.flick(y)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("right_0"); d.release()
        }
    }

    @Test fun wrongBinAndTooSlowCostStars() {
        sp.edit().putInt("stars_7", 3).commit()
        val y = Yard(Levels.level(8))
        launchGame().use {
            d.tap("menu_play"); d.enter("level_8"); d.wait("right_0")
            d.sort(y, y.level.bins.first { it != y.item!!.bin }); d.wait("right_0")
            // let one roll off the belt
            d.wait("ready"); y.toss(null); d.wait("item_${y.index}", 20_000)
            while (!y.done) d.sort(y)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_8", 0)); d.release()
        }
    }

    @Test fun fiveBinsAndAStreak() {
        sp.edit().putInt("stars_24", 3).commit()
        val y = Yard(Levels.level(25))
        launchGame().use {
            d.tap("menu_play"); d.enter("level_25"); d.wait("bin_${Bin.METAL.name}")
            repeat(3) { d.sort(y) }; d.wait("streak_3")
            while (!y.done) d.sort(y)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_25", 0)); d.release()
        }
    }

    @Test fun dailySortBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("right_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
