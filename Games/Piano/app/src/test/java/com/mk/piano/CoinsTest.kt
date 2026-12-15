package com.mk.piano

import org.junit.Assert.*
import org.junit.Test

class CoinsTest {
    @Test fun buyingTakesThePriceOnce() {
        val w = Wallet().earn(50).buy(KeyColors.ROSE)
        assertEquals(10, w.coins); assertTrue(KeyColors.ROSE in w.owned)
        assertEquals(w, w.earn(90).buy(KeyColors.ROSE).copy(coins = 10))
        assertEquals(100, w.earn(90).buy(KeyColors.ROSE).coins)
    }

    @Test fun tooFewCoinsBuysNothing() {
        val w = Wallet(39)
        assertEquals(w, w.buy(KeyColors.ROSE))
    }

    @Test fun songsAloneCanEarnEveryColour() {
        val songs = KeyColors.entries.sumOf { it.price } / (3f * COINS_PER_STAR)
        assertTrue("$songs songs", songs <= 30)
    }

    @Test fun videosAreLimitedEachDay() {
        var v = Watched()
        repeat(VIDEOS_A_DAY) { assertTrue(v.left(7) > 0); v = v.plusOne(7) }
        assertEquals(0, v.left(7)); assertEquals(VIDEOS_A_DAY, v.left(8))
        assertEquals(1, v.plusOne(8).count)
    }
}
