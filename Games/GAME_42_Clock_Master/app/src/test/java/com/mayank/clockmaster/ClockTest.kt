package com.mayank.clockmaster

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockTest {
    @Test fun wordsAndDigital() {
        assertEquals("3 o'clock", Time(3, 0).words()); assertEquals("half past 3", Time(3, 30).words())
        assertEquals("quarter to 1", Time(12, 45).words()); assertEquals("10 minutes past 7", Time(7, 10).words())
        assertEquals("5 minutes to 9", Time(8, 55).words()); assertEquals("8:05", Time(8, 5).digital())
        assertEquals(Time(12, 0), Time.of(0)); assertEquals(Time(11, 55), Time.of(-5))
    }

    @Test fun minuteHandCarriesTheHour() {
        val c = Clock(Time(3, 50))
        c.minuteTo(10f); assertEquals(Time(4, 0), c.time)        // 55 -> 0 goes forward to 4
        c.minuteTo(330f); assertEquals(Time(3, 55), c.time)       // back past 12
        c.minuteTo(180f); assertEquals(Time(3, 30), c.time)
        c.hourTo(275f); assertEquals(Time(9, 30), c.time)
        assertEquals(180f, c.minuteAngle); assertEquals(285f, c.hourAngle)
    }

    @Test fun everyLevelHasFiveSolvableTasksInDayOrder() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 2)
            assertEquals(Levels.ROUNDS, lv.tasks.size)
            assertEquals(lv.tasks.map { it.activity }.sortedBy { it.ordinal }, lv.tasks.map { it.activity })
            val d = Day(lv)
            while (!d.done) when (val t = d.task!!) {
                is Task.Set -> { d.clock.step(t.time.total - d.clock.total); assertEquals(true, d.check()) }
                is Task.Read -> { assertEquals(3, t.choices.toSet().size); assertTrue(t.time in t.choices); d.showTask(); assertEquals(t.time, d.clock.time); assertEquals(true, d.pick(t.time)) }
            }
            assertEquals(3, d.stars)
            if (n in 1..6) assertTrue(lv.tasks.all { it.time.m == 0 })
        }
    }

    @Test fun wrongAnswersAreMistakes() {
        val d = Day(Levels.level(5))
        val t = d.task as Task.Set
        d.clock.step(t.time.total - d.clock.total + 60); assertEquals(false, d.check()); assertEquals(0, d.round)
        d.clock.step(-60); assertEquals(true, d.check())
        val r = d.task as Task.Read
        assertEquals(false, d.pick(r.choices.first { it != r.time })); assertEquals(2, d.mistakes); assertEquals(2, d.stars)
    }
}
