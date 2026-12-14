package com.mk.piano

import kotlin.math.pow

/** Notes are MIDI numbers: 60 is middle C. No Android in this file, so it can be unit tested. */
const val LOW = 48
const val HIGH = 88
const val VISIBLE_WHITES = 10

private val NAMES = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
private val SARGAM = mapOf(0 to "Sa", 2 to "Re", 4 to "Ga", 5 to "Ma", 7 to "Pa", 9 to "Dha", 11 to "Ni")

fun isBlack(note: Int) = note % 12 in setOf(1, 3, 6, 8, 10)
val WHITES = (LOW..HIGH).filterNot(::isBlack)

enum class Names { ABC, SARGAM, OFF }

fun keyName(note: Int, style: Names) = when (style) {
    Names.ABC -> NAMES[note % 12]
    Names.SARGAM -> SARGAM[note % 12].orEmpty()
    Names.OFF -> ""
}

/** The first white key for each octave position of the keyboard; the last one shows the top of the range. */
val STARTS = listOf(0, 7, WHITES.size - VISIBLE_WHITES)

/** A key's rectangle, as fractions of the keyboard. */
class Key(val note: Int, val left: Float, val right: Float, val bottom: Float) {
    fun contains(x: Float, y: Float) = x >= left && x < right && y >= 0f && y < bottom
}

/** The keys on screen, black ones last (so they draw on top). */
fun keysFrom(start: Int): List<Key> {
    val w = 1f / VISIBLE_WHITES
    val whites = (0 until VISIBLE_WHITES).map { Key(WHITES[start + it], it * w, (it + 1) * w, 1f) }
    val blacks = (0 until VISIBLE_WHITES - 1).filter { isBlack(WHITES[start + it] + 1) }
        .map { Key(WHITES[start + it] + 1, (it + 1 - 0.31f) * w, (it + 1 + 0.31f) * w, 0.62f) }
    return whites + blacks
}

fun keyAt(keys: List<Key>, x: Float, y: Float): Int? = keys.lastOrNull { it.contains(x, y) }?.note

enum class Instrument(val label: String, val file: String, val ringsOn: Boolean) {
    PIANO("Piano", "piano", false), MUSIC_BOX("Music Box", "musicbox", true),
    GUITAR("Guitar", "guitar", true), ORGAN("Organ", "organ", false),
}

/** Sounds exist for every third note; the others are the nearest one played slightly faster or slower. */
fun sampleFor(note: Int) = (LOW + (note - LOW + 1) / 3 * 3).coerceAtMost(87)
fun rateFor(note: Int) = 2.0.pow((note - sampleFor(note)) / 12.0).toFloat()

class Beat(val note: Int, val beats: Float)

class Song(val title: String, val bpm: Int, text: String) {
    val notes: List<Beat> = text.trim().split(Regex("\\s+")).map(::parse)

    private fun parse(s: String): Beat {
        val m = requireNotNull(Regex("([A-G])([#b]?)(\\d)(?::([\\d.]+))?").matchEntire(s)) { "$title: $s" }
        val (name, sharp, octave, beats) = m.destructured
        val n = 12 * (octave.toInt() + 1) + NAMES.indexOf(name) + when (sharp) { "#" -> 1; "b" -> -1; else -> 0 }
        return Beat(n, beats.ifEmpty { "1" }.toFloat())
    }
}

