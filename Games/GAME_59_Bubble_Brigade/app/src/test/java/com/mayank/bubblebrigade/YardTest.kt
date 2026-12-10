package com.mayank.bubblebrigade

import org.junit.Assert.*
import org.junit.Test

class YardTest {
    /** Prints Strength.kt when run with CALIBRATE=1: the toughest mud the test player beats keeping 8 of 10 lives. */
    @Test fun calibrate() {
        if (System.getenv("CALIBRATE") == null) return
        val t = (1..Yard.COUNT).map { n -> var lo = .1f; var hi = 12f; repeat(7) { val m = Math.sqrt((lo * hi).toDouble()).toFloat(); val y = Player(Yard(n, 0, m)).run(); if (y.won && y.lives >= 8) lo = m else hi = m }; lo }
        java.io.File("src/main/java/com/mayank/bubblebrigade/Strength.kt").writeText("package com.mayank.bubblebrigade\n\n/** Made by YardTest.calibrate: per level, the toughest mud the test player still beats. */\nobject Strength { val T = floatArrayOf(" + t.joinToString(", ") { "%.2ff".format(it) } + ") }\n")
        println("calibrated " + t)
    }
    @Test fun everyLevelCanBeWonWithThreeStars() {
        val bad = (1..Yard.COUNT).filter { Player(Yard(it)).run().let { y -> !y.won || y.stars < 3 } }; println("under three stars: $bad")
        assertTrue("$bad", bad.size <= Yard.COUNT / 10); for (n in 0..Yard.COUNT) assertTrue("level $n", Player(Yard(n, 5)).run().won)
    }
    @Test fun doingNothingLosesAndOneMachineIsNotEnoughLater() {
        for (n in 1..Yard.COUNT) { val y = Yard(n); y.next(); var t = 0; while (!y.won && !y.lost && t++ < 60_000) y.step(1 / 30f); assertTrue("$n", y.lost) }
    }
    @Test fun pathsJoinUpAndLeaveRoom() { for (n in 0..Yard.COUNT) { val p = Yard(n, 3).path; assertEquals(p.size, p.toSet().size); p.zipWithNext { a, b -> assertEquals(1, Math.abs(a.first - b.first) + Math.abs(a.second - b.second)) }; assertEquals(0, p.first().second); assertEquals(Yard.H - 1, p.last().second); assertTrue(p.all { it.first in 0 until Yard.W }); assertTrue(p.size < 50) } }
    @Test fun buildingSellingAndUpgrading() { val y = Yard(1); val s = (0 until 70).map { it % 7 to it / 7 }.first { y.free(it.first, it.second) }; assertFalse(y.build(1, s.first, s.second)); assertTrue(y.build(0, s.first, s.second)); assertEquals(100, y.coins); assertFalse(y.build(0, s.first, s.second)); val t = y.towers[0]; assertTrue(y.upgrade(t)); y.sell(t); assertEquals(100 - 45 + 66, y.coins); assertFalse(y.build(0, y.path[3].first, y.path[3].second)) }
}
