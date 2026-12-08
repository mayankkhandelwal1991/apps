package com.mayank.sweetcandysort

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BeltTest {
    /** A perfect player: puts each candy in its jar once it is half way along the belt. */
    private fun perfect(b: Belt, maxS: Float = 600f): Float {
        var t = 0f
        while (!b.finished && t < maxS) {
            b.step(1 / 30f); t += 1 / 30f
            b.candies.firstOrNull { c -> c.x > .5f && (c.color == Candies.RAINBOW || b.filled[b.jarOf(c.color)] < b.level.perJar) }?.let { c ->
                val jar = if (c.color == Candies.RAINBOW) b.filled.indices.first { b.filled[it] < b.level.perJar } else b.jarOf(c.color)
                assertEquals(Belt.Drop.OK, b.drop(c.id, jar))
            }
        }
        return t
    }

    @Test fun everyLevelCanBeFinishedPerfectlyInReasonableTime() {
        for (n in 1..Levels.COUNT) {
            val b = Belt(Levels.level(n), n)
            val t = perfect(b)
            assertTrue("level $n finished", b.finished)
            assertEquals("level $n slips", 0, b.slips); assertEquals(3, b.stars)
            assertTrue("level $n took $t s", t in 8f..150f)
        }
    }

    @Test fun levelsGrowSlowly() {
        val a = Levels.level(1); val z = Levels.level(30)
        assertEquals(2, a.jars.size); assertEquals(4, z.jars.size); assertEquals(3, a.perJar); assertEquals(7, z.perJar)
        assertTrue(z.speed > a.speed); assertTrue(z.spawnEvery < a.spawnEvery)
        for (n in 1..Levels.COUNT) { val l = Levels.level(n); assertEquals("distinct jars", l.jars.size, l.jars.toSet().size) }
        assertEquals(0f, Levels.level(9).rainbow); assertTrue(Levels.level(10).rainbow > 0f)
        assertEquals(Levels.level(Levels.DAILY, 99), Levels.level(Levels.DAILY, 99))
    }

    @Test fun onlyNeededColoursAreSpawned() {
        val b = Belt(Levels.level(3), 7)
        repeat(3000) { b.step(1 / 30f); assertTrue(b.candies.all { it.color in b.level.jars }) }
        for (color in b.level.jars) assertTrue(b.candies.count { it.color == color } <= b.level.perJar)
    }

    @Test fun missedCandiesComeBackAndCountAsSlips() {
        val b = Belt(Levels.level(1), 3)
        var t = 0f
        while (b.misses < 2 && t < 120f) { b.step(1 / 30f); t += 1 / 30f }
        assertEquals(2, b.misses)
        perfect(b); assertTrue(b.finished); assertEquals(2, b.stars)
    }

    @Test fun wrongJarBouncesBackFullJarDoesNotCount() {
        val l = Level(listOf(0, 1), 1, .1f, 1f, 0f)
        val b = Belt(l, 1)
        while (b.candies.isEmpty()) b.step(.1f)
        val c = b.candies[0]; val right = b.jarOf(c.color); val wrong = 1 - right
        b.hold(c.id); assertEquals(Belt.Drop.WRONG, b.drop(c.id, wrong)); assertEquals(1, b.wrongs)
        assertTrue("candy back on the belt", b.find(c.id) != null && !c.held)
        assertEquals(Belt.Drop.OK, b.drop(c.id, right))
        while (b.candies.none { it.color == c.color } && b.candies.size < 1) b.step(.1f)
        assertEquals(1, b.filled[right])
    }

    @Test fun heldCandyStopsAndRainbowFitsAnyJar() {
        val b = Belt(Level(listOf(2, 4), 2, .2f, .5f, 1f), 1)
        while (b.candies.isEmpty()) b.step(.1f)
        val c = b.candies[0]; assertEquals(Candies.RAINBOW, c.color)
        b.hold(c.id); val x = c.x; repeat(20) { b.step(.1f) }; assertEquals(x, c.x, 0f)
        assertEquals(Belt.Drop.OK, b.drop(c.id, 1)); assertEquals(1, b.filled[1])
    }

    @Test fun stars() { assertEquals(3, Levels.stars(0)); assertEquals(2, Levels.stars(3)); assertEquals(1, Levels.stars(4)) }
}
