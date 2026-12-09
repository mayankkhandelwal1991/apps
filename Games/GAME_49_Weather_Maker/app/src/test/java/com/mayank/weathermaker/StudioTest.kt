package com.mayank.weathermaker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioTest {
    @Test fun everyWeatherHasARecipe() { for (w in Weather.entries) assertEquals(w, Sky.weather(Studio.recipe(w))) }

    @Test fun everyWeatherCanBeReached() {
        val seen = mutableSetOf<Weather>()
        for (h in 0..4) for (c in 0..4) for (w in 0..4) seen += Sky.weather(Dials(h, c, w))
        assertEquals(Weather.entries.toSet(), seen)
    }

    @Test fun everyLevelPlaysPerfectly() {
        for (n in 0..Levels.COUNT) {
            val s = Studio(Levels.level(n, 6))
            while (!s.done) when (val t = s.task!!) {
                is Task.Make -> { assertNotEquals(t.target, Sky.weather(t.start)); val r = Studio.recipe(t.target); s.set(r.heat, r.clouds, r.wind); assertEquals(Check.RIGHT, s.check()) }
                is Task.Wear -> { assertEquals(1, t.options.count { it.goodFor == t.weather }); assertEquals(Check.RIGHT, s.wear(t.answer)) }
            }
            assertEquals(3, s.stars)
        }
    }

    @Test fun wrongWeatherAndWrongGear() {
        val s = Studio(Levels.level(8))
        val t = s.task as Task.Make
        assertEquals(Check.WRONG, s.check())
        val r = Studio.recipe(t.target); s.set(r.heat, r.clouds, r.wind); s.check()
        val w = s.task as Task.Wear
        assertEquals(Check.WRONG, s.wear(w.options.first { it != w.answer })); assertEquals(Check.RIGHT, s.wear(w.answer))
        assertEquals(2, s.mistakes); assertTrue(s.stars == 2)
        s.set(9, -3, 2); // ignored? no: now a Make task again, values are clamped
        assertEquals(Dials(4, 0, 2), s.dials)
    }
}
