package com.mayank.timemachine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineTest {
    @Test fun momentsAreInOrder() {
        Moment.entries.zipWithNext().forEach { (a, b) -> assertTrue("$a before $b", a.ago > b.ago) }
    }

    @Test fun everyLevelCanBeSortedPerfectly() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 5)
            assertEquals(lv.moments.size, lv.moments.toSet().size)
            val t = Timeline(lv)
            while (!t.done) t.place(t.rightGap())
            assertEquals(t.placed.sortedBy { -it.ago }, t.placed); assertEquals(3, t.stars)
        }
    }

    @Test fun wrongGapsSayEarlyOrLate() {
        val t = Timeline(Levels.level(1))
        val m = t.current!!; val gap = t.rightGap()
        val wrong = if (gap == 0) 1 else 0
        val f = t.place(wrong)
        assertEquals(if (wrong < gap) Fit.TOO_EARLY else Fit.TOO_LATE, f); assertEquals(1, t.mistakes)
        assertEquals(m, t.current)
        assertEquals(Fit.IGNORED, t.place(99))
        while (!t.done) t.place(t.rightGap())
        assertEquals(2, t.stars)
        assertTrue(Levels.level(1).years); assertTrue(!Levels.level(25).years); assertEquals(7, Levels.level(25).moments.size)
    }
}
