package com.mk.fourpiconeword

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private val assets = File("src/main/assets")
    private val levels = parseLevels(File(assets, "levels.txt").readText())

    @Test fun everyLevelIsPlayable() {
        assertEquals(203, levels.size)
        assertEquals(levels.size, levels.map { it.answer }.toSet().size)
        for (l in levels) {
            assertEquals(l.answer, 10, l.keys.size)
            val left = l.keys.toMutableList()
            for (c in l.answer) assertTrue("${l.answer} lacks $c", left.remove(c))
            for (n in 1..4) assertTrue(l.image(n), File(assets, l.image(n)).length() > 0)
        }
    }

    @Test fun firstHintLeavesTheAnswerSpellable() {
        for (l in levels) {
            val gone = removedByHint(l)
            assertEquals(l.answer, 4, gone.size)
            assertEquals(gone, removedByHint(l))
            val left = l.keys.filterIndexed { i, _ -> i !in gone }.toMutableList()
            for (c in l.answer) assertTrue("${l.answer} lost $c", left.remove(c))
        }
    }

    @Test fun oldPlayersKeepTheirPlace() {
        for (n in 1..201) assertEquals(n - 1, migratedIndex(levels, n))
        assertEquals("the next level that has pictures", 219, levels[migratedIndex(levels, 202)].oldNumber)
        assertEquals(levels.size, migratedIndex(levels, 260))
    }

    @Test fun startingALevelNeverBlocksOrGoesNegative() {
        assertEquals(5, afterStart(10))
        assertEquals(0, afterStart(5))
        assertEquals(0, afterStart(3))
        assertEquals(0, afterStart(0))
        assertTrue("a solved level still earns", afterStart(WIN_COINS) > 0)
    }

    @Test fun ratingNeverFallsOnAnAdLevel() {
        val asks = (1..203).filter(::asksRating)
        assertEquals(listOf(3, 13, 23), asks.take(3))
        assertTrue(asks.none { it % AD_EVERY == 0 })
    }
}
