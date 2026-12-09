package com.mayank.weathermaker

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

    @Test fun makeFiveKindsOfWeather() {
        val s = Studio(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("task_0")
            while (!s.done) d.job(s)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("task_0")
        }
    }

    @Test fun wrongWeatherAndWrongGearExplain() {
        sp.edit().putInt("stars_7", 3).commit()
        val s = Studio(Levels.level(8))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_8"); d.wait("task_0")
            d.wait("ready"); d.tap("check"); s.check(); d.wait("wrong")
            d.job(s)
            val w = s.task as Task.Wear
            val bad = w.options.first { it != w.answer }
            d.wait("ready"); d.tap("gear_${bad.name}"); s.wear(bad); d.wait("wrong")
            while (!s.done) d.job(s)
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_8", 0))
        }
    }

    @Test fun stormsFogAndRainbows() {
        sp.edit().putInt("stars_23", 3).commit()
        val s = Studio(Levels.level(24))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_24"); d.wait("task_0"); d.tap("say")
            for (w in listOf(Weather.STORM, Weather.FOG, Weather.SNOW)) d.dials(s, Studio.recipe(w))
            while (!s.done) d.job(s)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_24", 0))
        }
    }

    @Test fun dailyWeatherBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("task_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
