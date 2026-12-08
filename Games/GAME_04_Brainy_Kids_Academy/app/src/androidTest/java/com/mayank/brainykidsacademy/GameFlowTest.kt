package com.mayank.brainykidsacademy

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

/** Real-device checks: whole lessons, stars and unlocking, memory, pause, parental gate, exit dialog. */
@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val sp = InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("game", 0)

    @Before fun fresh() {
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putBoolean("sound", false).putInt("test_seed", SEED).commit()
    }

    @Test fun perfectLessonGivesThreeStarsAndUnlocksMedium() {
        launchGame().use {
            d.tap("menu_play"); d.tap("subject_COUNT")
            d.wait("lvl_MEDIUM"); d.tap("lvl_MEDIUM"); assertTrue("Medium is locked", d.has("lvl_MEDIUM"))  // still on the picker
            d.tap("lvl_EASY")
            Questions.lesson(Subject.COUNT, Level.EASY, SEED.toLong()).forEach { d.answer(it) }
            d.wait("win_next", 10_000)
        }
        assertEquals(3, sp.getInt(starKey(Subject.COUNT, Level.EASY), 0))
        launchGame().use {
            d.tap("menu_play"); d.tap("subject_COUNT"); d.tap("lvl_MEDIUM"); d.wait("opt_0")      // now open
        }
    }

    @Test fun wrongAnswersCostStarsButLessonGoesOn() {
        launchGame().use {
            d.tap("menu_play"); d.tap("subject_TIMES"); d.tap("lvl_EASY")
            Questions.lesson(Subject.TIMES, Level.EASY, SEED.toLong()).forEachIndexed { i, q -> d.answer(q, wrongFirst = i < 3) }
            d.wait("win_again", 10_000)
        }
        assertEquals(2, sp.getInt(starKey(Subject.TIMES, Level.EASY), 0))   // 3 mistakes in 10 = 2 stars
    }

    @Test fun memoryBoardCanBeFinished() {
        launchGame().use {
            d.tap("menu_play"); d.tap("subject_MEMORY"); d.tap("lvl_EASY")
            d.solveMemory(Questions.memory(Level.EASY, SEED.toLong()))
            d.wait("win_next", 10_000)
        }
        assertEquals(3, sp.getInt(starKey(Subject.MEMORY, Level.EASY), 0))
    }

    @Test fun backPausesAndLeaveReturnsToLessons() {
        launchGame().use {
            d.tap("menu_play"); d.tap("subject_PATTERN"); d.tap("lvl_EASY"); d.wait("opt_0")
            Espresso.pressBack(); d.tap("pause_resume"); d.wait("opt_0")
            Espresso.pressBack(); d.tap("pause_quit"); d.wait("subjects")
        }
    }

    @Test fun dailyQuizRuns() {
        launchGame().use {
            d.tap("menu_daily")
            Questions.daily(System.currentTimeMillis() / 86_400_000L).forEach { d.answer(it) }
            d.wait("win_again", 10_000)
        }
    }

    @Test fun parentalGateAndExitDialog() {
        launchGame().use {
            d.tap("menu_rate"); d.wait("gate_answer")
            d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
