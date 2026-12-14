package com.mk.balloonCrush

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class GameTest {
    private fun Game.run(seconds: Float) { repeat((seconds * 60).toInt()) { step(1 / 60f) } }

    @Test fun missedBalloonEndsTheRound() {
        for (t in Theme.entries.take(3)) {
            val g = Game(t, 606f, rnd = Random(1))
            g.run(3f); assertFalse(g.over); assertTrue(g.balloons.isNotEmpty())
            g.run(8f); assertTrue("$t", g.over)
        }
    }

    @Test fun poppingScoresAndKeepsPlaying() {
        val g = Game(Theme.EASY, 606f, rnd = Random(2))
        repeat(120 * 60) {
            g.step(1 / 60f)
            g.balloons.firstOrNull { it.popped < 0 && it.y < 900 }?.let { assertTrue(g.tap(it.x, it.y)) }
        }
        assertFalse(g.over)
        assertTrue(g.score > 60)
        assertTrue(g.wave < Theme.EASY.wave && g.rise < Theme.EASY.rise)
        assertFalse(g.tap(-500f, -500f))
    }

    @Test fun speedsNeverPassTheLimits() {
        val g = Game(Theme.HARD, 606f, rnd = Random(3))
        repeat(1200 * 60) {
            g.step(1 / 60f)
            g.balloons.filter { it.popped < 0 && it.y < 1100 }.forEach { g.tap(it.x, it.y) }
        }
        assertEquals(MIN_WAVE, g.wave, 0.001f); assertEquals(MIN_RISE, g.rise, 0.001f)
    }

    @Test fun colourThemeRules() {
        // Other colours may escape; only a missed target ends it.
        val g = Game(Theme.COLOR, 606f, Hue.RED, Random(4))
        repeat(60 * 60) {
            g.step(1 / 60f)
            g.balloons.filter { it.popped < 0 && it.hue == Hue.RED && it.y < 900 }.forEach { g.tap(it.x, it.y) }
        }
        assertFalse(g.over); assertTrue(g.score > 20)
        // Tapping a wrong colour ends it without a point.
        val before = g.score
        while (g.balloons.none { it.popped < 0 && it.hue != Hue.RED && it.y < 900 }) g.step(1 / 60f)
        val wrong = g.balloons.first { it.popped < 0 && it.hue != Hue.RED && it.y < 900 }
        g.balloons.removeAll { it !== wrong }
        g.tap(wrong.x, wrong.y)
        assertTrue(g.over); assertEquals(before, g.score)
    }

    @Test fun balloonsFitTheirLanes() {
        for (w in listOf(540f, 606f, 720f, 960f, 2048f)) for (t in Theme.entries) {
            val g = Game(t, w)
            assertTrue(g.scale * BALLOON_W <= w / t.lanes + 0.1f)
        }
    }

    @Test fun oneMoreTryKeepsTheScoreOnlyOnce() {
        val g = Game(Theme.EASY, 720f, rnd = kotlin.random.Random(3))
        while (!g.over) g.step(1 / 60f)
        val score = g.score
        g.revive()
        assertFalse(g.over); assertEquals(score, g.score)
        assertTrue(g.balloons.none { it.popped < 0 })
        while (!g.over) g.step(1 / 60f)
        g.revive()
        assertTrue(g.over) // only one extra try per round
    }
}
