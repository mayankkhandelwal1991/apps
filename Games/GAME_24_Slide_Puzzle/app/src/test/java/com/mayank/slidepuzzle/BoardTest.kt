package com.mayank.slidepuzzle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {
    @Test fun everyLevelStartsShuffledAndTheSolutionSolvesIt() {
        for (n in 0..Levels.COUNT) {
            val b = Levels.board(n, 7)
            assertFalse("level $n starts solved", b.solved)
            assertEquals(b.size * b.size, b.cells.toSet().size)
            for (t in b.solution()) assertEquals("level $n tap $t", listOf(t), b.tap(t))
            assertTrue("level $n solved", b.solved); assertEquals(3, b.stars)
        }
    }

    @Test fun onlyTilesInLineWithTheGapMove() {
        val b = Levels.board(5); val blank = b.blankPos()
        val far = (0 until b.cells.size).first { it / b.size != blank / b.size && it % b.size != blank % b.size }
        assertTrue(b.tap(b.cells[far]).isEmpty()); assertEquals(0, b.moves)
        assertTrue(b.tap(b.blankTile).isEmpty())
    }

    @Test fun tappingAcrossTheRowSlidesSeveralTiles() {
        val b = Levels.board(3)
        val blank = b.blankPos(); val r = blank / b.size
        val farCol = if (blank % b.size == 0) b.size - 1 else 0
        val tile = b.cells[r * b.size + farCol]
        val moved = b.tap(tile)
        assertEquals(kotlin.math.abs(farCol - blank % b.size), moved.size); assertEquals(r * b.size + farCol, b.blankPos())
        assertEquals(moved.size, b.moves)
    }

    @Test fun sizesAndShufflesGrow() {
        assertEquals(3, Levels.size(1)); assertEquals(4, Levels.size(25))
        assertTrue(Levels.shuffles(1) < Levels.shuffles(30))
        assertEquals((1..10).map { Levels.picture(it) }.toSet().size, Levels.PICTURES)
    }

    @Test fun lotsOfMovesLowersStars() {
        val b = Levels.board(2)
        val t = b.solution().first()                 // a tile next to the gap
        repeat(b.shuffleMoves * 5) { assertEquals(1, b.tap(t).size) }   // back and forth (even count: back to the start)
        assertFalse(b.solved); assertEquals(1, b.stars)
    }
}
