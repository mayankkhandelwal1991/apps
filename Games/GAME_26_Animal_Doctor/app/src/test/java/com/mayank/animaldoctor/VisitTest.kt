package com.mayank.animaldoctor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VisitTest {
    private fun treat(v: Visit) { while (!v.done) { val s = v.step!!; v.pick(s.tool); repeat(s.taps) { v.use(s.spot) } } }

    @Test fun everyLevelCanBeTreated() {
        for (n in 0..Levels.COUNT) {
            val v = Visit(Levels.level(n, 3)); assertTrue(v.level.problems.isNotEmpty())
            assertEquals(v.level.problems.size, v.level.problems.toSet().size)
            treat(v); assertTrue(v.done); assertEquals(3, v.stars); v.level.problems.forEach { assertTrue(v.cured(it)) }
        }
    }

    @Test fun firstLevelsTeachEachProblemOnce() {
        assertEquals(Problem.entries.toList(), (1..6).map { Levels.level(it).problems.single() })
        assertEquals(3, Levels.level(30).problems.size); assertFalse(Levels.level(30).guided); assertTrue(Levels.level(2).guided)
    }

    @Test fun stepsNeedTheRightToolThenTheRightSpot() {
        val v = Visit(Levels.level(4)) // fever
        assertEquals(Apply.NO_TOOL, v.use(Spot.MOUTH))
        assertEquals(Pick.WRONG, v.pick(Tool.ICE)); assertEquals(1, v.mistakes)
        assertEquals(Pick.RIGHT, v.pick(Tool.THERMOMETER))
        assertEquals(Apply.WRONG_SPOT, v.use(Spot.PAW)); assertEquals(1, v.mistakes)
        assertEquals(Apply.STEP_DONE, v.use(Spot.MOUTH)); assertEquals(1, v.at)
        v.pick(Tool.MEDICINE); v.use(Spot.MOUTH); v.pick(Tool.ICE)
        assertEquals(Apply.ALL_DONE, v.use(Spot.HEAD)); assertEquals(2, v.stars)
        assertEquals(Pick.IGNORED, v.pick(Tool.ICE))
    }

    @Test fun scrubbingTakesSeveralTaps() {
        val v = Visit(Levels.level(1)) // mud
        v.pick(Tool.SPONGE); assertEquals(Apply.SCRUB, v.use(Spot.BELLY)); assertEquals(Apply.SCRUB, v.use(Spot.BELLY)); assertEquals(Apply.ALL_DONE, v.use(Spot.BELLY))
    }

    @Test fun problemDoneBetweenProblems() {
        val v = Visit(Levels.level(12)); assertEquals(2, v.level.problems.size)
        val first = v.level.problems[0]; var last: Apply? = null
        while (v.problem == first) { val s = v.step!!; v.pick(s.tool); repeat(s.taps) { last = v.use(s.spot) } }
        assertEquals(Apply.PROBLEM_DONE, last); assertTrue(v.cured(first)); assertFalse(v.cured(v.level.problems[1]))
    }
}
