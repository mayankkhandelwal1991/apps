package com.mayank.wiggleout

import org.junit.Assert.*
import org.junit.Test

class WormTest {
    private val all = (0..Levels.COUNT)
    @Test fun everyLevelCanBeClearedWithoutABump() {
        for (n in all) { val b = Levels.board(n, 3); while (!b.won) { val w = b.hint(); assertNotNull("stuck $n", w); assertTrue(b.tap(w!!)) }; assertEquals(3, b.stars) }
    }
    @Test fun wormsNeverOverlapAndAreConnected() {
        for (n in all) { val b = Levels.board(n); val seen = mutableSetOf<Int>()
            for (w in b.worms) { w.cells.forEach { assertTrue(seen.add(it)) }; w.cells.zipWithNext { a, c -> assertTrue((0..3).any { Board.next(b.w, b.h, a, it) == c }) } } }
    }
    @Test fun levelsArePuzzlesAndGrow() {
        for (n in 4..Levels.COUNT) { val b = Levels.board(n); assertTrue("no blocked worm in $n", b.worms.any { b.blocker(it) != null }); assertTrue("empty $n", b.worms.sumOf { it.cells.size } > b.w * b.h * .55) }
        assertTrue(Levels.board(300).worms.size > Levels.board(1).worms.size * 4)
    }
    @Test fun threeBumpsLose() {
        val b = Levels.board(20); val w = b.worms.first { b.blocker(it) != null }
        repeat(3) { assertFalse(b.tap(w)) }; assertTrue(b.lost); assertEquals(0, b.stars)
    }
    @Test fun levelsAreRepeatable() { for (n in listOf(1, 50, 300)) assertEquals(Levels.board(n).worms.map { it.cells }, Levels.board(n).worms.map { it.cells }) }
}
