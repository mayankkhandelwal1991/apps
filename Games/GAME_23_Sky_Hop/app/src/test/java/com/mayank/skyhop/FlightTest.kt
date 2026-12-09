package com.mayank.skyhop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlightTest {
    /** A simple pilot: flap when below the next gap's centre and falling. */
    private fun fly(f: Flight, lazy: Boolean = false): Int {
        var steps = 0
        while (!f.done && steps++ < 200_000) {
            val g = f.nextGap
            if (!lazy && g != null && f.y > g.cy + .02f && f.vy > -.1f) f.flap()
            f.step(1 / 60f)
        }
        return steps
    }

    @Test fun everyLevelCanBeFlownWithoutABump() {
        for (n in 0..Levels.COUNT) {
            val f = Flight(Levels.level(n, 6)); fly(f)
            assertTrue("level $n", f.done); assertEquals("level $n bonks", 0, f.bonks); assertEquals(3, f.stars)
            assertEquals(f.level.gaps.size, f.berries)
        }
    }

    @Test fun doingNothingStillFinishesWithBumps() {
        val f = Flight(Levels.level(4)); fly(f, lazy = true)
        assertTrue(f.done); assertTrue(f.bonks > 0); assertEquals(f.level.gaps.size, f.passed); assertTrue(f.stars < 3)
    }

    @Test fun gapsStayReachable() {
        for (n in 1..Levels.COUNT) {
            val g = Levels.level(n).gaps
            for (i in 1 until g.size) assertTrue(kotlin.math.abs(g[i].cy - g[i - 1].cy) <= .26f)
            assertTrue(g.all { it.cy - it.h / 2 > 0f && it.cy + it.h / 2 < 1f })
        }
    }

    @Test fun flapGoesUpGravityComesDown() {
        val f = Flight(Levels.level(1)); val y0 = f.y
        f.flap(); repeat(10) { f.step(1 / 60f) }; assertTrue(f.y < y0)
        repeat(90) { f.step(1 / 60f) }; assertTrue(f.y > y0)
    }

    @Test fun harderLater() {
        val a = Levels.level(1); val b = Levels.level(30)
        assertTrue(a.gaps.size < b.gaps.size); assertTrue(a.gaps[0].h > b.gaps[0].h); assertTrue(a.speed < b.speed)
    }
}
