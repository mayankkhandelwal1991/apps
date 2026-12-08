package com.mayank.abctracing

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

    @Test fun traceAPerfectlyThenNextIsB() {
        launchGame().use {
            d.tap("menu_play"); d.tap("glyph_1", scroll = "grid"); d.wait("board")
            d.traceAll(Alphabet.glyph(1))
            d.wait("finished"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("board"); d.wait("status_0")
        }
    }

    @Test fun strokesStayInOrderAndPartialTracingResumes() {
        val g = Alphabet.glyph(5)                              // E: 4 strokes
        launchGame().use {
            d.tap("menu_play"); d.tap("glyph_5", scroll = "grid"); d.wait("board")
            d.trace(g, 2); d.wait("status_0")                   // third stroke first: nothing happens
            d.trace(g, 0, part = .5f); d.wait("status_0")       // lift halfway
            d.trace(g, 0); d.wait("status_1")                   // starts again from the start dot and finishes
            for (s in 1 until g.strokes.size) d.trace(g, s)
            d.wait("result"); assertEquals(3, sp.getInt("stars_5", 0))
        }
    }

    @Test fun wanderingOffThePathCostsAStarLowercaseAndNumbers() {
        launchGame().use {
            d.tap("menu_play"); d.tap("tab_1"); d.tap("glyph_27", scroll = "grid"); d.wait("board")
            val a = Alphabet.glyph(27)
            d.scribble(Tracer(a).checkpoints[0][0], P(.05f, .05f))   // start right, then shoot off the path
            d.traceAll(a); d.wait("result"); assertTrue(sp.getInt("stars_27", 0) in 1..2)
            d.tap("result_levels"); d.tap("tab_2"); d.tap("glyph_61", scroll = "grid"); d.wait("board")
            d.traceAll(Alphabet.glyph(61)); d.wait("result"); assertEquals(3, sp.getInt("stars_61", 0))
        }
    }

    @Test fun letterOfTheDayCrayonsAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("board"); d.tap("crayon_2"); assertEquals(2, sp.getInt("crayon", 5)); d.tap("speak")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
