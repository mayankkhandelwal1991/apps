package com.mayank.abctracing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TraceTest {
    private fun traceAll(t: Tracer) {
        while (!t.done) {
            val cps = t.checkpoints[t.stroke]
            assertTrue("${t.glyph.char} start", t.down(cps.first()))
            for (p in cps.drop(1)) { t.move(p); if (t.done || t.index == 0) break }
            t.up()
        }
    }

    @Test fun everyGlyphFitsTheBoxAndIsTraceable() {
        assertEquals(62, Alphabet.COUNT)
        val chars = mutableSetOf<Char>()
        for (n in 1..Alphabet.COUNT) {
            val g = Alphabet.glyph(n); chars += g.char
            assertTrue(g.char.toString(), g.strokes.isNotEmpty())
            for (s in g.strokes) for (p in s) assertTrue("${g.char} $p", p.x in -.01f..1.01f && p.y in -.01f..1.01f)
            val t = Tracer(g); traceAll(t)
            assertTrue(g.char.toString(), t.done); assertEquals(0, t.slips); assertEquals(3, t.stars)
        }
        assertEquals(62, chars.size)
        assertEquals('A', Alphabet.glyph(1).char); assertEquals('z', Alphabet.glyph(52).char); assertEquals('9', Alphabet.glyph(62).char)
    }

    @Test fun mustStartAtTheStartDot() {
        val t = Tracer(Alphabet.glyph(20))               // T: top bar left to right
        assertFalse(t.down(P(.85f, .05f)))                // the wrong end
        assertEquals(Tracer.Event.NONE, t.move(P(.5f, .05f)))
        assertTrue(t.down(P(.16f, .06f)))
    }

    @Test fun jumpingAheadOrWanderingDoesNotCount() {
        val t = Tracer(Alphabet.glyph(12))               // L
        assertTrue(t.down(P(.25f, .05f)))
        assertEquals(Tracer.Event.NONE, t.move(P(.25f, .9f)).let { if (it == Tracer.Event.OFF) Tracer.Event.NONE else it })
        assertEquals(0, t.index)
        assertTrue(t.down(P(.25f, .05f)))
        assertEquals(Tracer.Event.OFF, t.move(P(.9f, .3f)))
        assertTrue(t.slips >= 1); assertFalse(t.done)
    }

    @Test fun slipsLowerTheStars() {
        val t = Tracer(Alphabet.glyph(15))               // O, one stroke
        repeat(3) { t.down(t.start!!); t.move(P(.95f, .95f)) }
        traceAll(t)
        assertTrue(t.done); assertEquals(1, t.stars)
    }

    @Test fun liftingHalfwayCanResumeOrRestart() {
        val t = Tracer(Alphabet.glyph(20)); val cps = t.checkpoints[0]
        t.down(cps[0]); for (p in cps.subList(1, cps.size / 2)) t.move(p); t.up()
        val half = t.index; assertTrue(half > 2)
        assertTrue(t.down(cps[half])); assertEquals(half, t.index); t.up()
        assertTrue(t.down(cps[0])); assertEquals(0, t.index)
    }

    @Test fun dailyIsAValidLevel() { for (d in 0L..200L) assertTrue(Alphabet.daily(d) in 1..Alphabet.COUNT) }
}
