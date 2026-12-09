package com.mayank.recyclehero

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YardTest {
    @Test fun everyLevelHasItemsForItsBinsOnly() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 4)
            assertTrue(lv.items.all { it.bin in lv.bins }); assertTrue(lv.speedMs >= 2_400)
            val y = Yard(lv); while (!y.done) assertEquals(Toss.RIGHT, y.toss(y.item!!.bin)); assertEquals(3, y.stars); assertEquals(lv.items.size, y.best)
        }
        assertEquals(2, Levels.level(1).bins.size); assertEquals(5, Levels.level(30).bins.size)
    }

    @Test fun wrongAndMissedCostStars() {
        val lv = Levels.level(3); val y = Yard(lv)
        val wrongBin = lv.bins.first { it != y.item!!.bin }
        assertEquals(Toss.WRONG, y.toss(wrongBin)); assertEquals(Toss.MISSED, y.toss(null)); assertEquals(0, y.streak)
        while (!y.done) y.toss(y.item!!.bin)
        assertEquals(2, y.stars); assertEquals(Toss.IGNORED, y.toss(null))
    }

    @Test fun everyBinHasItems() { for (b in Bin.entries) assertTrue(Junk.entries.count { it.bin == b } >= 3) }
}
