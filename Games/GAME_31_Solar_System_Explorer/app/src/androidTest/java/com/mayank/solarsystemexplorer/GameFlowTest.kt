package com.mayank.solarsystemexplorer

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

    @Test fun placingThreePlanetsGivesThreeStars() {
        val m = Mission(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("instruct")
            d.placeAll(m)
            assertEquals(Phase.DONE, m.phase); d.wait("mission_done"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("phase_PLACE")
        }
    }

    @Test fun wrongPathShowsTheRightNumberThenQuiz() {
        sp.edit().putInt("stars_7", 3).commit()
        val m = Mission(Levels.level(8))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_8"); d.wait("phase_PLACE")
            val p = m.tray.first()
            d.place(m, p, (p.orbit + 3) % 8); assertTrue(d.has("tray_${p.name}")); assertTrue(d.has("phase_PLACE"))
            d.placeAll(m); assertEquals(Phase.QUIZ, m.phase)
            d.wait("question_0")
            val q = m.current!!; val wrong = q.choices.first { it != q.answer }
            d.tap("choice_${wrong.name}"); m.answer(wrong); d.wait("oops"); assertTrue(d.has("question_0"))
            d.answerAll(m)
            d.wait("result"); assertEquals(2, sp.getInt("stars_8", 0))
        }
    }

    @Test fun allEightPlanetsByDragging() {
        sp.edit().putInt("stars_24", 3).commit()
        val m = Mission(Levels.level(25))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_25"); d.wait("phase_PLACE")
            assertEquals(8, m.tray.size)
            repeat(2) { d.drag(m, m.tray.first()) }
            d.tap("say")
            d.placeAll(m); d.answerAll(m)
            d.wait("result"); assertEquals(3, sp.getInt("stars_25", 0))
        }
    }

    @Test fun dailyMissionBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("phase_PLACE")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
