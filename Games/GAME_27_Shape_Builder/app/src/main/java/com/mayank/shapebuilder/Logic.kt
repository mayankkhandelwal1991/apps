package com.mayank.shapebuilder

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Shapes, in grid units. [sym] = how many quarter turns bring the shape back to itself (1 = any turn). */
enum class Kind(val w: Int, val h: Int, val sym: Int) {
    SQUARE(2, 2, 1), TRI(2, 2, 4), RECT(4, 2, 2), CIRCLE(2, 2, 1), SEMI(4, 2, 4), ROOF(4, 2, 4);

    /** Outline points around the centre at quarter-turn [rot] (clockwise, y down). */
    fun points(rot: Int): List<Pair<Float, Float>> {
        val base: List<Pair<Float, Float>> = when (this) {
            SQUARE -> listOf(-1f to -1f, 1f to -1f, 1f to 1f, -1f to 1f)
            TRI -> listOf(-1f to -1f, -1f to 1f, 1f to 1f)
            RECT -> listOf(-2f to -1f, 2f to -1f, 2f to 1f, -2f to 1f)
            ROOF -> listOf(-2f to 1f, 0f to -1f, 2f to 1f)
            CIRCLE -> (0 until 28).map { val a = it * 2 * PI / 28; cos(a).toFloat() to sin(a).toFloat() }
            SEMI -> (0..20).map { val a = PI + it * PI / 20; (2 * cos(a)).toFloat() to (1 + 2 * sin(a)).toFloat() }
        }
        var p = base
        repeat(((rot % 4) + 4) % 4) { p = p.map { (x, y) -> -y to x } }
        return p
    }
    fun same(a: Int, b: Int) = ((a - b) % sym + sym) % sym == 0
}

class Slot(val kind: Kind, val x: Float, val y: Float, val rot: Int)
class Picture(val name: String, val slots: List<Slot>)

enum class Place { PLACED, DONE, TURN, WRONG, TAKEN, IGNORED }

object Pictures {
    const val W = 12; const val H = 11
    private fun s(k: Kind, x: Number, y: Number, r: Int = 0) = Slot(k, x.toFloat(), y.toFloat(), r)
    val all = listOf(
        Picture("House", listOf(s(Kind.ROOF, 5, 4), s(Kind.SQUARE, 4, 6), s(Kind.SQUARE, 6, 6), s(Kind.RECT, 5, 8), s(Kind.CIRCLE, 10, 2))),
        Picture("Rocket", listOf(s(Kind.ROOF, 6, 2), s(Kind.RECT, 6, 5, 1), s(Kind.TRI, 4, 6, 3), s(Kind.TRI, 8, 6, 0), s(Kind.SEMI, 6, 8, 2))),
        Picture("Tree", listOf(s(Kind.ROOF, 6, 3), s(Kind.ROOF, 6, 5), s(Kind.SQUARE, 6, 7), s(Kind.RECT, 6, 9), s(Kind.CIRCLE, 2, 2))),
        Picture("Boat", listOf(s(Kind.SEMI, 6, 8, 2), s(Kind.TRI, 7, 6, 0), s(Kind.TRI, 5, 6, 3), s(Kind.CIRCLE, 10, 2))),
        Picture("Fish", listOf(s(Kind.SEMI, 5, 5, 0), s(Kind.SEMI, 5, 7, 2), s(Kind.ROOF, 8, 6, 3), s(Kind.CIRCLE, 10, 2))),
        Picture("Car", listOf(s(Kind.RECT, 6, 7), s(Kind.SQUARE, 6, 5), s(Kind.TRI, 8, 5, 0), s(Kind.CIRCLE, 5, 9), s(Kind.CIRCLE, 7, 9))),
        Picture("Robot", listOf(s(Kind.SQUARE, 6, 3), s(Kind.RECT, 6, 5), s(Kind.RECT, 6, 7), s(Kind.SQUARE, 5, 9), s(Kind.SQUARE, 7, 9))),
        Picture("Bird", listOf(s(Kind.CIRCLE, 4, 4), s(Kind.SEMI, 6, 6, 2), s(Kind.TRI, 7, 4, 3), s(Kind.TRI, 2, 4, 1), s(Kind.TRI, 9, 5, 0))),
        Picture("Castle", listOf(s(Kind.ROOF, 3, 4), s(Kind.ROOF, 9, 4), s(Kind.RECT, 3, 7, 1), s(Kind.RECT, 9, 7, 1), s(Kind.SQUARE, 6, 6), s(Kind.RECT, 6, 8))),
        Picture("Butterfly", listOf(s(Kind.CIRCLE, 6, 3), s(Kind.RECT, 6, 6, 1), s(Kind.TRI, 4, 5, 3), s(Kind.TRI, 8, 5, 0), s(Kind.TRI, 4, 7, 2), s(Kind.TRI, 8, 7, 1))),
    )
}

class Level(val n: Int, val picture: Int, val turned: Boolean, val outlines: Boolean, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level =
        if (n == DAILY) Level(n, (day % Pictures.all.size).toInt(), turned = true, outlines = true, seed = day * 389 + 5)
        else Level(n, (n - 1) % Pictures.all.size, turned = n > 10, outlines = n <= 20, seed = n * 4_241L)
}

class Piece(val id: Int, val kind: Kind, var rot: Int) { var slot: Int = -1 }

/** The tray pieces (one per slot, shuffled; turned on later levels) and the outline to fill. */
class Build(val level: Level) {
    val picture = Pictures.all[level.picture]
    val slots = picture.slots
    val pieces: List<Piece>
    var mistakes = 0; private set
    var turns = 0; private set

    init {
        val r = Random(level.seed)
        pieces = slots.shuffled(r).mapIndexed { i, s ->
            val off = if (level.turned && s.kind.sym > 1) 1 + r.nextInt(s.kind.sym - 1) else 0
            Piece(i, s.kind, (s.rot + off) % 4)
        }
    }

    val done get() = pieces.all { it.slot >= 0 }
    fun free(slot: Int) = pieces.none { it.slot == slot }

    fun turn(p: Piece) { if (p.slot < 0) { p.rot = (p.rot + 1) % 4; turns++ } }

    fun place(p: Piece, slot: Int): Place {
        if (p.slot >= 0 || slot !in slots.indices) return Place.IGNORED
        if (!free(slot)) return Place.TAKEN
        val s = slots[slot]
        if (s.kind != p.kind) { mistakes++; return Place.WRONG }
        if (!s.kind.same(p.rot, s.rot)) return Place.TURN
        p.slot = slot
        return if (done) Place.DONE else Place.PLACED
    }

    /** The slot of the right shape nearest to grid point (x, y): where a dropped piece goes. */
    fun nearest(x: Float, y: Float, maxDist: Float = 2.2f): Int? = slots.indices.filter { free(it) }
        .minByOrNull { (slots[it].x - x).let { d -> d * d } + (slots[it].y - y).let { d -> d * d } }
        ?.takeIf { val s = slots[it]; (s.x - x) * (s.x - x) + (s.y - y) * (s.y - y) <= maxDist * maxDist }

    /** For tests and hints: a free slot for [p] and how many turns it needs. */
    fun fit(p: Piece): Pair<Int, Int> {
        fun need(i: Int): Int { val s = slots[i]; return if (s.kind.same(p.rot, s.rot)) 0 else ((s.rot - p.rot) % 4 + 4) % 4 }
        val i = slots.indices.filter { free(it) && slots[it].kind == p.kind }.minBy { need(it) }
        return i to need(i)
    }

    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
