package com.mayank.bubblepopfriends

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {
    /** Angles the bot (and the on-phone test) tries: 120 directions across the allowed arc. */
    private val angles = (0 until 120).map { Geo.clampAngle((-Math.PI + 0.17 + it * (Math.PI - 0.34) / 119).toFloat()) }

    private fun score(s: Shot) = s.freed * 1000 + s.dropped.size * 3 + s.popped.size

    /** Greedy bot: best angle for the current bubble or (after a swap) the next one. Returns shots used or null. */
    private fun bot(level: Level, round: Int = 0): Int? {
        val g = Game(level, round)
        while (g.shotsLeft > 0) {
            val a = angles.maxBy { score(g.grid.shoot(g.current, it)) }
            val b = angles.maxBy { score(g.grid.shoot(g.upcoming, it)) }
            if (score(g.grid.shoot(g.upcoming, b)) > score(g.grid.shoot(g.current, a))) { g.swap(); g.shoot(b) } else g.shoot(a)
            if (g.won) return level.shots - g.shotsLeft
        }
        return null
    }

    @Test fun everyLevelCanBeWonByASimplePlayer() {
        val report = StringBuilder(); var lost = 0
        for (n in 1..Levels.COUNT) { val l = Levels.level(n); val u = bot(l); if (u == null) lost++; report.append("L$n shots=${l.shots} bot=${u ?: "LOST"}  ") }
        println(report)
        assertEquals(report.toString(), 0, lost)
    }

    @Test fun calibrate() {
        if (System.getenv("CALIBRATE") == null) return
        val out = (1..Levels.COUNT).map { n -> val l = Levels.level(n).copy(shots = 200); ((0 until 5).maxOf { bot(l, it) ?: 200 } * 2 + 4).coerceIn(15, 45) }
        println("SHOTS=" + out.joinToString(", "))
    }

    @Test fun dailyCanBeWon() { for (d in 20_000L..20_020L) assertNotNull("day $d", bot(Levels.daily(d))) }

    @Test fun threeOfAColourPopAndLooseBubblesDrop() {
        val cells = arrayOfNulls<Bubble>(Geo.ROWS * Geo.COLS)
        cells[Geo.idx(0, 4)] = Bubble(0); cells[Geo.idx(1, 3)] = Bubble(0)      // hanging pair of red
        cells[Geo.idx(2, 3)] = Bubble(1, friend = true)                           // blue friend hanging under the reds
        cells[Geo.idx(0, 0)] = Bubble(2)
        val g = Grid(cells)
        // Shoot red straight up at the reds: it lands next to them, pops 3, the friend below falls and is freed.
        val hit = (0 until 400).map { Geo.clampAngle((-Math.PI + 0.17 + it * (Math.PI - 0.34) / 399).toFloat()) }
            .map { g.shoot(Bubble(0), it) }.firstOrNull { it.popped.size >= 3 }
        assertNotNull("some angle pops the reds", hit)
        assertEquals(1, hit!!.freed)
        assertEquals(0, hit.board.friends)
        assertTrue(hit.board.at(0, 0) != null)
    }

    @Test fun shotsAlwaysLandOnTheGridAndBounceOffWalls() {
        val g = Game(Levels.level(20))
        for (a in angles) {
            val s = g.grid.shoot(g.current, a)
            assertTrue(s.landed >= 0)
            assertTrue(s.path.all { it.x in 0.49f..(Geo.COLS - 0.49f) })
        }
        assertTrue("a shallow shot bounces", g.grid.trace(Geo.clampAngle(-2.9f)).first.size > 2)
    }

    @Test fun nextBubbleIsAlwaysAColourOnTheBoard() {
        val g = Game(Levels.level(40))
        repeat(15) { assertTrue(g.current.color in g.grid.colors() || g.grid.isEmpty()); g.shoot(angles[it * 7]) ; if (g.won) return }
    }

    /** The on-phone "out of shots" test relies on worst-angle play (stable angles only, as on the phone) losing level 1. */
    @Test fun worstPlayLosesLevelOne() {
        val g = Game(Levels.level(1))
        fun stable(a: Float) = listOf(-0.01f, 0.01f).all { g.grid.shoot(g.current, a + it).landed == g.grid.shoot(g.current, a).landed }
        while (g.shotsLeft > 0 && !g.won) g.shoot(angles.filter { stable(it) }.minBy { score(g.grid.shoot(g.current, it)) })
        assertTrue("worst play should not free every friend", !g.won)
    }

    @Test fun stars() { assertEquals(3, Levels.stars(6, 20)); assertEquals(2, Levels.stars(2, 20)); assertEquals(1, Levels.stars(1, 20)) }
}
