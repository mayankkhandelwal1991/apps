package com.mayank.babypianomusic

/** Eight keys: C D E F G A B C (one octave, C major). */
object Keys {
    const val COUNT = 8
    val names = listOf("Do", "Re", "Mi", "Fa", "So", "La", "Ti", "Do")
    val instruments = listOf("piano", "xylo", "bells")
    val instrumentNames = listOf("Piano", "Xylophone", "Bells")
    fun sound(instrument: Int, key: Int) = "note_${instruments[instrument]}_$key"
}

/** A song: key indexes and beats (1 = short, 2 = long). */
data class Song(val name: String, val notes: List<Int>, val beats: List<Int>)

object Songs {
    /** Notation: key index, optional ".2" for a long note; "|" marks phrases (ignored). All tunes are traditional / public domain. */
    private fun parse(name: String, s: String): Song {
        val tokens = s.split(" ").filter { it.isNotBlank() && it != "|" }
        return Song(name, tokens.map { it.substringBefore(".").toInt() }, tokens.map { if ('.' in it) it.substringAfter(".").toInt() else 1 })
    }

    val all = listOf(
        parse("Do Re Mi Climb", "0 1 2 3 4 5 6 7.2 | 7 6 5 4 3 2 1 0.2"),
        parse("Hot Cross Buns", "2 1 0.2 | 2 1 0.2 | 0 0 0 0 1 1 1 1 | 2 1 0.2"),
        parse("Mary's Little Lamb", "2 1 0 1 2 2 2.2 | 1 1 1.2 2 4 4.2 | 2 1 0 1 2 2 2 2 | 1 1 2 1 0.2"),
        parse("Twinkle Little Star", "0 0 4 4 5 5 4.2 | 3 3 2 2 1 1 0.2 | 4 4 3 3 2 2 1.2 | 4 4 3 3 2 2 1.2 | 0 0 4 4 5 5 4.2 | 3 3 2 2 1 1 0.2"),
        parse("Old MacDonald", "0 0 0 4 5 5 4.2 | 2 2 1 1 0.2"),
        parse("Lightly Row", "4 2 2.2 | 3 1 1.2 | 0 1 2 3 4 4 4.2 | 4 2 2.2 | 3 1 1.2 | 0 2 4 4 0.2"),
        parse("London Bridge", "4 5 4 3 2 3 4.2 | 1 2 3.2 2 3 4.2 | 4 5 4 3 2 3 4.2 | 1 4 2 0.2"),
        parse("Row Your Boat", "0 0 0 1 2.2 | 2 1 2 3 4.2 | 7 7 7 4 4 4 2 2 2 0 0 0 | 4 3 2 1 0.2"),
        parse("Ode to Joy", "2 2 3 4 4 3 2 1 0 0 1 2 2 1 1.2 | 2 2 3 4 4 3 2 1 0 0 1 2 1 0 0.2"),
        parse("Jingle Bells", "2 2 2.2 | 2 2 2.2 | 2 4 0 1 2.2 | 3 3 3 3 3 2 2 2 2 1 1 2 1.2 4.2"),
    )
    fun daily(day: Long) = (day % all.size).toInt()
}

/** Follow-the-lights play: the next key glows; any key still plays its note, but only the glowing one moves on. */
class Follow(val song: Song) {
    var pos = 0; private set
    var mistakes = 0; private set
    val next get() = song.notes.getOrNull(pos)
    val done get() = pos >= song.notes.size

    enum class Press { RIGHT, WRONG, DONE }

    fun press(key: Int): Press {
        if (done) return Press.DONE
        if (key != song.notes[pos]) { mistakes++; return Press.WRONG }
        pos++
        return if (done) Press.DONE else Press.RIGHT
    }

    /** 3 stars with no wrong keys, 2 with up to one per eight notes, else 1. */
    val stars get() = when { mistakes == 0 -> 3; mistakes <= maxOf(1, song.notes.size / 8) -> 2; else -> 1 }
}
