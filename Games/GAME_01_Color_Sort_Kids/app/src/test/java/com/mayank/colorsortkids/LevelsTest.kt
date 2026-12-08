package com.mayank.colorsortkids

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelsTest {
    private fun replay(b0: Board, sol: List<Pair<Int, Int>>): Board =
        sol.fold(b0) { b, m -> b.pour(m.first, m.second)!!.first }

    @Test fun allLevelsAreSolvableAndDeterministic() {
        for (n in 1..Levels.COUNT) {
            val l = Levels.level(n)
            assertEquals(l.board, Levels.level(n).board)
            assertFalse("level $n starts solved", l.board.solved)
            val colours = Levels.colours(n)
            if (n > 1) assertEquals(colours + 2, l.board.tubes.size)
            for (c in 0 until (if (n == 1) 3 else colours)) assertEquals("level $n colour $c", 4, l.board.tubes.sumOf { t -> t.count { it == c } })
            val sol = Solver.solve(l.board)
            assertNotNull("level $n unsolvable", sol)
            assertTrue(replay(l.board, sol!!).solved)
        }
    }

    @Test fun dailyIsSolvable() {
        for (d in 20000L..20010L) assertTrue(replay(Levels.daily(d).board, Solver.solve(Levels.daily(d).board)!!).solved)
    }

    @Test fun pourRules() {
        val b = Board(listOf(listOf(0, 1, 1), listOf(1), listOf(), listOf(0, 0, 0, 1)))
        val (b2, m) = b.pour(0, 1)!!
        assertEquals(2, m.count)                       // both top 1s move
        assertEquals(listOf(1, 1, 1), b2.tubes[1])
        assertEquals(null, b.pour(1, 3))               // full tube
        assertEquals(null, b.pour(2, 0))               // empty source
        assertFalse(b.canPour(0, 3))
    }

    @Test fun stars() {
        assertEquals(3, Levels.stars(10, 10, 0))
        assertEquals(2, Levels.stars(14, 10, 0))
        assertEquals(2, Levels.stars(10, 10, 1))
        assertEquals(1, Levels.stars(30, 10, 0))
    }
}
