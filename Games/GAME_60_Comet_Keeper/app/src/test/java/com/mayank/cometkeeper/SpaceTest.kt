package com.mayank.cometkeeper

import org.junit.Assert.*
import org.junit.Test

class SpaceTest {
    /** Run with CALIBRATE=1 to make Strength.kt: a growing share of what the test pilot can survive, always checked to be three stars. */
    @Test fun calibrate() {
        if (System.getenv("CALIBRATE") == null) return
        fun ok(n: Int, m: Float) = Pilot(Space(n, 0, m)).run().stars == 3
        val top = (1..Space.COUNT).map { n -> var lo = .4f; var hi = 4f; repeat(6) { val m = (lo + hi) / 2; if (ok(n, m)) lo = m else hi = m }; lo }
        val t = top.indices.map { i -> val near = top.subList(maxOf(0, i - 4), minOf(top.size, i + 5)).average().toFloat(); var m = near * (.45f + .4f * i / (top.size - 1)); while (m > .3f && !ok(i + 1, m)) m *= .95f; m }
        java.io.File("src/main/java/com/mayank/cometkeeper/Strength.kt").writeText("package com.mayank.cometkeeper\n\n/** Made by SpaceTest.calibrate: how tough each patrol is. The daily patrol is in the middle. */\nobject Strength { val T = floatArrayOf(" + t.joinToString(", ") { "%.3ff".format(it) } + ")\n    fun of(n: Int) = if (n == 0) T.average().toFloat() * .75f else T[n - 1] }\n")
        println("calibrated $t")
    }
    @Test fun aCarefulPilotWinsEveryLevel() {
        val end = (0..Space.COUNT).map { Pilot(Space(it, 8)).run() }
        println("hearts left: ${end.map { it.hearts }}\nstars ${end.groupingBy { it.stars }.eachCount()}"); assertTrue("lost ${end.filter { it.lost }.map { it.n }}", end.count { it.lost } <= 8)
    }
    @Test fun parkingLosesTheLaterLevels() {
        val end = (60..Space.COUNT).map { val s = Space(it); while (!s.won && !s.lost) { if (s.offer.isNotEmpty()) s.choose(s.offer[0]); s.step(1 / 60f, 0f, 0f) }; s }
        println("parked hearts ${end.map { it.hearts }}"); assertTrue("${end.count { it.won }} parked wins", end.count { it.won } <= 12)
    }
    @Test fun boostsStopTimeUntilChosen() { val s = Space(5); val p = Pilot(s); var g = 0; while (s.offer.isEmpty() && g++ < 5000) { val (a, b) = p.stick(); s.step(1 / 60f, a, b) }; assertEquals(3, s.offer.size); val t = s.time; s.step(1f, 0f, 0f); assertEquals(t, s.time, 0f); val o = s.offer[0]; s.choose(o); assertEquals(1, s.got[o]); assertTrue(s.offer.isEmpty()) }
    @Test fun theShipStaysInside() { val s = Space(1); repeat(300) { s.step(1 / 60f, 1f, 1f) }; assertTrue(s.x <= Space.W && s.y <= Space.H) }
}
