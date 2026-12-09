package com.mayank.molepop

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

    @Test fun boopEveryMoleForThreeStars() {
        val lv = Levels.level(1)
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.wait("ready")
            d.play(lv.holes)
            d.wait("score_${lv.goal}"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.enter("result_next"); d.wait("ready")
        }
    }

    @Test fun doingNothingStillEndsTheRoundWithOneStar() {
        launchGame().use {
            d.tap("menu_play"); d.enter("level_1"); d.play(6) { false }
            d.wait("score_0"); d.wait("result"); assertEquals(1, sp.getInt("stars_1", 0))
        }
    }

    @Test fun hedgehogsArePrickly() {
        sp.edit().putInt("stars_9", 3).commit()
        val lv = Levels.level(10)
        launchGame().use {
            d.tap("menu_play"); d.enter("level_10")
            d.play(lv.holes) { true }
            d.wait("result")
            val hedgehogs = lv.pops.count { it.kind == Kind.HEDGEHOG }; assertTrue(hedgehogs > 0)
            assertTrue(sp.getInt("stars_10", 0) in 1..3); assertTrue(!d.has("score_${lv.goal}"))
        }
    }

    @Test fun dailyRoundBackAndParentalGate() {
        launchGame().use {
            d.enter("menu_daily"); d.wait("ready")
            Espresso.pressBack(); d.release(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
