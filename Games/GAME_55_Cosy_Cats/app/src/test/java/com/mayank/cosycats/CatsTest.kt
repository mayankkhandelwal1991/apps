package com.mayank.cosycats

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class CatsTest {
    private val lines = File("src/main/res/raw/puzzles.txt").readLines().filter { it.isNotBlank() }
    private fun count(c: Cats, r: Int = 0, acc: List<Int> = emptyList()): Int = if (r == c.n) 1 else (0 until c.n).sumOf { x ->
        if (acc.withIndex().any { (y, a) -> c.clash(r * c.n + x, y * c.n + a) }) 0 else count(c, r + 1, acc + x) }
    @Test fun everyPuzzleHasExactlyOneAnswer() {
        assertEquals(Cats.COUNT + Cats.DAILIES, lines.size); assertEquals(lines.size, lines.toSet().size)
        for (l in lines) { val c = Cats(l); assertEquals(l, 1, count(c)); assertEquals(c.n, c.rug.toSet().size); for (r in 0 until c.n) assertTrue(c.cat(r * c.n + c.answer[r])); assertTrue(c.won); assertEquals(3, c.stars) }
    }
    @Test fun wrongCatsCostAndThreeLose() {
        val c = Cats(lines[40]); val bad = c.cell.indices.filter { !c.isAnswer(it) }; for (i in 0..2) assertFalse(c.cat(bad[i])); assertTrue(c.lost)
    }
    @Test fun rugsAreInOnePiece() {
        for (l in lines) { val c = Cats(l); for (k in 0 until c.n) { val all = c.rug.indices.filter { c.rug[it] == k }; val seen = mutableSetOf(all[0]); val st = ArrayDeque(seen)
            while (st.isNotEmpty()) { val x = st.removeFirst(); for (y in all) if (y !in seen && ((x / c.n == y / c.n && kotlin.math.abs(x - y) == 1) || kotlin.math.abs(x - y) == c.n)) { seen += y; st += y } }; assertEquals(all.size, seen.size) } }
    }
}
