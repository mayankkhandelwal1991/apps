package com.mayank.monumentbuilder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildTest {
    @Test fun everyMonumentIsBuildableAndInsideItsBox() {
        for (m in Monument.entries) {
            for (p in m.parts) { assertTrue("${m.title} ${p.title}", p.poly.size >= 3); for (q in p.poly) assertTrue("${m.title} ${p.title} $q", q.x in -.01f..1.01f && q.y in 0f..1.01f) }
            for ((i, p) in m.parts.withIndex()) for (nd in p.needs) assertTrue(nd < i)
        }
    }

    @Test fun everyLevelBuildsPerfectly() {
        for (n in 0..Levels.COUNT) {
            val b = Build(Levels.level(n, 1))
            while (!b.built) { val i = b.nextBuildable()!!; assertEquals(if (b.placed.size == b.m.parts.size - 1) Put.DONE else Put.RIGHT, b.put(i, i)) }
            if (b.level.quiz) assertTrue(b.answer(b.m.country))
            assertTrue(b.done); assertEquals(3, b.stars)
            assertEquals(b.choices(3).toSet().size, 3); assertTrue(b.m.country in b.choices(3))
        }
    }

    @Test fun supportsWrongSpotsAndDecoysAreMistakes() {
        val b = Build(Levels.level(1))      // pyramid
        assertEquals(Put.NEEDS_SUPPORT, b.put(3, 3))
        assertEquals(Put.WRONG_SPOT, b.put(0, 1))
        assertEquals(Put.RIGHT, b.put(0, 0)); assertEquals(Put.IGNORED, b.put(0, 0))
        assertEquals(2, b.mistakes); assertFalse(b.built)
        val late = Build(Levels.level(23))
        assertTrue(Levels.DECOY in late.tray)
        assertEquals(Put.DECOY, late.put(Levels.DECOY, 0)); assertFalse(Levels.DECOY in late.tray)
        assertFalse(late.answer("Nowhere")); assertEquals(2, late.mistakes)
    }
}
