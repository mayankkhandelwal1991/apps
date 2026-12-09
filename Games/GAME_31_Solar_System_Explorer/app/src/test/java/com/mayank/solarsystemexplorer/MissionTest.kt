package com.mayank.solarsystemexplorer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionTest {
    private fun solve(m: Mission) {
        while (m.phase == Phase.PLACE) { val p = m.tray.first(); m.place(p, p.orbit) }
        while (m.phase == Phase.QUIZ) m.answer(m.current!!.answer)
    }

    @Test fun everyLevelIsSolvableAndSane() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 4)
            assertEquals(lv.toPlace.size, lv.toPlace.toSet().size)
            assertTrue(lv.shown.none { it in lv.toPlace })
            for (q in lv.questions) { assertEquals(3, q.choices.toSet().size); assertTrue(q.answer in q.choices) }
            assertEquals("level $n questions are distinct", lv.questions.size, lv.questions.map { it.answer }.toSet().size)
            val m = Mission(lv); solve(m)
            assertEquals(Phase.DONE, m.phase); assertEquals(3, m.stars)
        }
    }

    @Test fun wrongOrbitBouncesAndCounts() {
        val m = Mission(Levels.level(8))
        val p = m.tray.first()
        assertEquals(Result.WRONG, m.place(p, (p.orbit + 1) % 8))
        assertTrue(p in m.tray); assertEquals(1, m.mistakes)
        assertEquals(Result.IGNORED, m.answer(Planet.EARTH))       // no questions while placing
        solve(m); assertEquals(2, m.stars)
    }

    @Test fun lastPlanetOpensTheQuizThenAnswersFinish() {
        val m = Mission(Levels.level(12))
        val results = m.level.toPlace.map { m.place(it, it.orbit) }
        assertEquals(Result.PHASE_DONE, results.last()); assertTrue(results.dropLast(1).all { it == Result.RIGHT })
        assertEquals(Phase.QUIZ, m.phase)
        val q = m.current!!; val wrong = q.choices.first { it != q.answer }
        assertEquals(Result.WRONG, m.answer(wrong)); assertEquals(Result.RIGHT, m.answer(q.answer))
        assertEquals(Result.ALL_DONE, m.answer(m.current!!.answer))
        assertEquals(2, m.stars)
    }

    @Test fun earlyLevelsHaveNoQuizAndLaterOnesHaveAllPlanets() {
        val m = Mission(Levels.level(2))
        val res = m.level.toPlace.map { m.place(it, it.orbit) }
        assertEquals(Result.ALL_DONE, res.last())
        assertEquals(8, Levels.level(25).toPlace.size); assertTrue(Levels.level(25).shown.isEmpty())
        assertEquals(Levels.level(7).toPlace.map { it.name }, Levels.level(7).toPlace.map { it.name })
    }
}
