package com.mayank.animaldoctor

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

    @Test fun scrubbingTheMudAwayGivesThreeStars() {
        val v = Visit(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("need_MUD")
            d.treat(v)
            d.wait("cured_MUD"); d.wait("all_better"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("need_BITE")
        }
    }

    @Test fun wrongToolAndWrongSpotAndNoTool() {
        val v = Visit(Levels.level(4)) // fever: thermometer, medicine, ice
        launchGame().use {
            sp.edit().putInt("stars_3", 3).commit(); d.tap("menu_play"); d.tap("level_4"); d.wait("need_FEVER")
            d.tap("spot_MOUTH"); assertTrue(d.has("step_0"))              // no tool yet
            d.tap("tool_ICE"); v.pick(Tool.ICE); assertFalse(d.has("held_ICE")) // wrong tool, not held
            d.tap("tool_THERMOMETER"); d.wait("held_THERMOMETER")
            d.tap("spot_PAW"); assertTrue(d.has("step_0")); v.pick(Tool.THERMOMETER)
            d.tap("spot_MOUTH"); v.use(Spot.MOUTH); d.wait("step_1")
            d.treat(v)
            d.wait("result"); assertEquals(2, sp.getInt("stars_4", 0))
        }
    }

    @Test fun threeProblemPatientWithHint() {
        sp.edit().putInt("stars_24", 3).commit()
        val v = Visit(Levels.level(25)); assertEquals(3, v.level.problems.size)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_25")
            for (p in v.level.problems) d.wait("need_${p.name}")
            d.tap("hint")
            d.treat(v, v.level.problems[0].steps.size); d.wait("cured_${v.level.problems[0].name}")
            d.treat(v)
            for (p in v.level.problems) d.wait("cured_${p.name}")
            d.wait("result"); assertEquals(3, sp.getInt("stars_25", 0))
        }
    }

    @Test fun dailyPatientBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("patient")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
