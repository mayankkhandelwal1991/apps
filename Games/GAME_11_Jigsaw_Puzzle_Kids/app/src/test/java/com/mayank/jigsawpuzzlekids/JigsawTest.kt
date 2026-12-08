package com.mayank.jigsawpuzzlekids

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JigsawTest {
    @Test fun neighboursFitTogetherAndBordersAreFlat() {
        for (n in 1..Levels.COUNT) {
            val c = Levels.cut(n)
            for (i in 0 until c.count) {
                val e = c.edges(i); val col = c.col(i); val row = c.row(i)
                assertEquals(row == 0, e.top == 0); assertEquals(row == c.rows - 1, e.bottom == 0)
                assertEquals(col == 0, e.left == 0); assertEquals(col == c.cols - 1, e.right == 0)
                if (col < c.cols - 1) assertEquals("level $n piece $i right", -e.right, c.edges(i + 1).left)
                if (row < c.rows - 1) assertEquals("level $n piece $i bottom", -e.bottom, c.edges(i + c.cols).top)
            }
        }
    }

    @Test fun puzzlesGrowFrom4To20Pieces() {
        assertEquals(4, Levels.cut(1).count); assertEquals(20, Levels.cut(30).count)
        assertTrue((1 until Levels.COUNT).all { Levels.cut(it + 1).count >= Levels.cut(it).count })
        assertEquals(Scenes.COUNT, (1..Levels.COUNT).map { Levels.picture(it) }.toSet().size)
    }

    @Test fun piecesStartInTheTrayInsideTheArea() {
        for (n in 1..Levels.COUNT) {
            val c = Levels.cut(n); val b = Board(c, n.toLong())
            for (i in 0 until c.count) {
                assertTrue(b.y[i] >= c.rows); assertTrue(b.y[i] + 1 <= Board.height(c) + .01f)
                assertTrue(b.x[i] > -1f && b.x[i] < c.cols)
            }
            val size = 1.4f * Board.trayScale(c)          // a waiting piece with its knobs
            for (i in 0 until c.count) for (j in i + 1 until c.count)
                assertTrue("level $n pieces $i and $j overlap in the tray", Math.abs(b.x[i] - b.x[j]) >= size - .001f || Math.abs(b.y[i] - b.y[j]) >= size - .001f)
        }
    }

    @Test fun dropSnapsNearItsPlaceOnly() {
        val c = Levels.cut(10); val b = Board(c, 1)
        val i = 4; val tx = c.col(i).toFloat(); val ty = c.row(i).toFloat()
        assertFalse(b.drop(i, tx + 1f, ty)); assertEquals(1, b.misses)
        assertFalse("dropping in the tray is not a miss", b.drop(i, 0f, c.rows + .5f)); assertEquals(1, b.misses)
        assertTrue(b.drop(i, tx + .2f, ty - .2f)); assertEquals(tx, b.x[i], 0f); assertTrue(b.placed[i])
        for (k in 0 until c.count) b.drop(k, c.col(k).toFloat(), c.row(k).toFloat())
        assertTrue(b.done); assertEquals(3, Levels.stars(0, 9)); assertEquals(2, b.stars)
    }

    @Test fun dailyIsStable() {
        assertEquals(Levels.picture(Levels.DAILY, 500), Levels.picture(Levels.DAILY, 500))
        assertEquals(Levels.cut(Levels.DAILY, 500).edges(3), Levels.cut(Levels.DAILY, 500).edges(3))
    }
}
