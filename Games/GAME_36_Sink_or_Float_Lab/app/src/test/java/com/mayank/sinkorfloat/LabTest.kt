package com.mayank.sinkorfloat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LabTest {
    private fun solve(l: Lab) {
        while (!l.done) when (val r = l.current!!) {
            is Round.Predict -> l.guess(r.thing.floats)
            is Round.Pick -> l.pick(r.answer)
        }
    }

    @Test fun everyLevelHasFiveDifferentThingsAndCanBeAced() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 1)
            assertEquals(Levels.ROUNDS, lv.rounds.size)
            val things = lv.rounds.flatMap { when (it) { is Round.Predict -> listOf(it.thing); is Round.Pick -> listOf(it.a, it.b) } }
            assertEquals("level $n", things.size, things.toSet().size)
            for (r in lv.rounds) if (r is Round.Pick) assertTrue(r.a.floats != r.b.floats)
            val l = Lab(lv); solve(l); assertEquals(3, l.stars)
        }
    }

    @Test fun pickAnswerIsTheOneThatSinksOrFloats() {
        val r = Round.Pick(Thing.KEY, Thing.APPLE, sinks = true); assertEquals(Thing.KEY, r.answer)
        val f = Round.Pick(Thing.KEY, Thing.APPLE, sinks = false); assertEquals(Thing.APPLE, f.answer)
    }

    @Test fun wrongGuessStillMovesOnAndCostsStars() {
        val l = Lab(Levels.level(3))
        val r = l.current as Round.Predict
        assertEquals(false, l.guess(!r.thing.floats)); assertEquals(1, l.round); assertEquals(listOf(r.thing), l.tank)
        assertNull(l.pick(Thing.KEY))
        solve(l); assertEquals(2, l.stars)
        val l2 = Lab(Levels.level(3)); repeat(2) { val x = l2.current as Round.Predict; l2.guess(!x.thing.floats) }; solve(l2); assertEquals(1, l2.stars)
        assertFalse(Levels.level(5).rounds.any { it is Round.Pick }); assertTrue(Levels.level(25).rounds.count { it is Round.Pick } == 3)
    }
}
