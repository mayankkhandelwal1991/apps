package com.mayank.macaronstacks

import org.junit.Assert.*
import org.junit.Test

class TableTest {
    private fun bot(t: Table): Boolean { while (!t.won && !t.lost && t.placed < 500) { val (i, c) = t.bestMove(); assertTrue(t.play(i, c)) }; return t.won }
    @Test fun aSensiblePlayerWinsAlmostEveryLevel() {
        val stars = IntArray(4); val lost = (0..Table.COUNT).filterNot { val t = Table(it, 6); bot(t).also { stars[t.stars]++ } }
        println("lost ${lost.size}: $lost stars ${stars.toList()}"); assertTrue("lost $lost", lost.size <= Table.COUNT / 12)
    }
    @Test fun sameTopsSlideTogetherAndTenAreBoxed() {
        val t = Table(1); t.plates.forEach { it.clear() }; val b = t.near(0).first(); t.plates[b] += List(7) { 1 }; t.tray[0] = listOf(2, 1, 1, 1)
        assertTrue(t.play(0, 0)); assertEquals(10, t.boxed); assertEquals(listOf(2), t.plates[0].toList()); assertTrue(t.plates[b].isEmpty())
    }
    @Test fun takenAndShutPlacesRefuse() {
        val t = Table(7); assertEquals(2, t.shut.size); assertFalse(t.place(0, t.shut.first())); val c = t.plates.indices.first { t.plates[it].isNotEmpty() }; assertFalse(t.place(0, c))
    }
    @Test fun neighboursAgree() { for (n in listOf(1, 100, 240)) { val t = Table(n); for (a in t.plates.indices) if (a !in t.shut) for (b in t.near(a)) assertTrue(a in t.near(b)) } }
}
