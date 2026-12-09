package com.mayank.wordbuilder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpellTest {
    @Test fun everyLevelSpellsCleanly() {
        for (n in 0..Levels.COUNT) {
            val s = Spell(Levels.level(n, 6)); var last = Tap.IGNORED
            while (!s.done) last = s.tap(s.next())
            assertEquals(Tap.ALL_DONE, last); assertEquals(3, s.stars)
        }
    }

    @Test fun wordsAndTilesFitTheLevel() {
        for (n in 1..Levels.COUNT) {
            val lv = Levels.level(n); assertEquals(Levels.ROUNDS, lv.words.size); assertEquals(Levels.ROUNDS, lv.words.map { it.text }.toSet().size)
            val s = Spell(lv)
            assertEquals(s.word.text.length + lv.decoys, s.tiles.size)
            assertFalse(s.tiles.joinToString("").startsWith(s.word.text))
            if (n <= 10) assertTrue(lv.words.all { it.text.length == 3 }); if (n > 20) assertTrue(lv.words.all { it.text.length == 4 })
        }
        assertTrue(Words.three.all { it.text.length == 3 } && Words.four.all { it.text.length == 4 })
    }

    @Test fun wrongLetterIsAMistakeAndUsedTilesCannotBeReused() {
        val s = Spell(Levels.level(14))
        val wrong = s.tiles.indices.first { s.tiles[it] != s.word.text[0] }
        assertEquals(Tap.WRONG, s.tap(wrong)); assertEquals(1, s.mistakes); assertEquals(0, s.filled)
        val first = s.next(); assertEquals(Tap.RIGHT, s.tap(first)); assertEquals(Tap.USED, s.tap(first))
        while (!s.done) s.tap(s.next())
        assertEquals(2, s.stars)
    }

    @Test fun doubleLettersUseEitherTile() {
        val lv = Level(1, listOf(Word("BALL", "⚽")), 0, false, true, 5)
        val s = Spell(lv); s.tap(s.next()); s.tap(s.next())
        val ls = s.tiles.indices.filter { s.tiles[it] == 'L' && it !in s.used }; assertEquals(2, ls.size)
        assertEquals(Tap.RIGHT, s.tap(ls[1])); assertEquals(Tap.ALL_DONE, s.tap(ls[0]))
    }
}
