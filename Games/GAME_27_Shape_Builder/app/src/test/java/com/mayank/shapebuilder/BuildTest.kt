package com.mayank.shapebuilder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildTest {
    private fun solve(b: Build) { for (p in b.pieces) { val (slot, k) = b.fit(p); repeat(k) { b.turn(p) }; b.place(p, slot) } }

    @Test fun everyLevelCanBeBuilt() {
        for (n in 0..Levels.COUNT) {
            val b = Build(Levels.level(n, 4)); solve(b); assertTrue("level $n", b.done); assertEquals(3, b.stars)
        }
    }

    @Test fun earlyPiecesNeedNoTurningLaterOnesDo() {
        for (n in 1..10) { val b = Build(Levels.level(n)); assertTrue(b.pieces.all { b.fit(it).second == 0 }) }
        assertTrue((11..30).any { n -> val b = Build(Levels.level(n)); b.pieces.any { b.fit(it).second > 0 } })
        assertTrue(Levels.level(21).turned && !Levels.level(21).outlines)
    }

    @Test fun piecesStayInsideTheGridAndDoNotOverlap() {
        for (pic in Pictures.all) {
            val boxes = pic.slots.map { s -> val (w, h) = if (s.rot % 2 == 0) s.kind.w to s.kind.h else s.kind.h to s.kind.w
                floatArrayOf(s.x - w / 2f, s.y - h / 2f, s.x + w / 2f, s.y + h / 2f) }
            for (b in boxes) assertTrue(pic.name, b[0] >= 0 && b[1] >= 0 && b[2] <= Pictures.W && b[3] <= Pictures.H)
            for (i in boxes.indices) for (j in i + 1 until boxes.size) {
                val a = boxes[i]; val c = boxes[j]
                assertTrue("${pic.name} $i/$j", a[2] <= c[0] || c[2] <= a[0] || a[3] <= c[1] || c[3] <= a[1])
            }
        }
    }

    @Test fun wrongShapeIsAMistakeWrongTurnIsANudge() {
        val b = Build(Levels.level(12))
        val p = b.pieces.first { b.fit(it).second > 0 }
        val (slot, k) = b.fit(p)
        assertEquals(Place.TURN, b.place(p, slot)); assertEquals(0, b.mistakes)
        val other = b.slots.indices.first { b.slots[it].kind != p.kind }
        assertEquals(Place.WRONG, b.place(p, other)); assertEquals(1, b.mistakes)
        repeat(k) { b.turn(p) }; assertEquals(Place.PLACED, b.place(p, slot))
        assertEquals(Place.IGNORED, b.place(p, slot)); assertEquals(Place.TAKEN, b.place(b.pieces.first { it.slot < 0 }, slot))
    }

    @Test fun dropsSnapToTheNearestFreeSlot() {
        val b = Build(Levels.level(1)); val s = b.slots[1]
        assertEquals(1, b.nearest(s.x + .5f, s.y - .4f)); assertEquals(null, b.nearest(-5f, -5f))
    }

    @Test fun turningShapesKeepsTheirPointCount() {
        for (k in Kind.entries) for (r in 0..3) assertEquals(k.points(0).size, k.points(r).size)
        val sq = Kind.SQUARE.points(1).map { (x, y) -> Math.round(x) to Math.round(y) }.toSet()
        assertEquals(Kind.SQUARE.points(0).map { (x, y) -> Math.round(x) to Math.round(y) }.toSet(), sq)
    }
}
