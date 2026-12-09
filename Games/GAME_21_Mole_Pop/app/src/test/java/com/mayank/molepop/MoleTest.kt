package com.mayank.molepop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoleTest {
    @Test fun neverTwoThingsInOneHoleAtOnce() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 3)
            for (a in lv.pops) for (b in lv.pops) if (a.id < b.id && a.hole == b.hole)
                assertTrue("level $n pops ${a.id}/${b.id}", a.at + a.stay <= b.at || b.at + b.stay <= a.at)
            assertTrue(lv.pops.all { it.hole in 0 until lv.holes })
            assertTrue("level $n has moles", lv.goal > 0)
        }
    }

    @Test fun tappingEverythingRightGivesThreeStars() {
        for (n in listOf(1, 7, 15, 30, 0)) {
            val r = Round(Levels.level(n, 8))
            for (p in r.level.pops) if (p.kind != Kind.HEDGEHOG) assertTrue(r.tap(p.hole, p.at + 200) != Hit.MISS)
            assertEquals(r.level.goal, r.score); assertEquals(3, r.stars)
        }
    }

    @Test fun tappingTwiceEmptyOrHedgehog() {
        val r = Round(Levels.level(12))
        val m = r.level.pops.first { it.kind == Kind.MOLE }
        assertEquals(Hit.MOLE, r.tap(m.hole, m.at + 100)); assertEquals(Hit.MISS, r.tap(m.hole, m.at + 150))
        assertEquals(Hit.MISS, r.tap(m.hole, m.at + m.stay + 10))
        val h = r.level.pops.first { it.kind == Kind.HEDGEHOG }
        assertEquals(Hit.PRICKLY, r.tap(h.hole, h.at + 100)); assertEquals(1, r.prickles); assertEquals(0, r.score)
    }

    @Test fun harderLater() {
        val a = Levels.level(1); val b = Levels.level(Levels.COUNT)
        assertTrue(a.holes < b.holes); assertTrue(a.pops.size < b.pops.size); assertTrue(a.pops[0].stay > b.pops[0].stay)
        assertTrue(a.pops.none { it.kind == Kind.HEDGEHOG }); assertTrue(b.pops.any { it.kind == Kind.HEDGEHOG })
    }

    @Test fun roundEnds() {
        val r = Round(Levels.level(4)); assertTrue(!r.over(0)); assertTrue(r.over(r.level.length))
        assertEquals(1, r.stars)
    }
}