/** Traditional tunes; all are in the public domain. */
val SONGS = listOf(
    Song("Twinkle Twinkle", 110, """C4 C4 G4 G4 A4 A4 G4:2 F4 F4 E4 E4 D4 D4 C4:2 G4 G4 F4 F4 E4 E4 D4:2
        G4 G4 F4 F4 E4 E4 D4:2 C4 C4 G4 G4 A4 A4 G4:2 F4 F4 E4 E4 D4 D4 C4:2"""),
    Song("Mary Had a Little Lamb", 130, """E4 D4 C4 D4 E4 E4 E4:2 D4 D4 D4:2 E4 G4 G4:2
        E4 D4 C4 D4 E4 E4 E4 E4 D4 D4 E4 D4 C4:4"""),
    Song("Row Your Boat", 130, """C4:1.5 C4:1.5 C4 D4:.5 E4:1.5 E4 D4:.5 E4 F4:.5 G4:3
        C5:.5 C5:.5 C5:.5 G4:.5 G4:.5 G4:.5 E4:.5 E4:.5 E4:.5 C4:.5 C4:.5 C4:.5 G4 F4:.5 E4 D4:.5 C4:3"""),
    Song("London Bridge", 130, """G4:1.5 A4:.5 G4 F4 E4 F4 G4:2 D4 E4 F4:2 E4 F4 G4:2
        G4:1.5 A4:.5 G4 F4 E4 F4 G4:2 D4:2 G4:2 E4 C4:3"""),
    Song("Frère Jacques", 120, """F4 G4 A4 F4 F4 G4 A4 F4 A4 Bb4 C5:2 A4 Bb4 C5:2
        C5:.5 D5:.5 C5:.5 Bb4:.5 A4 F4 C5:.5 D5:.5 C5:.5 Bb4:.5 A4 F4 F4 C4 F4:2 F4 C4 F4:2"""),
    Song("Old MacDonald", 140, """C5 C5 C5 G4 A4 A4 G4:2 E5 E5 D5 D5 C5:3
        G4 C5 C5 C5 G4 A4 A4 G4:2 E5 E5 D5 D5 C5:4"""),
    Song("Jingle Bells", 160, """E4 E4 E4:2 E4 E4 E4:2 E4 G4 C4:1.5 D4:.5 E4:4
        F4 F4 F4:1.5 F4:.5 F4 E4 E4 E4:.5 E4:.5 E4 D4 D4 E4 D4:2 G4:2
        E4 E4 E4:2 E4 E4 E4:2 E4 G4 C4:1.5 D4:.5 E4:4
        F4 F4 F4:1.5 F4:.5 F4 E4 E4 E4:.5 E4:.5 G4 G4 F4 D4 C4:4"""),
    Song("Happy Birthday", 110, """C4:.75 C4:.25 D4 C4 F4 E4:2 C4:.75 C4:.25 D4 C4 G4 F4:2
        C4:.75 C4:.25 C5 A4 F4 E4 D4 Bb4:.75 Bb4:.25 A4 F4 G4 F4:3"""),
    Song("Ode to Joy", 120, """E4 E4 F4 G4 G4 F4 E4 D4 C4 C4 D4 E4 E4:1.5 D4:.5 D4:2
        E4 E4 F4 G4 G4 F4 E4 D4 C4 C4 D4 E4 D4:1.5 C4:.5 C4:2"""),
    Song("Für Elise", 130, """E5:.5 D#5:.5 E5:.5 D#5:.5 E5:.5 B4:.5 D5:.5 C5:.5 A4:1.5
        C4:.5 E4:.5 A4:.5 B4:1.5 E4:.5 G#4:.5 B4:.5 C5:1.5 E4:.5 E5:.5 D#5:.5 E5:.5 D#5:.5 E5:.5 B4:.5 D5:.5 C5:.5 A4:1.5
        C4:.5 E4:.5 A4:.5 B4:1.5 E4:.5 C5:.5 B4:.5 A4:2"""),
)

/** A player's way through a song, one right key at a time. */
class Lesson(val song: Song) {
    var done = 0; private set
    var mistakes = 0; private set
    val finished get() = done == song.notes.size
    val target get() = song.notes.getOrNull(done)?.note

    fun press(note: Int) {
        if (finished) return
        if (note == target) done++ else mistakes++
    }

    val stars get() = when {
        mistakes <= song.notes.size / 20 -> 3
        mistakes <= song.notes.size / 4 -> 2
        else -> 1
    }
}

/** A recorded tune: when each key was pressed, in milliseconds from the first key. */
class Recording(val presses: List<Pair<Int, Int>>) {
    override fun toString() = presses.joinToString(",") { "${it.first}:${it.second}" }

    companion object {
        const val MAX_PRESSES = 3000
        fun parse(s: String) = Recording(s.split(',').mapNotNull { p ->
            val (t, n) = p.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
            val time = t.toIntOrNull() ?: return@mapNotNull null
            val note = n.toIntOrNull()?.takeIf { it in LOW..HIGH } ?: return@mapNotNull null
            time to note
        })
    }
}
