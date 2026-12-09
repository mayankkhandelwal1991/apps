package com.mayank.humanbodylab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanTest {
    @Test fun everyPartIsFoundAtItsOwnCentre() {
        for (p in Part.entries) for (s in p.spots) assertEquals(p.name, p, Body.partAt(p.view, s.x, s.y))
    }

    @Test fun heartWinsInsideTheChestAndOutsideIsNothing() {
        assertEquals(Part.HEART, Body.partAt(View.ORGANS, .53f, .345f))
        assertEquals(Part.LUNGS, Body.partAt(View.ORGANS, .33f, .3f))
        assertEquals(null, Body.partAt(View.ORGANS, .02f, .9f))
        assertEquals(Part.RIBS, Body.partAt(View.BONES, .5f, .33f))
    }

    @Test fun everyLevelHasFourDifferentTargetsAndCanBeFinished() {
        for (n in 0..Levels.COUNT) {
            val lv = Levels.level(n, 3)
            assertEquals(Levels.ROUNDS, lv.targets.toSet().size)
            val s = Scan(lv)
            while (!s.done) { val (x, y) = s.target.centre; assertTrue(s.look(x, y)) }
            assertEquals(3, s.stars)
        }
    }

    @Test fun lookingElsewhereDoesNothingAndHintsCostStars() {
        val s = Scan(Levels.level(12))
        val other = Part.entries.first { it.view == s.view && it != s.target }
        assertFalse(s.look(other.centre.first, other.centre.second)); assertEquals(0, s.round)
        s.hint(); assertEquals(2, s.stars); s.hint(); assertEquals(1, s.stars)
        assertTrue(Levels.level(4).targets.all { it in Part.entries.take(3) + Part.SKULL + Part.RIBS })
    }
}
