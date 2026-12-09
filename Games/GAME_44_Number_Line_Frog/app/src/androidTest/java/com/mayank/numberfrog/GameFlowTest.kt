package com.mayank.numberfrog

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

    @Test fun catchFiveBugsWithFewestHops() {
        val p = Pond(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("hop_0")
            while (!p.done) d.play(p)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("hop_0")
        }
    }

    @Test fun wrongGuessThenRight() {
        sp.edit().putInt("stars_7", 3).commit()
        val p = Pond(Levels.level(8))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_8"); d.wait("hop_0")
            d.play(p)
            val g = p.current!!; d.wait("guess_1"); d.wait("ready")
            val wrong = if (g.target == 0) 1 else g.target - 1
            d.tap("pad_$wrong"); p.guess(wrong); d.wait("wrong")
            while (!p.done) d.play(p)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_8", 0))
        }
    }

    @Test fun backwardJumpsOnALongLine() {
        sp.edit().putInt("stars_25", 3).commit()
        val p = Pond(Levels.level(26))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_26"); d.wait("hop_0"); d.tap("say")
            while (!p.done) d.play(p)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_26", 0))
        }
    }

    @Test fun dailyPondBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("hop_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
