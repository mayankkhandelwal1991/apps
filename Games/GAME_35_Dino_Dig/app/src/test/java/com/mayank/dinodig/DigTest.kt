package com.mayank.dinodig

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DigTest {
    private fun dig(d: Dig, b: Buried) {
        repeat(2) { for (y in b.y until b.y + b.bone.h) for (x in b.x until b.x + b.bone.w) d.brush(x + .5f, y + .5f, .5f) }
    }

    @Test fun bonesNeverOverlapAndFitTheGrid() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 6)
            assertEquals(Bone.entries.toSet(), lv.buried.map { it.bone }.toSet())
            for (b in lv.buried) { assertTrue(b.x >= 0 && b.y >= 0 && b.x + b.bone.w <= Levels.GW && b.y + b.bone.h <= Levels.GH) }
            for (y in 0 until Levels.GH) for (x in 0 until Levels.GW) assertTrue("level $n", lv.buried.count { it.has(x, y) } <= 1)
        }
    }

    @Test fun brushingUncoversEveryBoneThenBuildingFinishes() {
        for (n in listOf(1, 9, 25, 0)) {
            val d = Dig(Levels.level(n, 2))
            for (b in d.level.buried) dig(d, b)
            assertFalse(d.digging); assertEquals(5, d.tray.size)
            var last = Fit.IGNORED
            for (b in Bone.entries) last = d.place(b, b)
            assertEquals(Fit.ALL_DONE, last); assertTrue(d.done); assertEquals(3, d.stars)
        }
    }

    @Test fun rockNeedsTwoBrushesAndWrongSlotsCount() {
        val lv = Levels.level(25)
        val d = Dig(lv)
        val rock = lv.deep.first(); val x = rock % Levels.GW; val y = rock / Levels.GW
        d.brush(x + .5f, y + .5f, .4f); assertEquals(1, d.dirt[rock]); d.brush(x + .5f, y + .5f, .4f); assertEquals(0, d.dirt[rock])
        assertEquals(Fit.IGNORED, d.place(Bone.HEAD, Bone.HEAD))        // still digging
        for (b in lv.buried) dig(d, b)
        assertEquals(Fit.WRONG, d.place(Bone.HEAD, Bone.TAIL)); assertEquals(1, d.mistakes)
        for (b in Bone.entries) d.place(b, b)
        assertEquals(2, d.stars)
        assertEquals(Dino.TREX, Levels.level(1).dino); assertEquals(Dino.TREX, Levels.level(7).dino)
        assertTrue(Levels.level(3).deep.isEmpty()); assertFalse(Levels.level(20).ghosts)
    }
}
