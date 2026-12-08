package com.mayank.abctracing

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** A point in the letter box: 0..1 both ways, y down. */
data class P(val x: Float, val y: Float)

/** Stroke builders. A stroke is one finger movement; parts joined with + continue without lifting. */
private fun line(x1: Double, y1: Double, x2: Double, y2: Double): List<P> {
    val n = maxOf(2, (hypot(x2 - x1, y2 - y1) / .02).toInt())
    return (0..n).map { P((x1 + (x2 - x1) * it / n).toFloat(), (y1 + (y2 - y1) * it / n).toFloat()) }
}

/** Ellipse arc: 0° = right, 90° = down; [sweep] > 0 turns clockwise on screen. */
private fun arc(cx: Double, cy: Double, rx: Double, ry: Double, start: Double, sweep: Double): List<P> {
    val n = maxOf(4, (Math.abs(sweep) / 6).toInt())
    return (0..n).map { val a = (start + sweep * it / n) * PI / 180; P((cx + rx * cos(a)).toFloat(), (cy + ry * sin(a)).toFloat()) }
}

private fun dot(x: Double, y: Double) = line(x, y - .03, x, y + .03)

data class Glyph(val char: Char, val strokes: List<List<P>>, val word: String)

object Alphabet {
    private val words = listOf("Apple", "Ball", "Cake", "Duck", "Egg", "Fish", "Grapes", "Hat", "Ice cream", "Jar", "Kite", "Leaf", "Moon",
        "Nest", "Orange", "Pear", "Queen", "Rainbow", "Sun", "Tree", "Umbrella", "Van", "Watermelon", "Xylophone", "Yo-yo", "Zebra")
    private val numberWords = listOf("zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine")

    private val upper: List<List<List<P>>> = listOf(
        listOf(line(.5, .05, .15, .95), line(.5, .05, .85, .95), line(.29, .62, .71, .62)),                                       // A
        listOf(line(.25, .05, .25, .95), line(.25, .05, .45, .05) + arc(.45, .275, .25, .225, -90.0, 180.0) + line(.45, .5, .25, .5),
            line(.25, .5, .5, .5) + arc(.5, .725, .27, .225, -90.0, 180.0) + line(.5, .95, .25, .95)),                           // B
        listOf(arc(.55, .5, .38, .45, -40.0, -280.0)),                                                                             // C
        listOf(line(.25, .05, .25, .95), line(.25, .05, .4, .05) + arc(.4, .5, .38, .45, -90.0, 180.0) + line(.4, .95, .25, .95)),  // D
        listOf(line(.25, .05, .25, .95), line(.25, .05, .8, .05), line(.25, .5, .7, .5), line(.25, .95, .8, .95)),                 // E
        listOf(line(.25, .05, .25, .95), line(.25, .05, .8, .05), line(.25, .5, .7, .5)),                                          // F
        listOf(arc(.55, .5, .38, .45, -40.0, -280.0), line(.58, .58, .88, .58) + line(.88, .58, .88, .88)),                        // G
        listOf(line(.22, .05, .22, .95), line(.78, .05, .78, .95), line(.22, .5, .78, .5)),                                        // H
        listOf(line(.5, .05, .5, .95), line(.3, .05, .7, .05), line(.3, .95, .7, .95)),                                            // I
        listOf(line(.7, .05, .7, .7) + arc(.475, .7, .225, .25, 0.0, 180.0)),                                                      // J
        listOf(line(.25, .05, .25, .95), line(.8, .05, .25, .58), line(.42, .42, .8, .95)),                                        // K
        listOf(line(.25, .05, .25, .95) + line(.25, .95, .8, .95)),                                                                // L
        listOf(line(.15, .95, .15, .05) + line(.15, .05, .5, .6) + line(.5, .6, .85, .05) + line(.85, .05, .85, .95)),              // M
        listOf(line(.2, .95, .2, .05) + line(.2, .05, .8, .95) + line(.8, .95, .8, .05)),                                          // N
        listOf(arc(.5, .5, .38, .45, -90.0, -360.0)),                                                                              // O
        listOf(line(.25, .05, .25, .95), line(.25, .05, .5, .05) + arc(.5, .275, .27, .225, -90.0, 180.0) + line(.5, .5, .25, .5)), // P
        listOf(arc(.5, .5, .38, .45, -90.0, -360.0), line(.58, .7, .88, .97)),                                                     // Q
        listOf(line(.25, .05, .25, .95), line(.25, .05, .5, .05) + arc(.5, .275, .27, .225, -90.0, 180.0) + line(.5, .5, .25, .5),
            line(.45, .5, .8, .95)),                                                                                               // R
        listOf(arc(.5, .275, .3, .225, -20.0, -250.0) + arc(.5, .725, .3, .225, -90.0, 250.0)),                                    // S
        listOf(line(.15, .05, .85, .05), line(.5, .05, .5, .95)),                                                                  // T
        listOf(line(.22, .05, .22, .65) + arc(.5, .65, .28, .3, 180.0, -180.0) + line(.78, .65, .78, .05)),                        // U
        listOf(line(.15, .05, .5, .95) + line(.5, .95, .85, .05)),                                                                 // V
        listOf(line(.08, .05, .28, .95) + line(.28, .95, .5, .35) + line(.5, .35, .72, .95) + line(.72, .95, .92, .05)),            // W
        listOf(line(.2, .05, .8, .95), line(.8, .05, .2, .95)),                                                                    // X
        listOf(line(.2, .05, .5, .5), line(.8, .05, .5, .5) + line(.5, .5, .5, .95)),                                              // Y
        listOf(line(.2, .05, .8, .05) + line(.8, .05, .2, .95) + line(.2, .95, .8, .95)),                                          // Z
    )

