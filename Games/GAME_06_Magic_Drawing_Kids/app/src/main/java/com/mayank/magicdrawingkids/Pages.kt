package com.mayank.magicdrawingkids

import kotlin.math.cos
import kotlin.math.sin

/** Shapes of a colouring page, in a 100 × 100 space (y down). */
sealed class Shape {
    abstract fun contains(x: Float, y: Float): Boolean
    abstract val anchor: Pair<Float, Float>          // a point inside, used by tests and hints

    data class Ellipse(val cx: Float, val cy: Float, val rx: Float, val ry: Float) : Shape() {
        override fun contains(x: Float, y: Float) = ((x - cx) / rx).let { it * it } + ((y - cy) / ry).let { it * it } <= 1f
        override val anchor get() = cx to cy
    }
    data class Box(val l: Float, val t: Float, val r: Float, val b: Float, val corner: Float = 0f) : Shape() {
        override fun contains(x: Float, y: Float): Boolean {
            if (x < l || x > r || y < t || y > b) return false
            val cx = x.coerceIn(l + corner, r - corner); val cy = y.coerceIn(t + corner, b - corner)
            return (x - cx) * (x - cx) + (y - cy) * (y - cy) <= corner * corner
        }
        override val anchor get() = (l + r) / 2 to (t + b) / 2
    }
    data class Poly(val pts: List<Pair<Float, Float>>) : Shape() {
        override fun contains(x: Float, y: Float): Boolean {
            var inside = false; var j = pts.lastIndex
            for (i in pts.indices) {
                val (xi, yi) = pts[i]; val (xj, yj) = pts[j]
                if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inside = !inside
                j = i
            }
            return inside
        }
        override val anchor get() = pts.sumOf { it.first.toDouble() }.toFloat() / pts.size to pts.sumOf { it.second.toDouble() }.toFloat() / pts.size
    }
}

/** One part of a picture. [ink] parts (eyes, mouths) are fixed dark details that cannot be filled. */
data class Part(val shape: Shape, val ink: Boolean = false)

class Page(val name: String, val parts: List<Part>) {
    /** The part a tap at (x, y) colours: the top-most fillable part under the finger (ink details pass the tap through). */
    fun hit(x: Float, y: Float): Int = parts.indices.reversed().firstOrNull { !parts[it].ink && parts[it].shape.contains(x, y) } ?: -1

    /** A point that really hits part [i] (its anchor if that is not covered by a part on top, else a nearby point). */
    fun pointFor(i: Int): Pair<Float, Float>? {
        val (ax, ay) = parts[i].shape.anchor
        if (hit(ax, ay) == i) return ax to ay
        for (r in 1..40) for (k in 0 until 16) {
            val a = k * Math.PI / 8; val x = ax + (r * cos(a)).toFloat(); val y = ay + (r * sin(a)).toFloat()
            if (x in 0f..100f && y in 0f..100f && hit(x, y) == i) return x to y
        }
        return null
    }

    val fillable get() = parts.indices.filter { !parts[it].ink }
}

private class Builder(val name: String) {
    val parts = ArrayList<Part>()
    fun oval(cx: Number, cy: Number, rx: Number, ry: Number = rx) { parts += Part(Shape.Ellipse(cx.toFloat(), cy.toFloat(), rx.toFloat(), ry.toFloat())) }
    fun box(l: Number, t: Number, r: Number, b: Number, c: Number = 0) { parts += Part(Shape.Box(l.toFloat(), t.toFloat(), r.toFloat(), b.toFloat(), c.toFloat())) }
    fun poly(vararg p: Number) { parts += Part(Shape.Poly(p.toList().chunked(2) { it[0].toFloat() to it[1].toFloat() })) }
    fun dot(cx: Number, cy: Number, r: Number) { parts += Part(Shape.Ellipse(cx.toFloat(), cy.toFloat(), r.toFloat(), r.toFloat()), ink = true) }
    fun mouth(cx: Number, cy: Number, w: Number, h: Number) { parts += Part(Shape.Ellipse(cx.toFloat(), cy.toFloat(), w.toFloat(), h.toFloat()), ink = true) }
    fun eyes(x1: Number, x2: Number, y: Number, r: Number = 2.2) { dot(x1, y, r); dot(x2, y, r) }
    fun sky() = box(0, 0, 100, 100)
    fun ground(y: Number) = box(0, y, 100, 100)
    fun build() = Page(name, parts)
}

