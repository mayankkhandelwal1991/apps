package com.mayank.foodchain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChainTest {
    @Test fun everyLevelHasItsWholeChainAndSpreadOutCards() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 2)
            val beings = lv.cards.map { it.being }
            assertTrue(beings.containsAll(lv.habitat.chain)); assertEquals(beings.size, beings.toSet().size)
            for (c in lv.cards) assertTrue(c.x in .05f..0.95f && c.y in .05f..0.95f)
            for (a in lv.cards) for (b in lv.cards) if (a !== b) assertTrue("level $n cards overlap", kotlin.math.abs(a.x - b.x) > .2f || kotlin.math.abs(a.y - b.y) > .15f)
            val c = Chain(lv)
            for (i in 1 until lv.habitat.chain.size) c.link(lv.habitat.chain[i - 1], lv.habitat.chain[i])
            assertTrue(c.done); assertEquals(3, c.stars)
        }
    }

    @Test fun arrowsMustGrowFromTheEndToTheRightEater() {
        val c = Chain(Levels.level(1))
        val h = c.habitat.chain
        assertEquals(Link.IGNORED, c.link(h[1], h[2]))
        assertEquals(Link.WRONG, c.link(Being.SUN, h[2])); assertEquals(1, c.mistakes)
        assertEquals(Link.RIGHT, c.link(Being.SUN, h[1]))
        assertEquals(Link.RIGHT, c.link(h[1], h[2]))
        assertEquals(Link.DONE, c.link(h[2], h[3])); assertEquals(2, c.stars)
        assertEquals(Link.IGNORED, c.link(h[2], h[3]))
    }

    @Test fun laterLevelsHaveDistractorsAndLongChains() {
        assertEquals(4, Levels.level(1).cards.size)
        assertTrue(Levels.level(27).cards.size >= Levels.level(27).habitat.chain.size + 2)
        assertTrue((21..30).any { Levels.level(it).habitat == Habitat.POND })
        assertEquals(Role.TOP, Habitat.POND.role(Being.EAGLE)); assertEquals(Role.PRODUCER, Habitat.POND.role(Being.WATER_PLANT))
    }
}
