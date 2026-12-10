package com.mayank.quiltpop

import org.junit.Assert.*
import org.junit.Test

class QuiltTest {
    private val lines = (0..7).flatMap { j -> listOf(List(8) { j * 8 + it }, List(8) { it * 8 + j }) }
    private class Plan(val b: IntArray, val left: Set<Int>, val gain: Double, val moves: List<Triple<Int, Int, Int>>, val score: Double)
    private fun sew(q: Quilt, s: Plan, i: Int): List<Plan> {
        val p = q.tray[i]!!
        return (0..8 - p.h).flatMap { y -> (0..8 - p.w).mapNotNull { x ->
            if (p.cells.any { (a, c) -> s.b[(y + c) * 8 + x + a] >= 0 }) return@mapNotNull null
            val b = s.b.copyOf(); for ((a, c) in p.cells) b[(y + c) * 8 + x + a] = 1
            val pop = lines.filter { l -> l.all { b[it] >= 0 } }.flatten().toSet(); for (c in pop) b[c] = -1
            val left = s.left - pop; val gain = s.gain + (s.left.size - left.size) * 15 + pop.size * 1.5
            var v = gain
            for (l in lines) { val f = l.count { b[it] >= 0 }; v += f * f * .05 * (1 + l.count { it in left }) }
            for (c in 0..63) if (b[c] >= 0) v -= .8 else { val xx = c % 8; val yy = c / 8
                v -= when (listOf(xx > 0 && b[c - 1] < 0, xx < 7 && b[c + 1] < 0, yy > 0 && b[c - 8] < 0, yy < 7 && b[c + 8] < 0).count { it }) { 0 -> 6.0; 1 -> 2.0; else -> 0.0 } }
            Plan(b, left, gain, s.moves + Triple(i, x, y), v)
        } }
    }
    /** A careful player who thinks about all three patches in hand, in every order, before sewing. */
    private fun bot(q: Quilt): Boolean {
        while (!q.won && !q.stuck && q.used < 600) {
            var beam = listOf(Plan(q.board.copyOf(), q.buttons.toSet(), 0.0, emptyList(), 0.0))
            while (true) {
                val next = beam.flatMap { s -> (0..2).filter { i -> q.tray[i] != null && s.moves.none { it.first == i } }.flatMap { sew(q, s, it) } }.sortedByDescending { it.score }.take(24)
                if (next.isEmpty()) break
                beam = next
                if (next.any { it.left.isEmpty() }) { beam = next.filter { it.left.isEmpty() }; break }
            }
            if (beam[0].moves.isEmpty()) return false
            for ((i, x, y) in beam[0].moves) if (!q.won) assertNotNull(q.place(i, x, y))
        }
        return q.won
    }
    @Test fun aCarefulPlayerWinsAlmostEveryLevelFirstTry() {
        val stars = IntArray(4); val lost = (0..Quilt.COUNT).filterNot { val q = Quilt(it, 4); bot(q).also { stars[q.stars]++ } }
        println("lost ${lost.size}: $lost stars ${stars.toList()}"); assertTrue("lost $lost", lost.size <= Quilt.COUNT / 20)
    }
    @Test fun finishingARowPopsItAndItsButtons() {
        val q = Quilt(1); q.board.fill(-1); q.buttons.clear(); q.buttons += 0; for (x in 0..6) q.board[x] = 1
        q.tray[0] = Patch(listOf(0 to 0), 2); val out = q.place(0, 7, 0)
        assertEquals((0..7).toSet(), out); assertTrue(q.won); assertTrue(q.board.all { it < 0 })
    }
    @Test fun piecesCannotOverlapOrLeaveTheQuilt() {
        val q = Quilt(1); q.board.fill(-1); q.board[0] = 1; q.tray[0] = Patch(listOf(0 to 0, 1 to 0), 2)
        assertNull(q.place(0, 0, 0)); assertNull(q.place(0, 7, 0)); assertNotNull(q.place(0, 1, 0))
    }
    @Test fun goalsGrow() { assertTrue(Quilt(240).goal > Quilt(1).goal * 3); for (n in 1..Quilt.COUNT) assertFalse(Quilt(n).stuck) }
}
