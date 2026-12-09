package com.mayank.circuitbuilder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {
    private fun solve(b: Board) {
        for (r in 0 until b.rows) for (c in 0 until b.cols) { val t = b.at(r, c); if (t.target >= 0) repeat(t.need()) { b.tap(r, c) } }
        for (r in 0 until b.rows) for (c in 0 until b.cols) if (b.at(r, c).kind == Kind.SWITCH && !b.at(r, c).closed) b.tap(r, c)
    }

    @Test fun rotationGoesClockwise() {
        assertEquals(Dir.E, Dir.rotate(Dir.N)); assertEquals(Dir.W, Dir.rotate(Dir.S)); assertEquals(Dir.N, Dir.rotate(Dir.W))
        assertEquals(Dir.E or Dir.W, Dir.rotate(Dir.N or Dir.S))
    }

    @Test fun everyLevelStartsBrokenAndSolvesInMinimumTaps() {
        for (n in 0..Levels.COUNT) {
            val b = Board(Levels.level(n, 4))
            assertFalse("level $n starts solved", b.solved())
            assertEquals("level $n path ends", Levels.level(n, 4).minusRow to 0, b.path.last())
            assertEquals(b.level.devices, b.tiles.count { it.device })
            solve(b)
            assertTrue("level $n", b.solved()); assertEquals(b.minTaps, b.taps); assertEquals(3, b.stars)
        }
    }

    @Test fun anOpenSwitchBreaksTheCircuit() {
        val b = Board(Levels.level(15))
        for (r in 0 until b.rows) for (c in 0 until b.cols) { val t = b.at(r, c); if (t.target >= 0) repeat(t.need()) { b.tap(r, c) } }
        assertFalse(b.solved())
        val sw = b.tiles.indexOfFirst { it.kind == Kind.SWITCH }
        b.tap(sw / b.cols, sw % b.cols); assertTrue(b.solved())
        b.tap(sw / b.cols, sw % b.cols); assertFalse(b.solved())
        assertFalse(b.tap(b.path[1].first, b.path[1].second) && b.at(b.path[1].first, b.path[1].second).device)
    }

    @Test fun extraTapsCostStars() {
        val b = Board(Levels.level(9))
        val decoy = b.tiles.indexOfFirst { it.turns && it.target < 0 }.let { if (it < 0) b.tiles.indexOfFirst { t -> t.turns } else it }
        repeat(8) { b.tap(decoy / b.cols, decoy % b.cols) }
        solve(b); assertTrue(b.solved()); assertEquals(2, b.stars)
    }
}
