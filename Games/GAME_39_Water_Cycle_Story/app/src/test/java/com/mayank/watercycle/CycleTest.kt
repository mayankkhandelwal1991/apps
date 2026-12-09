package com.mayank.watercycle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleTest {
    private fun runCycle(c: Cycle) {
        while (c.stage != Stage.COLLECTION) c.act(c.wants()!!)
        c.collected()
        c.question?.let { c.answer(it.stage) }
    }

    @Test fun everyLevelCompletesWithThreeStars() {
        for (n in 0..Levels.COUNT) {
            val c = Cycle(Levels.level(n, 3))
            var guard = 0
            while (!c.done && guard++ < 20) runCycle(c)
            assertTrue("level $n", c.done); assertEquals(3, c.stars); assertEquals(c.level.cycles, c.cycles)
        }
    }

    @Test fun stagesGoInOrderAndSnowNeedsMelting() {
        val c = Cycle(Levels.level(9)); assertTrue(c.level.snow)
        val seen = mutableListOf(c.stage)
        while (c.stage != Stage.COLLECTION) { repeat(Levels.STEPS) { c.act(c.wants()!!) }; seen += c.stage }
        assertEquals(listOf(Stage.EVAPORATION, Stage.CONDENSATION, Stage.PRECIPITATION, Stage.MELTING, Stage.COLLECTION), seen)
        val plain = Cycle(Levels.level(1)); assertFalse(plain.level.snow)
        repeat(Levels.STEPS * 3) { plain.act(plain.wants()!!) }; assertEquals(Stage.COLLECTION, plain.stage)
        assertEquals(Act.IGNORED, plain.act(Action.SUN))
    }

    @Test fun wrongActionsAndAnswersAreMistakes() {
        val c = Cycle(Levels.level(12))
        assertEquals(Act.WRONG, c.act(Action.CLOUD)); assertEquals(Act.WRONG, c.act(Action.WIND)); assertEquals(0, c.progress)
        while (c.stage != Stage.COLLECTION) c.act(c.wants()!!)
        assertEquals(Act.CYCLE_DONE, c.collected())
        val q = c.question!!; assertEquals(4, q.choices.toSet().size)
        assertEquals(false, c.answer(q.choices.first { it != q.stage })); assertEquals(true, c.answer(q.stage)); assertNull(c.question)
        assertEquals(3, c.mistakes)
        runCycle(c); assertTrue(c.done); assertEquals(2, c.stars)
    }
}
