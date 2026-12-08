package com.mayank.colorsortkids

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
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

/** Real-device checks: parental gate, exit dialog, pause on back, progress kept after a restart. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    private fun wait(tag: String) = rule.waitUntilAtLeastOneExists(hasTestTag(tag), 20_000)
    private fun tap(tag: String) { wait(tag); rule.onAllNodesWithTag(tag)[0].performClick(); rule.waitForIdle() }
    private fun gone(tag: String) = rule.waitUntil(10_000) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty() }

    @Before fun fresh() {
        Ads.enabled = false
        ctx.getSharedPreferences("game", 0).edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putBoolean("sound", false).commit()
    }

    @Test fun parentalGateBlocksWrongAnswer() {
        ActivityScenario.launch(MainActivity::class.java).use {
            tap("menu_rate"); wait("gate_answer")
            tap("gate_1"); tap("gate_✔")
            wait("gate_answer")                         // wrong answer: still asking
            Espresso.pressBack(); gone("gate_answer")   // cancel closes it, nothing opened
            tap("menu_share"); wait("gate_answer")
        }
    }

    @Test fun backOnMenuAsksBeforeLeaving() {
        ActivityScenario.launch(MainActivity::class.java).use {
            wait("menu_play"); Espresso.pressBack()
            tap("exit_stay"); wait("menu_play")
        }
    }

    @Test fun levelProgressSurvivesRestart() {
        ActivityScenario.launch(MainActivity::class.java).use {
            tap("menu_play"); tap("level_1"); wait("tube_0")
            Espresso.pressBack(); wait("pause_resume"); tap("pause_resume")       // back = pause
            val sol = Solver.solve(Levels.level(1).board)!!
            for (m in sol) { tap("tube_${m.first}"); tap("tube_${m.second}"); Thread.sleep(450) }
            wait("win_levels")
        }
        assertEquals(3, ctx.getSharedPreferences("game", 0).getInt("stars_1", 0))
        ActivityScenario.launch(MainActivity::class.java).use {
            tap("menu_play"); tap("level_2"); wait("tube_0")                       // level 2 is open after a restart
            assertTrue(rule.onAllNodesWithTag("tube_0").fetchSemanticsNodes().isNotEmpty())
        }
    }
}
