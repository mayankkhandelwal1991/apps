package com.mayank.dottodotpictures

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class DotsTest {
    @Test fun thirtyPicturesThatFitAndCanBeTapped() {
        assertEquals(Pictures.COUNT, Pictures.all.size)
        assertEquals(Pictures.all.size, Pictures.all.map { it.name }.toSet().size)
        for ((k, p) in Pictures.all.withIndex()) {
            assertTrue(p.name, p.dots.size in 4..26)
            for (d in p.dots) assertTrue("${p.name} $d", d.x in .02f..0.98f && d.y in .02f..0.98f)
            for (i in p.dots.indices) for (j in i + 1 until p.dots.size)
                assertTrue("${p.name} dots $i and $j too close", hypot(p.dots[i].x - p.dots[j].x, p.dots[i].y - p.dots[j].y) >= .065f)
            assertEquals(k, p.kind)
        }
    }

    @Test fun puzzlesGetBiggerAndLettersComeLater() {
        val first = Pictures.all.take(5).map { it.dots.size }.average(); val last = Pictures.all.takeLast(5).map { it.dots.size }.average()
        assertTrue("$first < $last", first < last)
        assertEquals("1", Pictures.label(1, 0)); assertEquals("12", Pictures.label(20, 11)); assertEquals("C", Pictures.label(21, 2))
        for (level in 21..30) assertTrue(Pictures.all[level - 1].dots.size <= 26)
    }

    @Test fun joiningInOrder() {
        val j = Join(Pictures.all[0])
        assertEquals(1, j.next)
        assertEquals(Join.Result.SAME, j.touch(0))
        assertEquals(Join.Result.WRONG, j.touch(3)); assertEquals(1, j.misses)
        assertEquals(Join.Result.RIGHT, j.touch(1)); assertEquals(Join.Result.RIGHT, j.touch(2))
        assertEquals(Join.Result.DONE, j.touch(3)); assertTrue(j.done); assertEquals(2, j.stars)
        val p = Join(Pictures.all[5]); for (i in 1 until p.count) p.touch(i); assertEquals(3, p.stars)
        val bad = Join(Pictures.all[5]); repeat(3) { bad.touch(5) }; assertEquals(1, bad.stars)
    }

    @Test fun findsTheClosestDot() {
        val j = Join(Pictures.all[1])
        val d = Pictures.all[1].dots[2]
        assertEquals(2, j.dotAt(d.x + .01f, d.y, .05f)); assertNull(j.dotAt(.5f, .7f, .05f))
    }

    @Test fun dailyIsAValidLevel() { for (d in 0L..100L) assertTrue(Pictures.daily(d) in 1..Pictures.COUNT) }
}
