package com.mayank.towerstack

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TowerTest {
    @Test fun perfectDropsBuildTheWholeTower() {
        for (n in 0..Levels.COUNT) {
            val t = Tower(Levels.level(n))
            while (!t.done) assertEquals(Drop.PERFECT, t.drop(t.top.cx).first)
            assertEquals(t.level.target, t.height); assertEquals(3, t.stars); assertEquals(t.level.baseW, t.top.w, 1e-5f)
        }
    }

    @Test fun offCentreDropsAreTrimmedAndTheCutFallsOutside() {
        val t = Tower(Levels.level(5)); val w = t.top.w
        val (r, cut) = t.drop(t.top.cx + .1f)
        assertEquals(Drop.TRIM, r); assertNotNull(cut)
        assertEquals(w - .1f, t.top.w, 1e-5f); assertEquals(.1f, cut!!.w, 1e-5f)
        assertTrue(cut.cx - cut.w / 2 >= t.blocks[0].cx + t.blocks[0].w / 2 - 1e-5f)
        val (r2, cut2) = t.drop(t.top.cx - .05f); assertEquals(Drop.TRIM, r2); assertTrue(cut2!!.cx < t.top.cx)
    }

    @Test fun missingTheTowerCostsAStarButNothingElse() {
        val t = Tower(Levels.level(3)); val h = t.height
        val (r, fell) = t.drop(t.top.cx + t.top.w); assertEquals(Drop.MISS, r); assertNotNull(fell)
        assertEquals(h, t.height); assertEquals(1, t.misses); assertEquals(2, t.stars)
        assertEquals(Drop.PERFECT, t.drop(t.top.cx).first); assertNull(t.drop(t.top.cx).second)
    }

    @Test fun swingStaysOnScreenAndAlternatesSides() {
        for (n in listOf(1, 15, 30)) {
            val t = Tower(Levels.level(n))
            for (ms in 0L..6_000L step 37) assertTrue(t.swingX(ms) - t.nextW / 2 > -.05f && t.swingX(ms) + t.nextW / 2 < 1.05f)
            val a = t.swingX(0); assertTrue("starts at an edge", kotlin.math.abs(a - t.top.cx) > Tower.PERFECT * t.top.w)
            t.drop(t.top.cx); val b = t.swingX(0); assertTrue(a != b)
        }
    }

    @Test fun harderLater() {
        val a = Levels.level(1); val b = Levels.level(30)
        assertTrue(a.target < b.target); assertTrue(a.baseW > b.baseW); assertTrue(a.swingMs > b.swingMs)
    }
}