    private val lower: List<List<List<P>>> = listOf(
        listOf(arc(.48, .68, .25, .27, -30.0, -330.0), line(.74, .42, .74, .95)),                                                  // a
        listOf(line(.25, .05, .25, .95), arc(.5, .68, .25, .27, 180.0, 360.0)),                                                    // b
        listOf(arc(.52, .68, .25, .27, -40.0, -280.0)),                                                                            // c
        listOf(arc(.5, .68, .25, .27, 0.0, -360.0), line(.75, .05, .75, .95)),                                                     // d
        listOf(line(.27, .68, .75, .68) + arc(.51, .68, .24, .27, 0.0, -310.0)),                                                   // e
        listOf(arc(.62, .2, .15, .15, -20.0, -160.0) + line(.47, .2, .47, .95), line(.3, .42, .66, .42)),                          // f
        listOf(arc(.5, .6, .24, .2, 0.0, -360.0), line(.74, .4, .74, .84) + arc(.5, .84, .24, .12, 0.0, 170.0)),                    // g
        listOf(line(.25, .05, .25, .95), arc(.5, .64, .25, .22, 180.0, 180.0) + line(.75, .64, .75, .95)),                          // h
        listOf(line(.5, .42, .5, .95), dot(.5, .22)),                                                                              // i
        listOf(line(.56, .42, .56, .84) + arc(.41, .84, .15, .11, 0.0, 170.0), dot(.56, .22)),                                     // j
        listOf(line(.25, .05, .25, .95), line(.72, .42, .25, .74), line(.4, .64, .76, .95)),                                       // k
        listOf(line(.5, .05, .5, .95)),                                                                                            // l
        listOf(line(.15, .42, .15, .95), arc(.32, .62, .17, .18, 180.0, 180.0) + line(.49, .62, .49, .95),
            arc(.66, .62, .17, .18, 180.0, 180.0) + line(.83, .62, .83, .95)),                                                     // m
        listOf(line(.25, .42, .25, .95), arc(.5, .64, .25, .22, 180.0, 180.0) + line(.75, .64, .75, .95)),                          // n
        listOf(arc(.5, .68, .26, .27, -90.0, -360.0)),                                                                             // o
        listOf(line(.25, .42, .25, .98), arc(.5, .64, .25, .22, 180.0, 360.0)),                                                    // p
        listOf(arc(.5, .64, .25, .22, 0.0, -360.0), line(.75, .42, .75, .98)),                                                     // q
        listOf(line(.32, .42, .32, .95), arc(.55, .62, .23, .18, 180.0, 130.0)),                                                   // r
        listOf(arc(.5, .54, .2, .12, -20.0, -250.0) + arc(.5, .8, .22, .14, -90.0, 250.0)),                                        // s
        listOf(line(.45, .12, .45, .84) + arc(.6, .84, .15, .11, 180.0, -130.0), line(.25, .42, .7, .42)),                         // t
        listOf(line(.25, .42, .25, .74) + arc(.5, .74, .25, .21, 180.0, -180.0), line(.75, .42, .75, .95)),                         // u
        listOf(line(.2, .42, .5, .95) + line(.5, .95, .8, .42)),                                                                   // v
        listOf(line(.08, .42, .28, .95) + line(.28, .95, .5, .55) + line(.5, .55, .72, .95) + line(.72, .95, .92, .42)),            // w
        listOf(line(.22, .42, .78, .95), line(.78, .42, .22, .95)),                                                                // x
        listOf(line(.22, .42, .5, .76), line(.78, .42, .36, .98)),                                                                 // y
        listOf(line(.22, .42, .78, .42) + line(.78, .42, .22, .95) + line(.22, .95, .78, .95)),                                    // z
    )

