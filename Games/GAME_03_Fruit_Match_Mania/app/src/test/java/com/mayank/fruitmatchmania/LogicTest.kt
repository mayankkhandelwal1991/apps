package com.mayank.fruitmatchmania

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {
    /** Greedy player: picks the swap that collects the most still-needed fruit. Returns moves used, or null if it lost. */
    private fun bot(level: Level, seed: Long = level.seed): Int? {
        val eng = Engine(Levels.W, Levels.H, level.kinds, seed)
        var board = eng.deal()
        val need = level.goals.toMutableMap()
        for (move in 1..level.moves) {
            val trial = Engine(Levels.W, Levels.H, level.kinds, move.toLong())
            val best = board.moves().maxByOrNull { (a, b) ->
                trial.play(board, a, b).sumOf { s -> need.entries.sumOf { (k, v) -> minOf(v, s.collected[k]) } } * 10 + trial.play(board, a, b).size
            } ?: return null
            val steps = eng.play(board, best.first, best.second)
            assertTrue("a listed move must do something", steps.isNotEmpty())
            for (s in steps) for (k in need.keys) need[k] = maxOf(0, need[k]!! - s.collected[k])
            board = steps.last().board
            if (board.moves().isEmpty()) board = eng.shuffle(board)
            if (need.values.all { it == 0 }) return move
        }
        return null
    }

    @Test fun everyLevelCanBeWonByASimplePlayer() {
        val report = StringBuilder()
        var lost = 0
        for (n in 1..Levels.COUNT) {
            val l = Levels.level(n); val used = bot(l)
            if (used == null) lost++
            report.append("L$n moves=${l.moves} bot=${used ?: "LOST"}  ")
        }
        println(report)
        assertEquals(report.toString(), 0, lost)
    }

    /** Prints the MOVES table for Logic.kt (run: ./gradlew testDebugUnitTest -Pcalibrate). */
    @Test fun calibrate() {
        if (System.getenv("CALIBRATE") == null) return
        val out = (1..Levels.COUNT).map { n ->
            val l = Levels.level(n).copy(moves = 200)
            val worst = (0L until 5L).maxOf { k -> bot(l, l.seed + k * 1_000_003L) ?: 200 }
            worst * 3 / 2 + 3
        }
        println("MOVES=" + out.joinToString(", "))
    }

    @Test fun dailyCanBeWon() {
        for (d in 20_000L..20_030L) assertNotNull("day $d", bot(Levels.daily(d)))
    }

    @Test fun dealtBoardsHaveNoRunsAndAMove() {
        for (s in 1L..200L) {
            val b = Engine(7, 8, 6, s).deal()
            assertFalse(b.hasMatch()); assertTrue(b.moves().isNotEmpty())
        }
    }

    @Test fun boardStaysFullAfterEveryStep() {
        val eng = Engine(7, 8, 5, 3); var b = eng.deal()
        repeat(200) {
            val (x, y) = b.moves().first()
            for (s in eng.play(b, x, y)) { b = s.board; assertTrue(b.cells.all { it != null }) }
            assertFalse("cascades end with no run left", b.hasMatch())
            if (b.moves().isEmpty()) b = eng.shuffle(b)
        }
    }

    @Test fun lineOfFourMakesStripedAndFiveMakesRainbow() {
        // Row 7: 0 0 1 0 0 x x  → swap (2) with (2 above, kind 0) makes five in a row.
        val k = IntArray(56) { i -> listOf(2, 3, 4, 5)[(i + (i / 7) * 2) % 4] }   // no runs anywhere
        k[49] = 0; k[50] = 0; k[51] = 1; k[52] = 0; k[53] = 0; k[44] = 0           // bottom row 0 0 1 0 0, a 0 above the 1
        val b = Board(7, 8, Array(56) { Tile(it + 1, k[it]) })
        assertFalse(b.hasMatch())
        val steps = Engine(7, 8, 6, 1).play(b, 44, 51)
        assertTrue(steps.isNotEmpty())
        assertTrue(steps.first().made.values.any { it.special == Special.RAINBOW })
    }

    /** The on-phone "out of moves" test relies on worst-move play losing level 1. */
    @Test fun worstPlayLosesLevelOne() {
        val l = Levels.level(1)
        val eng = Engine(Levels.W, Levels.H, l.kinds, l.seed); var board = eng.deal()
        val need = l.goals.toMutableMap()
        repeat(l.moves) { move ->
            val trial = Engine(Levels.W, Levels.H, l.kinds, (l.moves - move).toLong())
            val m = board.moves().minBy { (a, b) -> trial.play(board, a, b).let { st -> st.sumOf { s -> need.entries.sumOf { (k, v) -> minOf(v, s.collected[k]) } } * 10 + st.size } }
            val steps = eng.play(board, m.first, m.second)
            for (s in steps) for (k in need.keys) need[k] = maxOf(0, need[k]!! - s.collected[k])
            board = steps.last().board
            if (need.values.any { it > 0 } && move < l.moves - 1 && board.moves().isEmpty()) board = eng.shuffle(board)
        }
        assertTrue("worst play should not finish level 1: $need", need.values.any { it > 0 })
    }

    @Test fun stars() {
        assertEquals(3, Levels.stars(6, 20)); assertEquals(2, Levels.stars(2, 20)); assertEquals(1, Levels.stars(1, 20))
    }
}
