package com.mayank.magicdrawingkids

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PagesTest {
    @Test fun sixteenPagesWithEnoughParts() {
        assertEquals(16, Pages.all.size)
        for (p in Pages.all) assertTrue("${p.name} has parts to colour", p.fillable.size >= 6)
    }

    @Test fun everyPartCanBeTapped() {
        for (p in Pages.all) for (i in p.fillable) assertNotNull("${p.name} part $i is reachable", p.pointFor(i))
    }

    @Test fun inkDetailsPassTheTapThrough() {
        val sun = Pages.all[0]
        val eye = sun.parts.indexOfFirst { it.ink }
        val (x, y) = sun.parts[eye].shape.anchor
        val hit = sun.hit(x, y)
        assertTrue(hit >= 0 && !sun.parts[hit].ink)
    }

    @Test fun shapes() {
        assertTrue(Shape.Ellipse(50f, 50f, 10f, 5f).contains(58f, 50f)); assertTrue(!Shape.Ellipse(50f, 50f, 10f, 5f).contains(50f, 57f))
        assertTrue(Shape.Box(0f, 0f, 10f, 10f, 3f).contains(5f, 5f)); assertTrue(!Shape.Box(0f, 0f, 10f, 10f, 3f).contains(0.2f, 0.2f))
        val tri = Shape.Poly(listOf(0f to 0f, 10f to 0f, 0f to 10f))
        assertTrue(tri.contains(2f, 2f)); assertTrue(!tri.contains(8f, 8f))
    }

    @Test fun fillsSaveAndLoad() {
        val f = intArrayOf(-1, 3, 100, 17, 102)
        assertArrayEquals(f, Fills.decode(Fills.encode(f), 5))
        assertArrayEquals(IntArray(4) { -1 }, Fills.decode("1,2", 4))      // page changed: start fresh
        assertEquals(21, Fills.all.size)
    }

    @Test fun dailyPageIsValid() { for (d in 0L..100L) assertTrue(Pages.daily(20_000 + d) in Pages.all.indices) }
}
