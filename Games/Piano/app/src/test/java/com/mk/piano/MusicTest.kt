package com.mk.piano

import org.junit.Assert.*
import org.junit.Test

class MusicTest {
    @Test fun everySongFitsTheLessonKeyboard() {
        val notes = keysFrom(STARTS[1]).map { it.note }
        for (s in SONGS) { assertTrue(s.title, s.notes.size >= 14); for (b in s.notes) assertTrue("${s.title} ${b.note}", b.note in notes) }
        assertEquals(listOf(60, 60, 67, 67, 69, 69, 67), SONGS[0].notes.take(7).map { it.note })
        assertEquals(SONGS.size, SONGS.map { it.title }.toSet().size)
        assertEquals(70, SONGS.first { it.title.startsWith("Fr") }.notes[9].note) // B flat
    }

    @Test fun everyKeyHasANearbySound() {
        for (n in LOW..HIGH) {
            val s = sampleFor(n)
            assertEquals(0, (s - LOW) % 3); assertTrue(n - s in -1..1); assertTrue(s in LOW..87)
        }
        assertEquals(1f, rateFor(60), 0f); assertEquals(1.0595f, rateFor(61), 0.001f)
    }

    @Test fun keysAreWhereTheyLook() {
        for (st in STARTS) {
            val k = keysFrom(st)
            assertEquals(WHITES[st], keyAt(k, 0.01f, 0.9f))
            assertEquals(WHITES[st + 9], keyAt(k, 0.99f, 0.9f))
            assertNull(keyAt(k, 0.5f, 1.2f))
        }
        val k = keysFrom(7)
        assertEquals(60, WHITES[7])
        assertEquals(61, keyAt(k, 0.1f, 0.3f)); assertEquals(60, keyAt(k, 0.099f, 0.8f)); assertEquals(62, keyAt(k, 0.101f, 0.8f))
        assertEquals(64, keyAt(k, 0.299f, 0.3f)); assertEquals(65, keyAt(k, 0.301f, 0.3f)) // no black key between E and F
    }

    @Test fun lessonsCountMistakesAndStars() {
        val l = Lesson(SONGS[0])
        l.press(61); assertEquals(0, l.done); assertEquals(1, l.mistakes)
        while (!l.finished) l.press(l.target!!)
        assertEquals(3, l.stars); assertNull(l.target)
        l.press(60); assertEquals(1, l.mistakes)
        val m = Lesson(SONGS[0]); repeat(99) { m.press(61) }; while (!m.finished) m.press(m.target!!)
        assertEquals(1, m.stars)
    }

    @Test fun recordingsSurviveSaving() {
        val r = Recording(listOf(0 to 60, 250 to 64, 900 to 67))
        assertEquals(r.presses, Recording.parse(r.toString()).presses)
        assertTrue(Recording.parse("").presses.isEmpty()); assertTrue(Recording.parse("a:b,5,9:999").presses.isEmpty())
    }
}
