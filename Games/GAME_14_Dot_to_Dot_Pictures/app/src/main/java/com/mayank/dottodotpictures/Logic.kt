package com.mayank.dottodotpictures

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** A point in the picture box: 0..1 both ways, y down. */
data class D(val x: Float, val y: Float)

/** A dot-to-dot outline (closed: the last dot joins back to the first) and how it is coloured when done. */
data class Picture(val name: String, val dots: List<D>, val fill: Long, val kind: Int)

private fun pts(vararg v: Double) = v.toList().chunked(2).map { D(it[0].toFloat(), it[1].toFloat()) }
private fun starPts(n: Int, outer: Double, inner: Double, cx: Double = .5, cy: Double = .52) = (0 until n * 2).map {
    val a = -PI / 2 + it * PI / n; val r = if (it % 2 == 0) outer else inner
    D((cx + cos(a) * r).toFloat(), (cy + sin(a) * r).toFloat())
}

object Pictures {
    val all = listOf(
        Picture("Kite", pts(.5, .1, .8, .45, .5, .9, .2, .45), 0xFF1EC8C8, 0),
        Picture("House", pts(.2, .9, .2, .45, .5, .15, .8, .45, .8, .9), 0xFFFF8A3D, 1),
        Picture("Crown", pts(.12, .8, .12, .3, .3, .55, .5, .2, .7, .55, .88, .3, .88, .8), 0xFFFFC233, 2),
        Picture("Car", pts(.08, .7, .08, .52, .25, .5, .35, .3, .65, .3, .75, .5, .92, .52, .92, .7), 0xFFFF4D6D, 3),
        Picture("Fish", pts(.12, .5, .32, .3, .58, .3, .74, .45, .92, .28, .92, .72, .74, .55, .58, .7, .32, .7), 0xFFFFA24C, 4),
        Picture("Boat", pts(.1, .62, .45, .62, .45, .12, .82, .55, .6, .52, .6, .62, .9, .62, .75, .86, .25, .86), 0xFF3D8BFF, 5),
        Picture("Star", starPts(5, .42, .18), 0xFFFFD54F, 6),
        Picture("Mushroom", pts(.1, .5, .2, .28, .5, .14, .8, .28, .9, .5, .62, .5, .65, .86, .35, .86, .38, .5), 0xFFE8333F, 7),
        Picture("Cat", pts(.2, .86, .12, .55, .18, .18, .35, .34, .5, .31, .65, .34, .82, .18, .88, .55, .8, .86, .5, .93), 0xFFFFA24C, 8),
        Picture("Rocket", pts(.5, .05, .63, .2, .65, .6, .8, .75, .8, .9, .62, .8, .38, .8, .2, .9, .2, .75, .35, .6, .37, .2), 0xFFE9EEF7, 9),
        Picture("Owl", pts(.2, .9, .15, .55, .2, .3, .14, .1, .32, .22, .5, .2, .68, .22, .86, .1, .8, .3, .85, .55, .8, .9), 0xFFB07A4F, 10),
        Picture("Bird", pts(.08, .55, .25, .4, .4, .42, .55, .22, .63, .42, .78, .34, .92, .37, .82, .46, .8, .6, .6, .76, .34, .72), 0xFF3D8BFF, 11),
        Picture("Heart", pts(.5, .86, .2, .56, .1, .38, .17, .2, .32, .13, .45, .18, .5, .3, .55, .18, .68, .13, .83, .2, .9, .38, .8, .56), 0xFFFF4D8A, 12),
        Picture("Apple", pts(.5, .3, .63, .22, .8, .27, .89, .48, .83, .72, .66, .89, .5, .83, .34, .89, .17, .72, .11, .48, .2, .27, .37, .22), 0xFFE8333F, 13),
        Picture("Ice cream", pts(.5, .93, .3, .5, .2, .47, .24, .34, .35, .3, .4, .16, .5, .1, .6, .16, .65, .3, .76, .34, .8, .47, .7, .5), 0xFFFFB3C7, 14),
        Picture("Whale", pts(.06, .6, .14, .4, .34, .29, .6, .31, .74, .44, .84, .28, .96, .26, .9, .45, .96, .64, .82, .55, .72, .65, .5, .76, .2, .76), 0xFF5B8DEF, 15),
        Picture("Tree", pts(.45, .92, .45, .72, .13, .72, .34, .5, .2, .5, .41, .3, .31, .3, .5, .06, .69, .3, .59, .3, .8, .5, .66, .5, .87, .72, .55, .72, .55, .92), 0xFF3CB45A, 16),
        Picture("Turtle", pts(.14, .66, .22, .45, .4, .31, .6, .31, .75, .42, .85, .37, .96, .45, .88, .56, .82, .6, .8, .77, .69, .77, .64, .66, .36, .66, .31, .77, .2, .77), 0xFF2ECC71, 17),
        Picture("Sun", starPts(8, .44, .3), 0xFFFFC233, 18),
        Picture("Butterfly", pts(.5, .26, .65, .11, .88, .11, .93, .35, .75, .5, .9, .66, .82, .87, .6, .87, .5, .7, .4, .87, .18, .87, .1, .66, .25, .5, .07, .35, .12, .11, .35, .11), 0xFFA259FF, 19),
        // letter levels: A, B, C ...
        Picture("Flower", starPts(6, .42, .2), 0xFFFF6FB5, 20),
        Picture("Snail", pts(.06, .82, .2, .73, .25, .5, .38, .31, .55, .27, .72, .37, .78, .55, .74, .73, .85, .73, .88, .55, .92, .42, .95, .6, .96, .82), 0xFFFFB25C, 21),
        Picture("Teapot", pts(.25, .86, .17, .55, .3, .4, .45, .35, .45, .26, .55, .26, .55, .35, .7, .4, .78, .5, .92, .37, .97, .42, .83, .62, .75, .86), 0xFF1EC8C8, 22),
        Picture("Train", pts(.05, .82, .05, .55, .19, .55, .19, .32, .1, .32, .1, .15, .38, .15, .38, .32, .29, .32, .29, .55, .55, .55, .55, .25, .9, .25, .9, .82), 0xFFFF4D6D, 23),
        Picture("Umbrella", pts(.5, .1, .92, .5, .78, .44, .65, .5, .55, .45, .55, .82, .46, .91, .34, .86, .36, .78, .46, .8, .46, .45, .35, .5, .22, .44, .08, .5), 0xFFA259FF, 24),
        Picture("Airplane", pts(.06, .5, .4, .44, .54, .1, .66, .1, .58, .44, .84, .44, .91, .27, .98, .27, .94, .5, .98, .73, .91, .73, .84, .56, .58, .56, .66, .9, .54, .9, .4, .56), 0xFFE9EEF7, 25),
        Picture("Castle", pts(.1, .92, .1, .3, .2, .3, .2, .41, .3, .41, .3, .3, .4, .3, .4, .46, .6, .46, .6, .3, .7, .3, .7, .41, .8, .41, .8, .3, .9, .3, .9, .92), 0xFFB79BFF, 26),
        Picture("Moon", (0..8).map { val a = (-120 + it * 30) * PI / 180; D((.5 + cos(a) * .4).toFloat(), (.5 + sin(a) * .42).toFloat()) } +
            listOf(60, 20, -20, -60).map { val a = it * PI / 180; D((.34 + cos(a) * .3).toFloat(), (.5 + sin(a) * .34).toFloat()) }, 0xFFFFE07A, 27),
        Picture("Dinosaur", pts(.06, .86, .2, .6, .35, .5, .5, .48, .62, .3, .68, .14, .82, .11, .92, .2, .82, .28, .72, .3, .7, .55, .75, .86, .64, .86, .6, .69, .45, .7, .42, .86, .31, .86, .29, .71, .19, .76), 0xFF7ED36B, 28),
        Picture("Elephant", pts(.08, .86, .1, .5, .24, .3, .45, .24, .62, .3, .75, .24, .88, .34, .93, .55, .9, .76, .87, .93, .78, .93, .8, .71, .75, .61, .72, .86, .62, .86, .6, .7, .35, .7, .33, .86, .22, .86, .2, .7), 0xFF9DB0C9, 29),
    )
    const val COUNT = 30
    /** Levels 21+ use letters instead of numbers. */
    fun letters(level: Int) = level > 20
    fun label(level: Int, i: Int) = if (letters(level)) ('A' + i).toString() else (i + 1).toString()
    fun daily(day: Long) = (day % COUNT).toInt() + 1
}

/** Joining the dots in order. Dot 0 is lit at the start; touching the next dot draws a line to it. */
class Join(val picture: Picture) {
    val count get() = picture.dots.size
    var reached = 1; private set          // dots joined so far (dot 0 counts)
    var misses = 0; private set
    val done get() = reached >= count
    val next get() = if (done) -1 else reached

    enum class Result { RIGHT, WRONG, SAME, DONE }

    /** A dot was touched (tapped, or the finger slid onto it). */
    fun touch(i: Int): Result {
        if (done) return Result.DONE
        if (i < reached) return Result.SAME                    // an already joined dot: nothing happens
        if (i != reached) { misses++; return Result.WRONG }
        reached++
        return if (done) Result.DONE else Result.RIGHT
    }

    /** The dot under (x, y), within [radius], picking the closest. */
    fun dotAt(x: Float, y: Float, radius: Float): Int? =
        picture.dots.indices.filter { hypot(picture.dots[it].x - x, picture.dots[it].y - y) <= radius }
            .minByOrNull { hypot(picture.dots[it].x - x, picture.dots[it].y - y) }

    val stars get() = when { misses == 0 -> 3; misses <= 2 -> 2; else -> 1 }
}
