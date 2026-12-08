package com.mayank.magicdrawingkids

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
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
    private fun fills(page: Int) = Fills.decode(sp.getString("page_$page", "")!!, Pages.all[page].parts.size)

    @Before fun fresh() {
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putBoolean("sound", false).commit()
    }

    @Test fun tapFillsTheRightPartAndIsSaved() {
        val pg = Pages.all[0]
        val sun = pg.parts.indexOfFirst { (it.shape as? Shape.Ellipse)?.rx == 24f }
        launchGame().use {
            d.tap("menu_play"); d.tap("studio_book"); d.tap("page_0"); d.wait("canvas")
            d.colour(0, 0, 7)                 // sky: light blue
            d.colour(0, sun, 2)               // sun: yellow
            d.colour(0, 1, Fills.RAINBOW)     // ground: magic rainbow
        }
        val f = fills(0)
        assertEquals(7, f[0]); assertEquals(2, f[sun]); assertEquals(Fills.RAINBOW, f[1])
        assertEquals("nothing else coloured", 3, f.count { it != Fills.NONE })
    }

    @Test fun undoPutsTheOldColourBack() {
        launchGame().use {
            d.tap("menu_play"); d.tap("studio_book"); d.tap("page_2"); d.wait("canvas")
            rule.onAllNodesWithTag("btn_undo")[0].assertIsNotEnabled()
            d.colour(2, 0, 5); d.colour(2, 0, 0)
            d.tap("btn_undo"); d.pass(300)
            assertEquals(5, fills(2)[0])
            d.tap("btn_undo"); d.pass(300)
            assertEquals(Fills.NONE, fills(2)[0])
        }
    }

    @Test fun finishedPictureShowsInTheBookAfterRestart() {
        launchGame().use {
            d.tap("menu_play"); d.tap("studio_book"); d.tap("page_4"); d.wait("canvas")
            for (part in Pages.all[4].fillable.take(4)) d.colour(4, part, part % 18)
            d.tap("btn_done"); d.wait("done_book"); d.tap("done_book"); d.wait("book")
        }
        assertEquals(4, fills(4).count { it != Fills.NONE })
        launchGame().use { d.tap("menu_play"); d.tap("studio_book"); d.tap("page_4"); d.wait("canvas") }
        assertEquals(4, fills(4).count { it != Fills.NONE })
    }

    @Test fun doodleDrawUndoClearDone() {
        launchGame().use {
            d.tap("menu_play"); d.tap("studio_doodle"); d.wait("pad")
            rule.onAllNodesWithTag("btn_done")[0].assertIsNotEnabled()
            for ((k, b) in Brush2.entries.withIndex()) { d.tap("brush_${b.name}"); d.tap("color_${k * 3}", scroll = "colors"); d.scribble(k * .05f) }
            d.tap("btn_undo"); rule.onAllNodesWithTag("btn_done")[0].assertIsEnabled()
            d.tap("btn_clear"); rule.onAllNodesWithTag("btn_done")[0].assertIsNotEnabled()
            d.scribble(); d.tap("btn_done"); d.wait("done_new"); d.tap("done_new")
            rule.onAllNodesWithTag("btn_done")[0].assertIsNotEnabled()
        }
    }

    @Test fun pictureOfTheDayBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("canvas")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
