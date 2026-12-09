package com.mayank.balancescale

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScaleTest {
    private fun greedy(w: Int, blocks: List<Int>): List<Int> { var left = w; val out = mutableListOf<Int>(); for (b in blocks.sortedDescending()) while (left >= b) { out += b; left -= b }; return out }

    private fun solve(s: Scale) {
        while (!s.done) when (val r = s.current!!) {
            is Round.Balance -> { val bs = greedy(r.weight, s.level.blocks); for ((i, b) in bs.withIndex()) assertEquals(if (i == bs.lastIndex) Move.BALANCED else Move.ADDED, s.add(b)) }
            is Round.Heavier -> assertEquals(Move.RIGHT, s.pick(r.answer))
        }
    }

    @Test fun everyLevelIsSolvablePerfectly() {
        for (n in 0..Levels.COUNT) {
            val s = Scale(Levels.level(n, 9)); assertEquals(Levels.ROUNDS, s.level.rounds.size)
            for (r in s.level.rounds) if (r is Round.Heavier) assertTrue(maxOf(r.a.kg, r.b.kg) / minOf(r.a.kg, r.b.kg) >= 3)
            solve(s); assertEquals(3, s.stars)
        }
    }

    @Test fun tooMuchThenTakeOffBalances() {
        val s = Scale(Levels.level(1))
        val r = s.current as Round.Balance
        repeat(r.weight - 1) { s.add(1) }; assertEquals(1, s.diff)
        assertEquals(Move.ADDED, s.add(2)); assertEquals(-1, s.diff)
        assertEquals(Move.BALANCED, s.remove(s.right.lastIndex).let { if (it == Move.REMOVED) s.add(1) else it })
        assertEquals(1, s.round); assertTrue(s.extra > 0)
    }

    @Test fun heavierRoundsAndMistakes() {
        val s = Scale(Levels.level(6))
        solveOne(s)
        val h = s.current as Round.Heavier
        assertEquals(Move.WRONG, s.pick(if (h.answer == h.a) h.b else h.a)); assertEquals(Move.RIGHT, s.pick(h.answer)); assertEquals(1, s.mistakes)
        assertTrue(Levels.level(25).rounds.filterIsInstance<Round.Balance>().any { it.hidden })
        assertEquals(3, Levels.fewest(17, listOf(1, 2, 5, 10)))
    }

    private fun solveOne(s: Scale) { val r = s.current as Round.Balance; for (b in greedy(r.weight, s.level.blocks)) s.add(b) }
}
