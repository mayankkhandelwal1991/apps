package com.mayank.mazeexplorer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MazeTest {
    @Test fun everyMazeIsPerfect() {
        for (n in 0..Levels.COUNT) {
            val (c, r) = Levels.size(n); val e = Levels.make(n, 9); val m = e.maze
            assertEquals("level $n is a tree", c * r - 1, m.openings())
            for (y in 0 until r) for (x in 0 until c) assertEquals("level $n reach $x,$y", x to y, m.path(0 to 0, x to y).last())
            for (y in 0 until r) for (x in 0 until c) for (d in 0..3) {           // walls are the same from both sides, edges closed
                val nx = x + Dir.dc[d]; val ny = y + Dir.dr[d]
                if (nx !in 0 until c || ny !in 0 until r) assertFalse(m.canGo(x, y, d)) else assertEquals(m.canGo(x, y, d), m.canGo(nx, ny, (d + 2) % 4))
            }
            assertEquals(3, e.stars.toSet().size); assertTrue(e.start !in e.stars && e.goal !in e.stars)
            for (st in e.stars) assertFalse("level $n star behind home", e.goal in m.path(e.start, st))
        }
    }

    @Test fun mazesGrow() {
        val (c1, r1) = Levels.size(1); val (c2, r2) = Levels.size(Levels.COUNT)
        assertTrue(c1 * r1 < c2 * r2); assertEquals(4 to 5, Levels.size(1))
    }

    @Test fun walkingHomeAlongThePathAndCollectingStars() {
        val e = Levels.make(12)
        assertFalse("edge above the start", e.step(0)); assertFalse("edge left of the start", e.step(3)); assertEquals(e.start, e.at)
        val e2 = Levels.make(12)
        // visit every star then go home, using only legal steps
        for (target in e2.stars + e2.goal) for (cell in e2.maze.path(e2.at, target).drop(1)) assertTrue(e2.toward(cell.first, cell.second))
        assertTrue(e2.done); assertEquals(3, e2.rating)
        val e3 = Levels.make(12); for (cell in e3.maze.path(e3.start, e3.goal).drop(1)) e3.toward(cell.first, cell.second)
        assertTrue(e3.done); assertTrue(e3.rating in 1..3)
    }

    @Test fun trailShrinksWhenYouWalkBack() {
        val e = Levels.make(3); val d = (0..3).first { e.maze.canGo(0, 0, it) }
        e.step(d); assertEquals(2, e.trail.size); e.step((d + 2) % 4); assertEquals(1, e.trail.size)
    }

    @Test fun hintPointsAlongTheWayHome() {
        val e = Levels.make(20); val h = e.hint()
        assertTrue(h.isNotEmpty()); assertTrue(e.toward(h[0].first, h[0].second))
    }
}
