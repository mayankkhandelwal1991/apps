package com.mayank.wordblossom

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class WordTest {
    private val lines = File("src/main/res/raw/levels.txt").readLines().filter { it.isNotBlank() }
    @Test fun everyLevelCanBeSpelled() {
        assertEquals(Garden.COUNT, lines.size); assertEquals(lines.size, lines.toSet().size)
        for (l in lines) { val g = Garden(l); assertTrue(g.words.size >= 4); assertEquals(g.words.size, g.words.map { it.text }.toSet().size)
            for (o in g.words) { val have = g.letters.toMutableList(); for (c in o.text) assertTrue(l, have.remove(c)) }
            for (o in g.words) g.tryWord(o.text); assertTrue(g.won); assertEquals(3, g.stars) }
    }
    @Test fun crossingsAgreeAndBoardsFit() { for (l in lines) { val g = Garden(l); assertTrue(g.w <= 9 && g.h <= 9); for (o in g.words) o.cells.forEachIndexed { i, c -> assertEquals(l, g.solution[c], o.text[i]) } } }
    @Test fun everyWordIsReadableOnlyWherePlanned() {     // no accidental neighbours
        for (l in lines) { val g = Garden(l); val c = g.solution.keys
            val runs = c.count { (x, y) -> (x - 1 to y) !in c && (x + 1 to y) in c } + c.count { (x, y) -> (x to y - 1) !in c && (x to y + 1) in c }; assertEquals(l, g.words.size, runs) }
    }
    @Test fun hintsCostStars() { val g = Garden(lines[0]); g.hint(); for (o in g.words) g.tryWord(o.text); assertEquals(2, g.stars); assertFalse(g.tryWord("QQQ")) }
}
