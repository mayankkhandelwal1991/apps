package com.mayank.numberfrog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PondTest {
    /** Plays [p] perfectly with a breadth-first plan. */
    private fun solve(p: Pond) {
        while (!p.done) {
            val r = p.current!!
            if (r.mode == Mode.GUESS) { p.guess(r.target); continue }
            val left = Levels.fewest(p.frog, r.target, r.cards, p.level.max)
            val c = r.cards.first { c -> val y = p.frog + c; y in 0..p.level.max && Levels.fewest(y, r.target, r.cards, p.level.max) == left - 1 }
            p.jump(c)
        }
    }

    @Test fun everyRoundIsReachableAndLevelsCanBeAced() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 8)
            for (r in lv.rounds) {
                assertTrue(r.start in 0..lv.max && r.target in 0..lv.max)
                if (r.mode == Mode.HOP) assertTrue("level $n", Levels.fewest(r.start, r.target, r.cards, lv.max) > 0)
            }
            val p = Pond(lv); solve(p); assertEquals(3, p.stars)
        }
    }

    @Test fun offTheLineAndWrongGuessesAreMistakes() {
        val p = Pond(Levels.level(7))
        val r = p.current!!; assertEquals(Mode.HOP, r.mode)
        while (p.frog + 3 <= p.level.max) { if (p.jump(1) == Hop.CAUGHT) return }
        assertEquals(Hop.OFF_LINE, p.jump(3)); assertEquals(1, p.mistakes)
        assertEquals(Hop.IGNORED, p.guess(0))
    }

    @Test fun guessRoundsAndBackwardJumps() {
        val lv = Levels.level(20)
        assertTrue(lv.rounds.any { it.mode == Mode.GUESS }); assertTrue(lv.rounds.first().cards.any { it < 0 })
        val p = Pond(lv); p.jump(lv.rounds[0].cards.first { it > 0 })
        while (p.current!!.mode != Mode.GUESS) { solve1(p) }
        val g = p.current!!; assertEquals(Hop.WRONG, p.guess((g.target + 1) % (lv.max + 1))); assertEquals(Hop.RIGHT, p.guess(g.target))
        assertEquals(2, Levels.fewest(0, 7, listOf(1, 2, 5), 10))
    }

    private fun solve1(p: Pond) {
        val r = p.current!!; val left = Levels.fewest(p.frog, r.target, r.cards, p.level.max)
        p.jump(r.cards.first { c -> val y = p.frog + c; y in 0..p.level.max && Levels.fewest(y, r.target, r.cards, p.level.max) == left - 1 })
    }
}
