package com.mayank.fishingfun

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PondTest {
    private fun solve(p: Pond) {
        var k = 0
        while (!p.done && k++ < 100) { val f = p.fish.first { p.wantIndex(it) != null }; assertEquals(Catch.GOOD, p.catch(f.id)) }
    }

    @Test fun everyLevelCanBeFinishedPerfectly() {
        for (n in 0..Levels.COUNT) {
            val p = Pond(Levels.level(n, 4)); solve(p)
            assertTrue("level $n", p.done); assertEquals(3, p.stars)
        }
    }

    @Test fun thereIsAlwaysAWantedFishToCatch() {
        for (n in 1..Levels.COUNT) {
            val p = Pond(Levels.level(n)); var k = 0
            while (!p.done && k++ < 100) {
                for (i in p.level.wants.indices) if (p.left(i) > 0) assertTrue("level $n want $i", p.fish.count { p.level.wants[i].matches(it) } >= 1)
                p.catch(p.fish.first { p.wantIndex(it) != null }.id)
            }
            assertTrue(p.fish.map { it.id }.toSet().size == p.fish.size)
        }
    }

    @Test fun wrongFishAndBootsAreMistakes() {
        val p = Pond(Levels.level(8))
        val boot = p.fish.firstOrNull { it.boot }; assertNotNull(boot)
        assertEquals(Catch.BOOT, p.catch(boot!!.id)); assertEquals(1, p.mistakes)
        val other = p.fish.firstOrNull { !it.boot && p.wantIndex(it) == null }
        if (other != null) { assertEquals(Catch.NOT_NEEDED, p.catch(other.id)); assertTrue(p.fish.contains(other)) }
        assertEquals(Catch.NONE, p.catch(-5))
        solve(p); assertTrue(p.done); assertTrue(p.stars < 3)
    }

    @Test fun ordersGetHarder() {
        val a = Levels.level(1); val b = Levels.level(15); val c = Levels.level(25)
        assertEquals(1, a.wants.size); assertFalse(a.boots)
        assertTrue(b.wants.any { it.pattern != null }); assertTrue(c.wants.all { it.big != null && it.color != null })
        assertEquals("2 big red fish", Want(0, null, true, 2).words()); assertEquals("1 striped fish", Want(null, Pattern.STRIPES, null, 1).words())
    }

    @Test fun fishStartSpreadOutInTheirLanes() {
        for (n in 1..Levels.COUNT) {
            val p = Pond(Levels.level(n))
            for (a in p.fish) for (b in p.fish) if (a.id < b.id && a.lane == b.lane) {
                val d = kotlin.math.abs(a.phase - b.phase); assertTrue("level $n fish ${a.id}/${b.id}", minOf(d, 1 - d) > .15f)
            }
        }
    }

    @Test fun fishWrapAround() {
        val f = Fish(0, 0, Pattern.PLAIN, false, 0, .5f, .9f, 1)
        assertEquals(.4f, f.x(1f), 1e-4f); assertTrue(f.copy(dir = -1, phase = .1f).x(1f) in 0f..1f)
    }
}
