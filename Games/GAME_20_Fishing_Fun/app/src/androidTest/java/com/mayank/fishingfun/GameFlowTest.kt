package com.mayank.fishingfun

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

    @Test fun catchTheOrderForThreeStars() {
        val p = Pond(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("want_0_${p.left(0)}")
            d.catchAll(p)
            d.wait("caught_all"); d.wait("result"); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("want_0_${Pond(Levels.level(2)).left(0)}")
        }
    }

    @Test fun bootsAndWrongFishAreSplashes() {
        sp.edit().putInt("stars_8", 3).commit()
        val p = Pond(Levels.level(9))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_9"); d.wait("want_0_${p.left(0)}")
            val boot = p.fish.first { it.boot }
            assertEquals(Catch.BOOT, d.catch(p, boot)); d.gone("fish_${boot.id}")
            p.fish.firstOrNull { !it.boot && p.wantIndex(it) == null }?.let { assertEquals(Catch.NOT_NEEDED, d.catch(p, it)); d.wait("fish_${it.id}") }
            d.catchAll(p); d.wait("result"); assertTrue(sp.getInt("stars_9", 0) in 1..2)
        }
    }

    @Test fun patternLevelCountsDown() {
        sp.edit().putInt("stars_12", 3).commit()
        val p = Pond(Levels.level(13))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_13"); d.wait("want_0_${p.left(0)}")
            val f = p.fish.first { p.wantIndex(it) == 0 }; val before = p.left(0)
            d.catch(p, f); d.wait("want_0_${before - 1}"); d.gone("fish_${f.id}")
        }
    }

    @Test fun dailyCatchBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("want_0_${Pond(Levels.level(0, System.currentTimeMillis() / 86_400_000L)).left(0)}")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
