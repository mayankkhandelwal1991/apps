package com.mayank.hiddenobjectsfun

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class HuntTest {
    @Test fun everyLevelPlacesAllThingsInsideWithoutOverlap() {
        for (n in 0..Levels.COUNT) {
            val (t, d) = Levels.layout(n, 123)
            assertEquals("level $n targets", Levels.targets(n), t.size)
            assertEquals("level $n decoys", Levels.decoys(n), d.size)
            assertEquals("targets are different kinds", t.size, t.map { it.kind }.toSet().size)
            assertTrue("no decoy looks like a target", d.none { x -> t.any { it.kind == x.kind } })
            val all = t + d
            for (a in all) assertTrue("level $n $a", a.x - a.size >= -.001f && a.x + a.size <= 1.001f && a.y - a.size >= .1f && a.y + a.size <= .97f)
            for (i in all.indices) for (j in i + 1 until all.size)
                assertTrue("level $n overlap", hypot(all[i].x - all[j].x, all[i].y - all[j].y) >= (all[i].size + all[j].size) * .6f)
        }
    }

    @Test fun levelsGetHarder() {
        assertTrue(Levels.targets(1) < Levels.targets(Levels.COUNT)); assertTrue(Levels.size(1) > Levels.size(Levels.COUNT))
        assertEquals(Levels.SCENES, (1..Levels.COUNT).map { Levels.scene(it) }.toSet().size)
    }

    @Test fun tappingFindsEachThingOnce() {
        val (t, d) = Levels.layout(5); val h = Hunt(t, d)
        assertNull(h.tap(.5f, .02f))
        for ((i, x) in t.withIndex()) { assertEquals(i, h.tap(x.x + x.size * .3f, x.y)); assertNull(h.tap(x.x, x.y)) }
        assertTrue(h.done); assertEquals(3, h.stars)
    }

    @Test fun hintsLowerTheStarsAndPointAtSomethingLeft() {
        val (t, d) = Levels.layout(9); val h = Hunt(t, d)
        h.tap(t[0].x, t[0].y)
        assertEquals(1, h.hint()); assertEquals(2, h.stars); h.hint(); assertEquals(1, h.stars)
    }

    @Test fun dailyIsStable() { assertEquals(Levels.layout(0, 77), Levels.layout(0, 77)) }
}
