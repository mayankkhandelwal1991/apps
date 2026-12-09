package com.mayank.colorecho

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

    @Test fun echoingTheWholeSongGivesThreeStars() {
        val e = Echo(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1")
            d.echoRounds(e, e.level.target)
            assertTrue(e.done); d.wait("done"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("round_1")
        }
    }

    @Test fun tapsWhileListeningAreIgnoredAndAWrongBirdReplays() {
        val e = Echo(Levels.level(4))
        launchGame().use {
            sp.edit().putInt("stars_3", 3).commit(); d.tap("menu_play"); d.tap("level_4")
            d.wait("listen"); d.tap("bird_${e.tune[0]}"); assertTrue(d.has("round_1"))   // ignored: the birds are still singing
            d.echoRounds(e, 1); d.wait("round_2"); d.wait("your_turn")
            val wrong = (0 until e.level.birds).first { it != e.tune[0] }
            d.tap("bird_$wrong"); e.press(wrong); d.wait("listen")
            d.wait("your_turn"); assertTrue(d.has("round_2"))
            d.echoRounds(e, e.level.target)
            d.wait("result"); assertEquals(2, sp.getInt("stars_4", 0))
        }
    }

    @Test fun sixBirdsLateLevelAndReplayButton() {
        sp.edit().putInt("stars_29", 3).commit()
        val e = Echo(Levels.level(30)); assertEquals(6, e.level.birds)
        launchGame().use {
            d.tap("menu_play"); d.tap("level_30")
            for (b in 0 until 6) d.wait("bird_$b")
            d.echoRounds(e, 2); d.wait("round_3"); d.wait("your_turn")
            d.tap("replay"); d.wait("listen"); d.wait("your_turn")
            d.echoRounds(e, 1); d.wait("round_4")
        }
    }

    @Test fun dailySongBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("round_1")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
