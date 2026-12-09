package com.mayank.wordbuilder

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

    @Test fun spellingFourWordsGivesThreeStars() {
        val s = Spell(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1")
            repeat(Levels.ROUNDS) { d.spellWord(s) }
            assertTrue(s.done); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("round_0"); d.wait("filled_0")
        }
    }

    @Test fun wrongLetterShakesAndHintShowsTheNextOne() {
        val s = Spell(Levels.level(13))
        launchGame().use {
            sp.edit().putInt("stars_12", 3).commit(); d.tap("menu_play"); d.tap("level_13"); d.wait("spelling")
            val wrong = s.tiles.indices.first { s.tiles[it] != s.word.text[0] }
            d.tap("tile_$wrong"); s.tap(wrong); assertTrue(d.has("filled_0"))
            d.tap("hint"); val i = s.next(); d.tap("tile_$i"); s.tap(i); d.wait("filled_1")
            d.tap("tile_$i"); assertTrue(d.has("filled_1"))       // a used tile does nothing
            d.tap("say")
            while (!s.done) d.spellWord(s)
            d.wait("result"); assertEquals(2, sp.getInt("stars_13", 0))
        }
    }

    @Test fun fourLetterWordsWithDecoys() {
        sp.edit().putInt("stars_26", 3).commit()
        val s = Spell(Levels.level(27))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_27"); d.wait("spelling")
            assertEquals(6, s.tiles.size); for (i in 0 until 6) d.wait("tile_$i")
            for (j in 0 until 4) d.wait("slot_$j")
            repeat(Levels.ROUNDS) { d.spellWord(s) }
            d.wait("result"); assertEquals(3, sp.getInt("stars_27", 0))
        }
    }

    @Test fun dailyWordsBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("spelling")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
