package com.mayank.gkquiz

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TripTest {
    @Test fun bankIsWellFormed() {
        assertEquals(BANK.size, BANK.map { it.id }.toSet().size)
        for (q in BANK) { assertEquals(3, q.options.size); assertEquals(3, q.options.toSet().size) }
        for (t in Topic.entries) for (tier in 1..3) assertTrue("$t $tier", BANK.count { it.topic == t && it.tier == tier } >= 3)
    }

    @Test fun everyLevelReachesTheFinishPerfectly() {
        for (n in 0..Levels.COUNT) {
            val t = Trip(Levels.level(n, 5)); var guard = 0
            while (!t.done && guard++ < 100) {
                val s = t.roll()
                if (s == Step.ASK) { val q = t.question!!; assertTrue(q.tier <= t.level.maxTier); assertEquals(Step.RIGHT, t.answer(q.answer)) }
            }
            assertTrue(t.done); assertEquals(3, t.stars); assertTrue("level $n asked ${t.right}", t.right >= 3)
        }
    }

    @Test fun sameLevelSameRolls() {
        val a = Trip(Levels.level(7)); val b = Trip(Levels.level(7))
        repeat(3) { a.roll(); b.roll(); assertEquals(a.lastRoll, b.lastRoll); assertEquals(a.question?.id, b.question?.id); a.question?.let { a.answer(it.answer); b.answer(it.answer) } }
    }

    @Test fun wrongAnswersCostStarsAndRollingWaitsForTheAnswer() {
        val t = Trip(Levels.level(12))
        while (t.question == null) t.roll()
        assertEquals(Step.IGNORED, t.roll())
        val q = t.question!!; assertEquals(Step.WRONG, t.answer(q.options[1]))
        while (!t.done) if (t.roll() == Step.ASK) t.answer(t.question!!.answer)
        assertTrue(t.stars < 3 || t.right >= 9)
    }
}
