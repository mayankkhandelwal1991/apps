package com.mayank.humanbodylab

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

    @Test fun findingFourPartsGivesThreeStars() {
        val s = Scan(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1")
            repeat(Levels.ROUNDS) { d.find(s) }
            d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("round_0")
        }
    }

    @Test fun lensNamesOtherPartsAndHintCostsAStar() {
        val s = Scan(Levels.level(9))
        launchGame().use {
            sp.edit().putInt("stars_8", 3).commit()
            d.tap("menu_play"); d.tap("level_9"); d.wait("clue_${s.target.name}")
            val other = Part.entries.first { it.view == s.view && it != s.target }
            d.look(s, other); d.wait("under_${other.name}"); assertTrue(d.has("round_0"))
            d.tap("hint"); s.hint()
            repeat(Levels.ROUNDS) { d.find(s) }
            d.wait("result"); assertEquals(2, sp.getInt("stars_9", 0))
        }
    }

    @Test fun clueByUseOnLaterLevelsAndBothViews() {
        sp.edit().putInt("stars_23", 3).commit()
        val s = Scan(Levels.level(24))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_24"); d.wait("clue_${s.target.name}")
            val views = mutableSetOf<View>()
            repeat(Levels.ROUNDS) { views += s.view; d.wait("view_${s.view}"); d.find(s) }
            d.wait("result"); assertEquals(3, sp.getInt("stars_24", 0))
            assertTrue(s.level.clueByUse)
        }
    }

    @Test fun dailyCheckUpBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("round_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