private fun page(name: String, f: Builder.() -> Unit) = Builder(name).apply(f).build()

/** Sixteen original colouring pages, drawn from simple shapes. */
object Pages {
    val all: List<Page> = listOf(
        page("Happy Sun") {
            sky(); ground(82)
            for (k in 0 until 8) { val a = k * Math.PI / 4; val c = cos(a).toFloat(); val s = sin(a).toFloat()
                poly(45 + 28 * c - 5 * s, 42 + 28 * s + 5 * c, 45 + 42 * c, 42 + 42 * s, 45 + 28 * c + 5 * s, 42 + 28 * s - 5 * c) }
            oval(45, 42, 24); eyes(37, 53, 38); mouth(45, 51, 7, 3)
            oval(82, 22, 12, 7); oval(74, 25, 8, 6); oval(90, 26, 7, 5)
        },
        page("Little House") {
            sky(); ground(78); oval(14, 14, 8)
            box(20, 45, 80, 85); poly(14, 47, 50, 18, 86, 47)
            box(42, 60, 58, 85, 3); box(26, 52, 38, 64, 1); box(62, 52, 74, 64, 1)
            box(66, 22, 74, 36); oval(85, 88, 9, 5); oval(10, 88, 8, 5)
        },
        page("Smiley Fish") {
            sky(); oval(28, 85, 12, 5); oval(75, 88, 14, 5)
            poly(70, 50, 92, 32, 92, 68); oval(45, 50, 28, 20); poly(40, 31, 55, 20, 58, 33)
            oval(40, 55, 8, 6); dot(30, 45, 3); mouth(22, 54, 4, 2)
            oval(80, 15, 4); oval(88, 8, 3); oval(70, 20, 3)
        },
        page("Butterfly") {
            sky(); oval(28, 35, 20, 18); oval(72, 35, 20, 18); oval(32, 67, 15, 14); oval(68, 67, 15, 14)
            oval(28, 35, 8); oval(72, 35, 8); oval(32, 67, 6); oval(68, 67, 6)
            oval(50, 50, 6, 26); oval(50, 22, 7); eyes(47, 53, 21, 1.4); mouth(50, 25, 2.2, 1)
        },
        page("Big Flower") {
            sky(); ground(84)
            box(48, 50, 52, 90); oval(38, 72, 10, 5); oval(62, 66, 10, 5)
            for (k in 0 until 8) { val a = k * Math.PI / 4; oval(50 + (17 * cos(a)).toFloat(), 36 + (17 * sin(a)).toFloat(), 10) }
            oval(50, 36, 12); eyes(45, 55, 34, 1.8); mouth(50, 40, 3.5, 1.6)
        },
        page("Race Car") {
            sky(); ground(76)
            box(10, 50, 90, 70, 6); poly(28, 50, 38, 34, 66, 34, 76, 50)
            poly(41, 48, 46, 38, 54, 38, 54, 48); poly(58, 48, 58, 38, 64, 38, 70, 48)
            oval(28, 72, 10); oval(72, 72, 10); oval(28, 72, 4); oval(72, 72, 4); oval(88, 56, 3); box(10, 56, 16, 62)
        },
        page("Rocket") {
            sky(); oval(15, 20, 3); oval(85, 15, 2.5); oval(80, 75, 3); oval(20, 70, 2)
            poly(36, 70, 22, 88, 36, 82); poly(64, 70, 78, 88, 64, 82)
            box(36, 30, 64, 84, 8); poly(36, 34, 50, 8, 64, 34)
            oval(50, 48, 9); poly(40, 84, 50, 98, 60, 84)
        },
        page("Kitty") {
            sky(); ground(86)
            oval(50, 72, 24, 18); poly(70, 76, 90, 60, 92, 66, 74, 82)
            poly(30, 30, 34, 10, 46, 24); poly(70, 30, 66, 10, 54, 24)
            oval(50, 38, 22, 18); eyes(42, 58, 36, 2.6); mouth(50, 45, 3, 2); oval(50, 72, 10, 8)
        },
        page("Ice Cream") {
            sky(); poly(36, 50, 64, 50, 50, 94)
            oval(50, 42, 17, 13); oval(40, 30, 13, 11); oval(60, 30, 13, 11); oval(50, 18, 11, 10)
            oval(50, 8, 4); eyes(44, 56, 40, 1.8); mouth(50, 46, 3, 1.5)
        },
        page("Cupcake") {
            sky(); poly(28, 58, 72, 58, 66, 90, 34, 90)
            oval(50, 52, 26, 12); oval(50, 40, 20, 10); oval(50, 30, 12, 7); oval(50, 18, 5)
            eyes(42, 58, 74, 2); mouth(50, 81, 4, 2)
        },
        page("Apple Tree") {
            sky(); ground(80)
            box(44, 50, 56, 88); oval(50, 36, 30, 24); oval(30, 48, 14, 10); oval(70, 48, 14, 10)
            oval(38, 30, 5); oval(60, 26, 5); oval(56, 44, 5); oval(30, 46, 4); oval(72, 50, 4)
            oval(15, 90, 8, 4)
        },
        page("Sailboat") {
            sky(); box(0, 70, 100, 100); oval(18, 15, 9)
            poly(20, 66, 80, 66, 70, 80, 30, 80); box(48, 18, 52, 66)
            poly(52, 20, 52, 62, 78, 62); poly(48, 26, 48, 62, 26, 62); poly(52, 18, 64, 22, 52, 26)
            oval(80, 88, 10, 3); oval(20, 90, 10, 3)
        },
        page("Owl") {
            sky(); box(10, 82, 90, 88, 3)
            oval(50, 55, 28, 30); poly(26, 34, 30, 18, 42, 30); poly(74, 34, 70, 18, 58, 30)
            oval(50, 66, 16, 17); oval(39, 44, 10); oval(61, 44, 10); dot(39, 44, 4); dot(61, 44, 4)
            poly(46, 52, 54, 52, 50, 59); oval(40, 84, 5, 3); oval(60, 84, 5, 3)
        },
        page("Balloons") {
            sky(); ground(88)
            box(30, 58, 31, 92); box(50, 48, 51, 92); box(70, 60, 71, 92)
            oval(30, 42, 13, 16); oval(70, 44, 13, 16); oval(50, 30, 14, 18)
            poly(28, 58, 32, 58, 30, 61); poly(48, 48, 52, 48, 50, 51); poly(68, 60, 72, 60, 70, 63)
        },
        page("Snail") {
            sky(); ground(80)
            poly(10, 80, 18, 62, 30, 66, 88, 72, 92, 80); oval(55, 52, 24); oval(55, 52, 15); oval(55, 52, 7)
            box(18, 44, 21, 64); box(26, 44, 29, 66); oval(19, 42, 3); oval(28, 42, 3)
            dot(21, 70, 1.8); mouth(16, 74, 2.5, 1)
        },
        page("Turtle") {
            sky(); ground(80)
            oval(80, 58, 11, 9); oval(26, 80, 7, 5); oval(70, 80, 7, 5); poly(14, 66, 2, 70, 14, 74)
            oval(48, 60, 32, 22); oval(48, 58, 11, 9); oval(30, 60, 8, 7); oval(66, 60, 8, 7); oval(48, 44, 8, 5)
            dot(83, 55, 1.8); mouth(86, 61, 2.5, 1)
        },
    )

    /** Page number for "picture of the day". */
    fun daily(epochDay: Long) = (epochDay % all.size).toInt()
}

/** Fill choices: 0..17 crayon colours, then the magic fills. */
object Fills {
    const val NONE = -1
    const val RAINBOW = 100
    const val DOTS = 101
    const val STARS = 102
    val colors = longArrayOf(
        0xFFFF4D6D, 0xFFFF8A3D, 0xFFFFC233, 0xFFFFE45C, 0xFF8BE37A, 0xFF2ECC71, 0xFF26C6DA, 0xFF7FD8FF, 0xFF3D8BFF,
        0xFF5E5CE6, 0xFFA259FF, 0xFFFF8FB1, 0xFFB07A4F, 0xFF795548, 0xFFFFFFFF, 0xFFBDBDBD, 0xFF616161, 0xFF2B2140,
    )
    val magic = listOf(RAINBOW, DOTS, STARS)
    val all = colors.indices.toList() + magic

    fun encode(fills: IntArray) = fills.joinToString(",")
    fun decode(s: String, n: Int): IntArray {
        val v = s.split(",").mapNotNull { it.trim().toIntOrNull() }
        return if (v.size == n) v.toIntArray() else IntArray(n) { NONE }
    }
}
