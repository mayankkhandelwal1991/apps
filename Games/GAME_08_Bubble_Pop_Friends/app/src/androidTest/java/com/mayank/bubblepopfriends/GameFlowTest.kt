package com.mayank.bubblepopfriends

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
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
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("music", false).putBoolean("sound", false).commit()
    }

    @Test fun freeAllFriendsOnLevelOne() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("board")
            val m = Mirror(Levels.level(1))
            while (!m.game.won) {
                assertTrue("out of shots", m.game.shotsLeft > 0)
                val a = m.best(); m.game.shoot(a); d.shootAt(a)
                rule.onAllNodesWithTag("shots")[0].assertTextEquals("${m.game.shotsLeft}")      // screen agrees with the mirror
            }
            d.wait("win_next", 10_000)
        }
        assertTrue(sp.getInt("stars_1", 0) >= 1)
    }

    @Test fun swapButtonExchangesBubbles() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.tap("btn_swap"); d.wait("board")
            val m = Mirror(Levels.level(1)); m.game.swap()
            val a = m.best(); m.game.shoot(a); d.shootAt(a)
            rule.onAllNodesWithTag("friends")[0].assertTextEquals(" ${m.game.grid.friends} to free")   // same result as the mirror after a swap
        }
    }

    @Test fun runningOutOfShotsOffersTryAgain() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("board")
            val m = Mirror(Levels.level(1))
            while (m.game.shotsLeft > 0 && !m.game.won) { val a = m.worst(); m.game.shoot(a); d.shootAt(a) }
            if (m.game.won) return@use
            d.wait("lose_retry", 10_000); d.tap("lose_retry")
            rule.onAllNodesWithTag("shots")[0].assertTextEquals("${Levels.level(1).shots}")
        }
    }

    @Test fun backPausesAndDailyStarts() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("board")
            Espresso.pressBack(); d.tap("pause_resume"); d.wait("board")
            Espresso.pressBack(); d.tap("pause_levels"); d.wait("menu_play")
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

    /** Families policy: links to our other games are marked as adverts and sit behind the parental gate. */
    @Test fun moreGamesIsLabelledAndGated() {
        launchGame().use {
            d.tap("menu_more")
            rule.onNodeWithText("ADVERT").assertExists()
            assertTrue(rule.onAllNodesWithText("AD").fetchSemanticsNodes().isNotEmpty())
            rule.onNodeWithText("Color Sort Kids").performClick()
            d.wait("gate_answer")
        }
    }
}
