package com.mayank.colorecho

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EchoTest {
    private fun perfect(e: Echo) { while (!e.done) for (b in e.round) e.press(b) }

    @Test fun everyLevelCanBeEchoedPerfectly() {
        for (n in 0..Levels.COUNT) {
            val e = Echo(Levels.level(n, 2)); perfect(e)
            assertTrue(e.done); assertEquals(e.level.target, e.shown); assertEquals(3, e.stars)
            assertTrue(e.tune.all { it in 0 until e.level.birds })
            for (i in 2 until e.tune.size) assertTrue("level $n", !(e.tune[i] == e.tune[i - 1] && e.tune[i] == e.tune[i - 2]))
        }
    }

    @Test fun roundsGrowByOne() {
        val e = Echo(Levels.level(5))
        assertEquals(1, e.shown); assertEquals(Press.ROUND_DONE, e.press(e.tune[0])); assertEquals(2, e.shown)
        assertEquals(Press.RIGHT, e.press(e.tune[0])); assertEquals(Press.ROUND_DONE, e.press(e.tune[1])); assertEquals(3, e.shown)
    }

    @Test fun aWrongBirdReplaysTheSameRound() {
        val e = Echo(Levels.level(9)); e.press(e.tune[0])
        val wrong = (0 until e.level.birds).first { it != e.tune[0] }
        assertEquals(Press.WRONG, e.press(wrong)); assertEquals(2, e.shown); assertEquals(0, e.at); assertEquals(1, e.mistakes)
        perfect(e); assertEquals(2, e.stars)
        assertEquals(Press.IGNORED, e.press(0))
    }

    @Test fun harderLater() {
        val a = Levels.level(1); val b = Levels.level(30)
        assertTrue(a.birds < b.birds); assertTrue(a.target < b.target); assertTrue(a.noteMs > b.noteMs)
    }
}
