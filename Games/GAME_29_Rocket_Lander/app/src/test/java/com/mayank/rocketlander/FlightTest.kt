package com.mayank.rocketlander

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlightTest {
    private fun fly(f: Flight, seconds: Float = 120f, frame: Float = 1 / 60f) {
        var t = 0f
        while (!f.done && t < seconds) { val (th, d) = Autopilot.decide(f); f.thrust = th; f.dir = d; f.step(frame); t += frame }
    }

    @Test fun autopilotDeliversEveryLevelGently() {
        for (n in 0..Levels.COUNT) {
            val f = Flight(Levels.level(n, 9)); fly(f)
            assertTrue("level $n not done", f.done); assertTrue("level $n bumps ${f.bumps}", f.bumps <= 1)
        }
    }

    @Test fun padsAreSeparateAndOnScreen() {
        for (n in 0..Levels.COUNT) {
            val pads = Levels.level(n, 2).pads
            for (p in pads) { assertTrue(p.cx - p.amp - p.w / 2 >= .3f && p.cx + p.amp + p.w / 2 <= W - .3f); assertTrue(p.top in 8f..GROUND - 1f) }
            for (i in pads.indices) for (j in i + 1 until pads.size) assertTrue("level $n", kotlin.math.abs(pads[i].cx - pads[j].cx) >= (pads[i].w + pads[j].w) / 2 + 1f)
        }
    }

    @Test fun fallingFastBouncesGentleLands() {
        val lv = Level(1, listOf(Pad(5f, 12f, 3f)), 0f, 2.6f)
        val fast = Flight(lv); while (fast.flying && fast.bumps == 0) fast.step(1 / 60f)
        assertEquals(1, fast.bumps); assertTrue(fast.vy < 0)
        val slow = Flight(lv); var t = 0f
        while (!slow.done && t < 60f) { slow.thrust = slow.vy > .8f; slow.step(1 / 60f); t += 1 / 60f }
        assertTrue(slow.done); assertEquals(0, slow.bumps); assertEquals(3, slow.stars)
    }

    @Test fun sameHoldsSameFlight() {
        val a = Flight(Levels.level(14)); val b = Flight(Levels.level(14))
        var k = 0
        repeat(600) { a.thrust = it % 50 < 20; b.thrust = a.thrust; a.dir = if (it % 200 < 100) 1 else -1; b.dir = a.dir
            a.step(1 / 60f); b.step(1 / 120f); b.step(1 / 120f); k++ }
        assertEquals(a.x, b.x, 1e-3f); assertEquals(a.y, b.y, 1e-3f)
    }

    @Test fun landedRocketWaitsThenLiftsOff() {
        val lv = Level(1, listOf(Pad(5f, 12f, 3f), Pad(8.5f, 10f, 1.8f)), 0f, 3f)
        val f = Flight(lv); var t = 0f
        while (f.target == 0 && t < 60f) { f.thrust = f.vy > .8f; f.step(1 / 60f); t += 1 / 60f }
        assertEquals(0, f.landedOn); val y = f.y
        f.thrust = false; repeat(60) { f.step(1 / 60f) }; assertEquals(y, f.y, 1e-4f)
        f.thrust = true; assertEquals(Event.LIFTOFF, f.step(1 / 120f)); f.step(1 / 60f); assertTrue(f.flying); assertTrue(f.y < y)
    }
}
