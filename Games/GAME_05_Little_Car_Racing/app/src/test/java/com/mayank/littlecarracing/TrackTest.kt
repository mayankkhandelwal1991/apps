package com.mayank.littlecarracing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackTest {
    private val all = (1..Tracks.COUNT).associateWith { Tracks.track(it) }

    @Test fun tracksAreTheSameEveryTime() {
        for (n in 1..Tracks.COUNT) assertEquals(Tracks.track(n), Tracks.track(n))
        assertTrue(Tracks.track(Tracks.DAILY, 20_000) != Tracks.track(Tracks.DAILY, 20_001))
    }

    @Test fun obstacleRowsAreSpacedAndNeverBlockTheRoad() {
        for ((n, t) in all) {
            val rows = t.items.filter { it.obstacle }.groupBy { it.row }
            assertTrue("level $n has obstacles", rows.isNotEmpty())
            for ((row, its) in rows) assertTrue("level $n row $row leaves a free lane", its.size < Tracks.LANES)
            assertTrue("level $n spacing", rows.keys.sorted().zipWithNext().all { (a, b) -> b - a >= Tracks.GAP })
        }
    }

    @Test fun nothingSitsOnTopOfSomethingElse() {
        for (t in all.values) assertEquals(t.items.size, t.items.map { it.row to it.lane }.toSet().size)
    }

    @Test fun threeStarsArePossibleOnEveryLevel() {
        for ((n, t) in all) {
            val best = Tracks.bestCoins(t)
            assertTrue("level $n has ${t.coins} coins", t.coins >= 15)
            assertEquals("level $n best $best of ${t.coins}", 3, Tracks.stars(best, t.coins))
        }
    }

    @Test fun laterLevelsAreFasterLongerAndBusier() {
        assertTrue(all[30]!!.speed > all[1]!!.speed); assertTrue(all[30]!!.length > all[1]!!.length)
        val obs = { n: Int -> all[n]!!.items.count { it.obstacle }.toFloat() / all[n]!!.length }
        assertTrue((26..30).map(obs).average() > (1..5).map(obs).average())
        assertTrue("puddles start at level 4", (1..3).all { n -> all[n]!!.items.none { it.kind == Kind.PUDDLE } })
    }

    @Test fun aRaceWithNoSteeringStillFinishes() {
        val race = Race(Tracks.track(30)); var t = 0f
        while (!race.finished && t < 200f) { race.step(1 / 60f); t += 1 / 60f }
        assertTrue(race.finished); assertTrue("it took $t s", t < 90f)
        assertTrue(race.stars >= 1)
    }

    @Test fun steeringCollectsCoinsAndBumpsSlowDown() {
        val t = Track(40, 5f, listOf(Item(5, 2, Kind.COIN), Item(6, 2, Kind.COIN), Item(10, 1, Kind.CONE), Item(20, 0, Kind.BOOST)))
        val race = Race(t)
        race.steer(1); race.steer(1); assertEquals(2, race.lane)
        while (race.distance < 7f) race.step(.05f)
        assertEquals(2, race.coins)
        race.moveTo(1); while (race.distance < 10.5f) race.step(.05f)
        assertEquals(1, race.bumps); assertEquals(2.5f, race.speed, .001f)
        race.moveTo(0); while (race.distance < 21f) race.step(.05f)
        assertTrue("boost on", race.speed > 5f)
        assertEquals(3, race.stars)
    }
}
