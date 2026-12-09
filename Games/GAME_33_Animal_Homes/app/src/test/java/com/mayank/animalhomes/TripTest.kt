package com.mayank.animalhomes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TripTest {
    @Test fun everyLevelIsFairAndFinishable() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 5)
            assertEquals(lv.animals.size, lv.animals.toSet().size)
            assertTrue("level $n", lv.animals.all { it.home in lv.homes })
            assertTrue("level $n each home used", lv.homes.all { h -> lv.animals.any { it.home == h } } || lv.animals.size < lv.homes.size)
            val t = Trip(lv)
            while (!t.done) t.drop(t.animal!!.home)
            assertEquals(3, t.stars); assertEquals(lv.animals, t.delivered)
        }
    }

    @Test fun wrongHomeKeepsTheAnimalAndCounts() {
        val t = Trip(Levels.level(7))
        val a = t.animal!!; val wrong = t.level.homes.first { it != a.home }
        assertEquals(Drop.WRONG, t.drop(wrong)); assertEquals(a, t.animal); assertEquals(1, t.mistakes)
        assertEquals(Drop.IGNORED, t.drop(Home.entries.first { it !in t.level.homes }))     // level 7 shows 4 of the 6 homes
        while (!t.done) t.drop(t.animal!!.home)
        assertEquals(2, t.stars)
    }

    @Test fun firstLevelsAreEasyAndLaterUseAllHomes() {
        assertEquals(listOf(Home.OCEAN, Home.DESERT, Home.ICE), Levels.level(1).homes)
        assertEquals(4, Levels.level(3).animals.size)
        assertEquals(6, Levels.level(22).homes.size); assertEquals(6, Levels.level(22).animals.size)
        val last = Trip(Levels.level(1)); var r = Drop.IGNORED
        while (!last.done) r = last.drop(last.animal!!.home)
        assertEquals(Drop.ALL_DONE, r)
        assertTrue(Animal.entries.all { it.emoji.isNotEmpty() || it == Animal.POLAR_BEAR })
    }
}
