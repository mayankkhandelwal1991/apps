package com.mayank.animalrescuepuzzle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {
    /** Taps every road tile of the built path the fewest times; returns the puzzle. */
    private fun solveByTaps(l: Level): Puzzle {
        val p = Puzzle(l)
        for (i in l.path) {
            val straight = l.solved[i] == (Dir.N or Dir.S) || l.solved[i] == (Dir.E or Dir.W)
            val need = if (straight) (2 - p.turns[i] % 2) % 2 else (4 - p.turns[i]) % 4
            repeat(need) { p.tap(i) }
        }
        return p
    }

    private val all = (1..Levels.COUNT).map { Levels.level(it) } + (20_000L..20_060L).map { Levels.daily(it) }

    @Test fun everyLevelStartsUnsolvedAndIsSolvedByTurningTheRoad() {
        for (l in all) {
            assertFalse("level ${l.number} starts solved", Puzzle(l).solved)
            val p = solveByTaps(l)
            assertTrue("level ${l.number} solvable", p.solved)
            assertEquals(Puzzle(l).minTaps, p.taps)
        }
    }

    @Test fun routeWalksFromAnimalToHomeOverNeighbours() {
        for (l in all) {
            val route = solveByTaps(l).route()
            assertEquals(l.startRow * l.w, route.first())
            assertEquals(l.goalRow * l.w + l.w - 1, route.last())
            for ((a, b) in route.zipWithNext()) assertTrue("neighbours", (a / l.w == b / l.w && kotlin.math.abs(a - b) == 1) || kotlin.math.abs(a - b) == l.w)
        }
    }

    @Test fun levelsAreTheSameEveryTimeAndGrow() {
        assertTrue(Levels.level(7).solved.contentEquals(Levels.level(7).solved))
        assertEquals(3 to 4, Levels.size(1)); assertEquals(6 to 7, Levels.size(60))
        for (l in all) assertTrue("road winds a little", l.path.size >= l.w + l.h / 2)
    }

    @Test fun rocksCannotTurnAndTapsCount() {
        val l = Levels.level(30); val p = Puzzle(l)
        val rock = l.solved.indexOfFirst { it == 0 }
        if (rock >= 0) { p.tap(rock); assertEquals(0, p.taps) }
        val road = l.path.first(); val before = p.mask(road); repeat(4) { p.tap(road) }
        assertEquals(before, p.mask(road)); assertEquals(4, p.taps)
    }

    @Test fun rotation() {
        assertEquals(Dir.E or Dir.S, Dir.rotate(Dir.N or Dir.E, 1))
        assertEquals(Dir.N or Dir.W, Dir.rotate(Dir.N or Dir.E, 3))
        assertEquals(15, Dir.rotate(15, 1))
    }

    @Test fun stars() { assertEquals(3, Levels.stars(7, 5)); assertEquals(2, Levels.stars(14, 5)); assertEquals(1, Levels.stars(15, 5)) }
}
