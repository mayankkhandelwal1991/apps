package com.mayank.spotthedifference

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class SpotTest {
    @Test fun everyLevelHasTheRightNumberOfRealDifferences() {
        for (n in 0..Levels.COUNT) {
            val p = Levels.make(n, 42)
            assertEquals("level $n", Levels.diffCount(n), p.diffs.size)
            // each difference really changes something at that spot
            for (d in p.diffs) {
                val l = p.left.filter { hypot(it.x - d.x, it.y - d.y) < .001f }; val r = p.right.filter { hypot(it.x - d.x, it.y - d.y) < .001f }
                assertTrue("level $n ${d.change}", l != r)
            }
            // outside the differences the pictures are the same
            val near = { e: Elem -> p.diffs.any { hypot(it.x - e.x, it.y - e.y) < .001f } }
            assertEquals("level $n", p.left.filterNot(near).toSet(), p.right.filterNot(near).toSet())
            for (e in p.left + p.right) assertTrue("level $n $e", e.x in 0f..1f && e.y in 0f..1f)
        }
    }

    @Test fun differencesDoNotSitOnTopOfEachOther() {
        for (n in 1..Levels.COUNT) { val ds = Levels.make(n).diffs
            for (i in ds.indices) for (j in i + 1 until ds.size) assertTrue("level $n", hypot(ds[i].x - ds[j].x, ds[i].y - ds[j].y) > .05f) }
    }

    @Test fun harderLater() { assertTrue(Levels.diffCount(1) < Levels.diffCount(Levels.COUNT)); assertTrue(Levels.elemCount(1) < Levels.elemCount(Levels.COUNT)) }

    @Test fun tappingFindsEachDifferenceOnce() {
        val s = Spot(Levels.make(7))
        assertNull(s.tap(-1f, -1f))
        for ((i, d) in s.pair.diffs.withIndex()) { assertEquals(i, s.tap(d.x + .01f, d.y)); assertNull(s.tap(d.x, d.y)) }
        assertTrue(s.done); assertEquals(3, s.stars)
    }

    @Test fun hints() { val s = Spot(Levels.make(3)); assertEquals(0, s.hint()); assertEquals(2, s.stars); s.hint(); assertEquals(1, s.stars) }
}