    private val digits: List<List<List<P>>> = listOf(
        listOf(arc(.5, .5, .32, .45, -90.0, -360.0)),                                                                              // 0
        listOf(line(.3, .22, .52, .05) + line(.52, .05, .52, .95)),                                                                // 1
        listOf(arc(.5, .3, .3, .25, -160.0, 200.0) + line(.73, .46, .2, .95) + line(.2, .95, .8, .95)),                             // 2
        listOf(arc(.48, .28, .28, .23, -160.0, 250.0) + arc(.48, .72, .3, .23, -90.0, 250.0)),                                     // 3
        listOf(line(.62, .05, .15, .68) + line(.15, .68, .85, .68), line(.65, .35, .65, .95)),                                     // 4
        listOf(line(.75, .05, .32, .05) + line(.32, .05, .3, .47) + arc(.5, .68, .3, .27, -130.0, 260.0)),                          // 5
        listOf(line(.68, .05, .27, .62) + arc(.5, .7, .24, .25, -160.0, 360.0)),                                                   // 6
        listOf(line(.2, .05, .8, .05) + line(.8, .05, .4, .95)),                                                                   // 7
        listOf(arc(.5, .27, .24, .22, 90.0, 360.0), arc(.5, .72, .28, .23, -90.0, 360.0)),                                         // 8
        listOf(arc(.5, .3, .27, .25, 0.0, -360.0) + line(.77, .3, .7, .95)),                                                       // 9
    )

    const val UPPER = 26
    const val COUNT = 26 + 26 + 10

    /** Level n (1-based): 1-26 = A-Z, 27-52 = a-z, 53-62 = 0-9. */
    fun glyph(n: Int): Glyph = when {
        n <= 26 -> Glyph('A' + (n - 1), upper[n - 1], words[n - 1])
        n <= 52 -> Glyph('a' + (n - 27), lower[n - 27], words[n - 27])
        else -> Glyph('0' + (n - 53), digits[n - 53], numberWords[n - 53])
    }
    fun group(n: Int) = when { n <= 26 -> 0; n <= 52 -> 1; else -> 2 }
    fun daily(day: Long) = (day % COUNT).toInt() + 1
}

/** Follows one finger along the strokes in order. Coordinates are letter-box units. */
class Tracer(val glyph: Glyph, private val tolerance: Float = .11f) {
    /** Checkpoints every ~0.04 along each stroke. */
    val checkpoints: List<List<P>> = glyph.strokes.map { s ->
        val out = mutableListOf(s.first()); var acc = 0f
        for (k in 1 until s.size) { acc += hypot(s[k].x - s[k - 1].x, s[k].y - s[k - 1].y); if (acc >= .04f) { out += s[k]; acc = 0f } }
        if (out.last() != s.last()) out += s.last()
        out
    }
    var stroke = 0; private set
    var index = 0; private set          // checkpoints reached in the current stroke
    var slips = 0; private set           // finger wandered off the path
    private var tracing = false
    val done get() = stroke >= checkpoints.size
    val start get() = checkpoints.getOrNull(stroke)?.first()
    /** Fraction of the current stroke traced. */
    val progress get() = if (done) 1f else index / (checkpoints[stroke].size - 1).toFloat()

    enum class Event { NONE, MOVED, OFF, STROKE_DONE, ALL_DONE }

    private fun near(p: P, q: P, tol: Float = tolerance) = hypot(p.x - q.x, p.y - q.y) <= tol

    /** Finger down: tracing starts only at the current stroke's start (or where it left off). */
    fun down(p: P): Boolean {
        if (done) return false
        val cps = checkpoints[stroke]
        tracing = when {
            near(p, cps[index], tolerance * 1.4f) -> true                  // carry on where the finger lifted
            index > 0 && near(p, cps[0], tolerance * 1.4f) -> { index = 0; true }   // or start the line again
            else -> false
        }
        return tracing
    }

    fun move(p: P): Event {
        if (done || !tracing) return Event.NONE
        val cps = checkpoints[stroke]
        var best = -1
        for (k in index + 1..minOf(index + 4, cps.size - 1)) if (near(p, cps[k])) best = k
        if (best > 0) {
            index = best
            if (index == cps.size - 1) { stroke++; index = 0; tracing = false; return if (done) Event.ALL_DONE else Event.STROKE_DONE }
            return Event.MOVED
        }
        val window = cps.subList(index, minOf(index + 5, cps.size))
        if (window.none { near(p, it, tolerance * 2.2f) }) { slips++; tracing = false; return Event.OFF }
        return Event.NONE
    }

    fun up() { tracing = false }

    /** Points traced so far (for drawing). */
    fun traced(): List<List<P>> = checkpoints.mapIndexedNotNull { s, cps ->
        when { s < stroke -> cps; s == stroke && index > 0 -> cps.subList(0, index + 1); else -> null }
    }

    /** No slips = 3 stars, up to one per stroke = 2, else 1. */
    val stars get() = when { slips == 0 -> 3; slips <= glyph.strokes.size -> 2; else -> 1 }
}
