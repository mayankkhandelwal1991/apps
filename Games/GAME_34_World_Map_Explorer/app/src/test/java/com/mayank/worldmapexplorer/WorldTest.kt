package com.mayank.worldmapexplorer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldTest {
    @Test fun everyPinIsInItsOwnPlace() {
        for (p in Place.entries) assertEquals(p.name, p, World.at(p.pin.first, p.pin.second))
        for (l in Landmark.entries) assertTrue(l.name, !l.place.ocean)
    }

    @Test fun knownSpotsAreRight() {
        assertEquals(Place.AFRICA, World.at(25f, -10f)); assertEquals(Place.EUROPE, World.at(10f, 48f)); assertEquals(Place.ASIA, World.at(80f, 25f))
        assertEquals(Place.NORTH_AMERICA, World.at(-40f, 75f))        // Greenland
        assertEquals(Place.ATLANTIC, World.at(-40f, 30f)); assertEquals(Place.PACIFIC, World.at(-150f, 20f)); assertEquals(Place.PACIFIC, World.at(170f, 0f))
        assertEquals(Place.INDIAN, World.at(80f, -10f)); assertEquals(Place.ARCTIC, World.at(0f, 80f)); assertEquals(Place.SOUTHERN, World.at(0f, -62f))
    }

    @Test fun everyLevelHasFiveDistinctQuestionsAndCanBeFinished() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 8)
            assertEquals(Levels.ROUNDS, lv.questions.size); assertEquals(Levels.ROUNDS, lv.questions.map { it.text }.toSet().size)
            val t = Trip(lv)
            while (!t.done) { val (lon, lat) = t.question!!.answer.pin; t.tap(lon, lat) }
            assertEquals(3, t.stars)
        }
        assertTrue(Levels.level(2).questions.all { it.kind == Kind.NAME && !it.answer.ocean })
    }

    @Test fun wrongTapTellsWhereYouAre() {
        val t = Trip(Levels.level(4))
        val q = t.question!!; val other = Place.entries.first { !it.ocean && it != q.answer }
        val (r, at) = t.tap(other.pin.first, other.pin.second)
        assertEquals(Tap.WRONG, r); assertEquals(other, at); assertEquals(0, t.round); assertEquals(1, t.mistakes)
    }
}
