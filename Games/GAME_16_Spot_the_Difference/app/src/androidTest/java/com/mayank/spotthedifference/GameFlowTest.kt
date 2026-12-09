package com.mayank.spotthedifference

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

    @Test fun findEveryDifferenceOnEitherPictureForThreeStars() {
        val diffs = Levels.make(1).diffs
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("found_0")
            for ((i, df) in diffs.withIndex()) { d.tapPic(i % 2, df.x, df.y); d.wait("found_${i + 1}") }
            d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("found_0")
        }
    }

    @Test fun tappingTheSameDifferenceTwiceOrNothingCountsOnce() {
        val diffs = Levels.make(1).diffs
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("found_0")
            d.tapPic(0, diffs[0].x, diffs[0].y); d.wait("found_1")
            d.tapPic(1, diffs[0].x, diffs[0].y); d.tapPic(0, .02f, .02f); d.wait("found_1")
        }
    }

    @Test fun hintsCostStars() {
        sp.edit().putInt("stars_1", 1).commit()
        val diffs = Levels.make(2).diffs
        launchGame().use {
            d.tap("menu_play"); d.tap("level_2"); d.wait("hints_3"); d.tap("hint"); d.wait("hints_2")
            for (df in diffs) d.tapPic(1, df.x, df.y)
            d.wait("result"); assertEquals(2, sp.getInt("stars_2", 0))
        }
    }

    @Test fun dailyPuzzleAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("pic_1"); d.wait("found_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
