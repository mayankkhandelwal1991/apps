package com.mayank.macaronstacks

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mayank.gamekit.Ads
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameFlowTest {
    @get:Rule val rule = createEmptyComposeRule()
    private val d = Driver(rule)
    private val sp = InstrumentationRegistry.getInstrumentation().targetContext.getSharedPreferences("game", 0)
    @Before fun clean() {
        Ads.enabled = false
        sp.edit().clear().putBoolean("help_seen", true).putBoolean("sound", false).putBoolean("music", false).commit()
        for (n in 1..19) sp.edit().putInt("stars_$n", 2).commit()
    }

    @Test fun winningSavesStarsAndCoinsAndOpensTheNext() {
        launchGame().use {
            d.tap("menu_play"); d.tap("level_20"); d.solve(20); d.wait("result")
            check(sp.getInt("stars_20", 0) > 0); check(sp.getInt("coins", 0) > 60)
            d.tap("result_next"); d.wait("table"); d.solve(21); d.wait("result"); check(sp.getInt("stars_21", 0) > 0)
            d.tap("result_map"); d.wait("levels")
        }
    }

    @Test fun losingLetsYouTryAgain() {
        for (n in 20..199) sp.edit().putInt("stars_$n", 1).commit()
        launchGame().use { d.tap("menu_play"); d.tap("level_200"); d.wrong(200); d.wait("result_fail"); d.tap("result_again"); d.wait("table"); check(sp.getInt("stars_200", 0) == 0) }
    }

    @Test fun mapTrophiesDailyAndBack() {
        launchGame().use {
            d.tap("menu_play"); d.tap("trophies"); d.tap("trophies_ok"); d.tap("level_1"); d.wait("table"); d.tap("level_back"); d.tap("levels_back")
            d.tap("menu_daily"); d.wait("table"); d.tap("level_back"); d.wait("menu_play")
        }
    }
}
