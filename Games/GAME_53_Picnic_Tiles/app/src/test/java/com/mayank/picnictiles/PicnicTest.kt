package com.mayank.picnictiles

import org.junit.Assert.*
import org.junit.Test

class PicnicTest {
    @Test fun everyLevelCanBeCleared() {
        for (n in 0..Picnic.COUNT) { val p = Picnic(n, 2); for (id in p.solution) assertNotNull("level $n", p.pick(id)); assertTrue("level $n", p.won); assertEquals("level $n", 3, p.stars) }
    }
    @Test fun picturesComeInThrees() { for (n in 1..Picnic.COUNT) assertTrue("$n", Picnic(n).tiles.groupBy { it.type }.values.all { it.size % 3 == 0 }) }
    @Test fun pilesFitTheTableAndNeverShareAPlace() {
        for (n in 1..Picnic.COUNT) { val t = Picnic(n).tiles
            assertTrue(t.all { it.x in 0..(Picnic.COLS - 1) * 2 && it.y in 0..(Picnic.ROWS - 1) * 2 })
            for (a in t) for (b in t) if (a.id < b.id && a.layer == b.layer) assertFalse("overlap $n", kotlin.math.abs(a.x - b.x) < 2 && kotlin.math.abs(a.y - b.y) < 2) }
    }
    @Test fun coveredTilesCannotBePickedAndUndoWorks() {
        val p = Picnic(60); val c = p.tiles.first { !p.free(it.id) }; assertNull(p.pick(c.id))
        val f = p.solution[0]; assertEquals(emptyList<Int>(), p.pick(f)); assertTrue(p.undo()); assertTrue(p.free(f)); assertFalse(p.undo())
    }
    @Test fun aFullTrayLoses() {
        val p = Picnic(200); var guard = 0
        while (!p.lost && guard++ < 50) { val id = p.onTable.filter { p.free(it) }.minByOrNull { i -> p.tray.count { p.tiles[it].type == p.tiles[i].type } } ?: break; p.pick(id) }
        assertTrue(p.lost); assertEquals(0, p.stars)
    }
    @Test fun levelsGrow() { assertTrue(Picnic(300).tiles.size > Picnic(1).tiles.size * 5) }
}
