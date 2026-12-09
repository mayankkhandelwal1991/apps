package com.mayank.littlegarden

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GardenTest {
    /** Plays a level perfectly: plant what is wanted, give each plant what it needs, pick it. */
    private fun solve(g: Garden): Int {
        var moves = 0
        while (!g.done && moves < 500) {
            for ((i, p) in g.plots.withIndex()) {
                moves++
                when {
                    p.crop == null -> g.level.order.keys.firstOrNull { c -> g.wanted(c) - g.plots.count { it.crop == c } > 0 }?.let { assertEquals(Result.PLANTED, g.use(Tool.Seed(it), i)) }
                    p.ripe -> assertEquals(Result.PICKED, g.use(Tool.Hand, i))
                    else -> assertTrue(g.use(g.toolFor(p.need!!), i) in setOf(Result.GREW, Result.RIPE))
                }
            }
        }
        return moves
    }

    @Test fun everyLevelCanBeFinishedWithoutMistakes() {
        for (n in 0..Levels.COUNT) {
            val g = Garden(Levels.level(n, 5)); solve(g)
            assertTrue("level $n", g.done); assertEquals(0, g.mistakes); assertEquals(3, g.stars)
            for (c in g.level.order.keys) assertTrue(c in g.level.crops)
        }
    }

    @Test fun levelsGrow() {
        val a = Levels.level(1); val b = Levels.level(Levels.COUNT)
        assertEquals(3, a.plots); assertEquals(6, b.plots); assertFalse(a.bugs); assertTrue(b.bugs); assertFalse(a.readThePlant); assertTrue(b.readThePlant)
        assertTrue(a.order.values.sum() < b.order.values.sum())
    }

    @Test fun aSeedGrowsInFourStepsAndWrongToolsAreMistakes() {
        val g = Garden(Levels.level(10)); val c = g.level.order.keys.first()
        assertEquals(Result.NOTHING, g.use(Tool.Water, 0)); assertEquals(0, g.mistakes)
        g.use(Tool.Seed(c), 0); assertEquals(Need.WATER, g.plots[0].need)
        assertEquals(Result.NOTHING, g.use(Tool.Seed(c), 0))
        assertEquals(Result.WRONG, g.use(Tool.Sun, 0)); assertEquals(1, g.mistakes)
        repeat(3) { assertEquals(Result.GREW, g.use(g.toolFor(g.plots[0].need!!), 0)) }
        assertEquals(Result.RIPE, g.use(g.toolFor(g.plots[0].need!!), 0)); assertNull(g.plots[0].need)
        assertEquals(Result.WRONG, g.use(Tool.Water, 0))
        assertEquals(Result.PICKED, g.use(Tool.Hand, 0)); assertEquals(1, g.basket[c]); assertNull(g.plots[0].crop)
        assertEquals(2, g.stars)
    }

    @Test fun needsNeverRepeatAndBugsOnlyWhenAllowed() {
        for (n in listOf(1, 5, 6, 20)) {
            val g = Garden(Levels.level(n)); val seen = mutableListOf<Need>()
            g.use(Tool.Seed(Crop.CARROT), 0)
            while (!g.plots[0].ripe) { val nd = g.plots[0].need!!; if (seen.isNotEmpty()) assertTrue(seen.last() != nd); seen += nd; g.use(g.toolFor(nd), 0) }
            if (!g.level.bugs) assertFalse(Need.BUG in seen)
        }
    }
}
