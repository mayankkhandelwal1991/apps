package com.mayank.dottodotpictures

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

    @Test fun tapEveryDotInOrderForThreeStars() {
        val p = Pictures.all[1]
        sp.edit().putInt("stars_1", 1).commit()
        launchGame().use {
            d.tap("menu_play"); d.tap("level_2"); d.wait("next_1")
            for (i in 1 until p.dots.size) { d.tapDot(p, i); if (i < p.dots.size - 1) d.wait("next_${i + 1}") }
            d.wait("finished"); d.wait("result"); assertEquals(3, sp.getInt("stars_2", 0))
            d.tap("result_next"); d.wait("next_1")
        }
    }

    @Test fun slidingAFingerThroughTheDotsWorksToo() {
        val p = Pictures.all[4]
        sp.edit().putInt("stars_4", 1).commit()
        launchGame().use {
            d.tap("menu_play"); d.tap("level_5"); d.wait("next_1")
            d.slide(p, 0, 4); d.wait("next_5")
            d.slide(p, 4, p.dots.size - 1)
            d.wait("result"); assertEquals(3, sp.getInt("stars_5", 0))
        }
    }

    @Test fun wrongDotCostsAStarButNothingBreaks() {
        val p = Pictures.all[0]
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("next_1")
            d.tapDot(p, 3); d.wait("next_1")           // dot 4 before dot 2
            d.tapDot(p, 0); d.wait("next_1")           // the first dot again: nothing happens
            for (i in 1 until p.dots.size) d.tapDot(p, i)
            d.wait("result"); assertEquals(2, sp.getInt("stars_1", 0))
            d.tap("result_levels"); d.wait("level_1")
        }
    }

    @Test fun pictureOfTheDayAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("board"); d.wait("next_1")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
