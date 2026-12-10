package com.mayank.harborhop

import org.junit.Assert.*
import org.junit.Test

class HarborTest {
    @Test fun everyLevelCanBeWonWithThreeStars() {
        for (n in 0..Harbor.COUNT) { val h = Harbor(n, 9); for (l in h.solution) { h.settle(); if (h.won) break; assertTrue("$n", h.send(l)) }; h.settle(); assertTrue("$n", h.won); assertEquals("$n", 3, h.stars) }
    }
    @Test fun seatsMatchAnimals() { for (n in 1..Harbor.COUNT) { val h = Harbor(n); val seats = h.lanes.flatten().groupingBy { it.kind }.eachCount(); for ((k, c) in h.line.groupingBy { it }.eachCount()) assertEquals(seats[k]!! * 3, c) } }
    @Test fun carelessSendingLosesLaterLevels() {
        val lost = (100..300).count { n -> val h = Harbor(n); val r = kotlin.random.Random(n); while (!h.won && !h.lost) { h.settle(); if (h.won || h.lost) break; h.send(h.lanes.indices.filter { h.lanes[it].isNotEmpty() }.random(r)) }; h.lost }
        println("careless lost $lost of 201"); assertTrue(lost > 100)
    }
    /** Digs for the boat the first animal needs, taking the lane whose buried boats are wanted soonest. */
    @Test fun aSensiblePlayerWinsMostLevels() {
        val lost = (1..300).filter { n -> val h = Harbor(n); while (!h.won && !h.lost) { h.settle(); if (h.won || h.lost) break
            val need = h.line.first(); val l = h.lanes.indices.filter { h.lanes[it].any { b -> b.kind == need } }.minByOrNull { i -> val d = h.lanes[i].indexOfFirst { it.kind == need }; d * 100 + h.lanes[i].take(d).sumOf { b -> h.line.indexOf(b.kind).coerceIn(0, 12) } }!!; h.send(l) }; !h.won }
        println("sensible lost ${lost.size}: $lost"); assertTrue(lost.size <= 90)
    }
    @Test fun levelsGrow() { assertTrue(Harbor(300).line.size > Harbor(1).line.size * 5) }
}
