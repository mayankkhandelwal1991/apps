package com.mayank.clockmaster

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

    @Test fun oClockDayWithButtons() {
        val day = Day(Levels.level(1))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_1"); d.wait("round_0")
            while (!day.done) d.answer(day)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_1", 0))
            d.tap("result_next"); d.wait("round_0")
        }
    }

    @Test fun dragTheLongHandToHalfPast() {
        sp.edit().putInt("stars_8", 3).commit()
        val day = Day(Levels.level(9))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_9"); d.wait("round_0")
            val t = (day.task as Task.Set).time
            d.wait("set_${t.h}_${t.m}")
            d.dragMinuteTo(day, if (t.m == 0) 30 else 0)
            d.tap("check"); day.check(); d.wait("wrong")
            d.setWithButtons(day, t)
            while (!day.done) { d.wait("round_${day.round}", 15_000); day.showTask(); d.answer(day) }
            d.wait("result", 30_000); assertEquals(2, sp.getInt("stars_9", 0))
        }
    }

    @Test fun fiveMinuteTimesReadAndSet() {
        sp.edit().putInt("stars_24", 3).commit()
        val day = Day(Levels.level(25))
        launchGame().use {
            d.tap("menu_play"); d.tap("level_25"); d.wait("round_0"); d.tap("say")
            while (!day.done) d.answer(day)
            d.wait("result", 30_000); assertEquals(3, sp.getInt("stars_25", 0))
        }
    }

    @Test fun dailyClockBackAndParentalGate() {
        launchGame().use {
            d.tap("menu_daily"); d.wait("round_0")
            Espresso.pressBack(); d.wait("menu_play")
            d.tap("menu_share"); d.wait("gate_answer"); d.tap("gate_1"); d.tap("gate_✔"); d.wait("gate_answer")
            Espresso.pressBack(); d.gone("gate_answer")
            Espresso.pressBack(); d.tap("exit_stay"); d.wait("menu_play")
        }
    }
}
