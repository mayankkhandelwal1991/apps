package com.mayank.mazeexplorer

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

    @Test fun collectAllStarsWithTheArrowsThenGoHome() {
        val e = Levels.make(1)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("at_0_0")
            var at = e.start
            for (target in e.stars + e.goal) { val route = e.maze.path(at, target).drop(1); d.walk(at, route); at = target }
            d.wait("home"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("at_0_0")
        }
    }

    @Test fun walkingIntoAWallDoesNothing() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("at_0_0")
            d.tap("go_0"); d.tap("go_3"); d.wait("at_0_0")
        }
    }

    @Test fun draggingAFingerAlongThePathGetsHome() {
        sp.edit().putInt("stars_4", 1).commit()
        val e = Levels.make(5)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_5"); d.wait("at_0_0")
            d.drag(e.maze.cols, e.maze.rows, e.maze.path(e.start, e.goal))
            d.wait("home"); d.wait("result"); assertEquals(true, sp.getInt("stars_5", 0) in 1..3)
        }
    }

    @Test fun hintDailyMazeAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("maze"); d.tap("hint")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
