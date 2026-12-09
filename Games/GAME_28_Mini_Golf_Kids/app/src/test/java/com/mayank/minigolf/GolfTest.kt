package com.mayank.minigolf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class GolfTest {
    @Test fun everyHoleCanBeSunkNearPar() {
        for (n in 0..Levels.COUNT) {
            val g = Golf(Levels.course(n, 5))
            while (!g.sunk && g.strokes < 12) { val (x, y) = Caddie.shot(g); g.putt(x, y); g.roll() }
            assertTrue("level $n took ${g.strokes}", g.sunk); assertTrue("level $n: ${g.strokes} vs par ${g.course.par}", g.strokes <= g.course.par + 2)
        }
    }

    @Test fun samePuttSameRoll() {
        val a = Golf(Levels.course(6)).also { it.putt(3f, -11f) }; val b = Golf(Levels.course(6)).also { it.putt(3f, -11f) }
        var t = 0f; while (a.moving) { a.step(.016f + (t * 7 % 3) * .004f); t += 1 }   // uneven frames
        b.roll(); assertEquals(a.x, b.x, 1e-4f); assertEquals(a.y, b.y, 1e-4f)
    }

    @Test fun ballStaysOnTheCourseAndOutOfWalls() {
        for (n in 1..Levels.COUNT) for (a in 0 until 360 step 30) {
            val g = Golf(Levels.course(n)); val r = Math.toRadians(a.toDouble())
            g.putt((Math.cos(r) * 16).toFloat(), (Math.sin(r) * 16).toFloat())
            while (g.moving) { g.step(.016f)
                assertTrue(g.x in 0f..W && g.y in 0f..H)
                for (b in g.course.blocks) assertFalse("level $n inside a wall", g.x > b.l + .05f && g.x < b.r - .05f && g.y > b.t + .05f && g.y < b.b - .05f) }
        }
    }

    @Test fun sandSlowsTheBallAndBumpersBoost() {
        val clear = Golf(Courses.base[0]).also { it.putt(0f, -9f) }.roll(); val sandy = Golf(Courses.base[3]).also { it.putt(0f, -9f) }.roll()
        assertTrue(hypot(clear.x - 5f, clear.y - 13f) > hypot(sandy.x - 5f, sandy.y - 13f))
        val g = Golf(Courses.base[1]); g.putt(0f, -8f); var bumped = false
        while (g.moving) if (g.step(.016f) == Event.BUMP) bumped = true
        assertTrue(bumped); assertEquals(0, g.hitBumper)
    }

    @Test fun gentleTapsDoNothingAndStarsFollowPar() {
        val g = Golf(Levels.course(1)); assertFalse(g.putt(.3f, -.3f)); assertEquals(0, g.strokes)
        g.putt(0f, -12f); assertFalse(g.putt(0f, -5f)); g.roll()
        assertTrue(g.sunk || g.strokes == 1)
        val h = Golf(Levels.course(1)); repeat(5) { h.putt(0f, 2f); h.roll() }; assertEquals(1, h.stars)
    }
}
