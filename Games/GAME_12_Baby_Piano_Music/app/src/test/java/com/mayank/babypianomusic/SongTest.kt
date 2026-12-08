package com.mayank.babypianomusic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SongTest {
    @Test fun songsUseOnlyTheEightKeysAndHaveBeats() {
        assertEquals(10, Songs.all.size)
        for (s in Songs.all) {
            assertTrue(s.name, s.notes.all { it in 0 until Keys.COUNT })
            assertEquals(s.notes.size, s.beats.size); assertTrue(s.beats.all { it == 1 || it == 2 })
            assertTrue("${s.name} length ${s.notes.size}", s.notes.size in 10..45)
        }
        assertEquals(Songs.all.size, Songs.all.map { it.name }.toSet().size)
    }

    @Test fun twinkleIsRight() {
        assertEquals(listOf(0, 0, 4, 4, 5, 5, 4), Songs.all.first { it.name.startsWith("Twinkle") }.notes.take(7))
    }

    @Test fun followingCountsWrongKeysAndFinishes() {
        val f = Follow(Songs.all[1])
        assertEquals(Follow.Press.WRONG, f.press(7)); assertEquals(1, f.mistakes); assertEquals(0, f.pos)
        var last = Follow.Press.RIGHT
        while (!f.done) last = f.press(f.next!!)
        assertEquals(Follow.Press.DONE, last); assertEquals(2, f.stars)
        assertEquals(3, Follow(Songs.all[1]).also { g -> while (!g.done) g.press(g.next!!) }.stars)
        val bad = Follow(Songs.all[1]); repeat(5) { bad.press(7) }; assertEquals(1, bad.stars)
    }

    @Test fun everyNoteSoundExists() {
        val raw = File("src/main/res/raw")
        for (i in Keys.instruments.indices) for (k in 0 until Keys.COUNT) assertTrue(Keys.sound(i, k), File(raw, Keys.sound(i, k) + ".wav").exists())
    }
}
