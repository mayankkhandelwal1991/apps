package com.mayank.spotthedifference

import kotlin.math.hypot
import kotlin.random.Random

/** One thing in a picture: kind (see Art.kt), centre (0..1), size (fraction of the width), colour index, mirrored. */
data class Elem(val kind: Int, val x: Float, val y: Float, val size: Float, val color: Int, val flip: Boolean = false)

enum class Change { COLOR, GONE, BIGGER, FLIP, EXTRA }

/** A difference: where it is (in picture units) and what changed. */
data class Diff(val x: Float, val y: Float, val r: Float, val change: Change)

class Pair2(val scene: Int, val left: List<Elem>, val right: List<Elem>, val diffs: List<Diff>)

object Kinds {
    const val COUNT = 12
    val names = listOf("tree", "flower", "cloud", "sun", "house", "car", "bird", "balloon", "fish", "boat", "butterfly", "mushroom")
    /** Kinds that look different when mirrored. */
    val asymmetric = setOf(5, 6, 8, 9)
    const val COLORS = 6
}

object Levels {
    const val COUNT = 40
    const val DAILY = 0
    const val SCENES = 6
    val sceneNames = listOf("Meadow", "Seaside", "Night Sky", "Snow Day", "Town", "Garden")
    /** Which kinds suit each scene (sky things are kept in the upper part by [layout]). */
    private val sceneKinds = listOf(
        listOf(0, 1, 2, 3, 4, 6, 10, 11, 7), listOf(2, 3, 9, 8, 6, 7, 1, 4), listOf(2, 4, 7, 0, 6, 11, 1, 5),
        listOf(0, 2, 4, 5, 6, 7, 3, 11), listOf(4, 5, 2, 3, 0, 7, 6, 1), listOf(1, 10, 11, 0, 6, 3, 2, 7),
    )
    private val sky = setOf(2, 3, 6, 7, 10)

    fun scene(n: Int, day: Long = 0) = if (n == DAILY) (day % SCENES).toInt() else (n - 1) % SCENES
    fun diffCount(n: Int) = if (n == DAILY) 5 else minOf(7, 3 + (n - 1) / 6)
    fun elemCount(n: Int) = if (n == DAILY) 11 else minOf(15, 8 + (n - 1) / 5)

    fun make(n: Int, day: Long = 0): Pair2 {
        val r = Random(if (n == DAILY) day * 131 + 5 else n * 104729L)
        val sc = scene(n, day); val kinds = sceneKinds[sc]
        val left = mutableListOf<Elem>()
        fun free(x: Float, y: Float, s: Float, list: List<Elem>) = list.none { hypot(it.x - x, it.y - y) < (it.size + s) * .58f }
        var tries = 0
        val want = elemCount(n)
        while (left.size < want && tries < 4_000) {
            tries++
            val k = kinds[r.nextInt(kinds.size)]; val s = .13f + r.nextFloat() * .07f
            val x = s / 2 + r.nextFloat() * (1 - s); val y = if (k in sky) .08f + r.nextFloat() * .3f else .45f + r.nextFloat() * (.5f - s / 2)
            if (free(x, y, s, left)) left += Elem(k, x, y, s, r.nextInt(Kinds.COLORS), k in Kinds.asymmetric && r.nextBoolean())
        }
        // pick the changes
        val right = left.toMutableList(); val diffs = mutableListOf<Diff>()
        val order = left.indices.shuffled(r).toMutableList()
        while (diffs.size < diffCount(n) && order.isNotEmpty()) {
            val i = order.removeAt(0); val e = left[i]
            val options = mutableListOf(Change.COLOR, Change.GONE, Change.BIGGER, Change.EXTRA)
            if (e.kind in Kinds.asymmetric) options += Change.FLIP
            when (options[r.nextInt(options.size)]) {
                Change.COLOR -> { right[i] = e.copy(color = (e.color + 1 + r.nextInt(Kinds.COLORS - 1)) % Kinds.COLORS); diffs += Diff(e.x, e.y, e.size * .6f, Change.COLOR) }
                Change.GONE -> { right[i] = e.copy(size = 0f); diffs += Diff(e.x, e.y, e.size * .6f, Change.GONE) }
                Change.BIGGER -> { right[i] = e.copy(size = e.size * 1.35f); diffs += Diff(e.x, e.y, e.size * .75f, Change.BIGGER) }
                Change.FLIP -> { right[i] = e.copy(flip = !e.flip); diffs += Diff(e.x, e.y, e.size * .6f, Change.FLIP) }
                Change.EXTRA -> { // a new thing in an empty spot of the right picture
                    var placed = false
                    repeat(300) {
                        if (placed) return@repeat
                        val k = kinds[r.nextInt(kinds.size)]; val s = .12f
                        val x = s / 2 + r.nextFloat() * (1 - s); val y = if (k in sky) .08f + r.nextFloat() * .3f else .45f + r.nextFloat() * (.5f - s / 2)
                        if (free(x, y, s, right.filter { it.size > 0 }) && diffs.none { hypot(it.x - x, it.y - y) < it.r + s * .6f }) {
                            right += Elem(k, x, y, s, r.nextInt(Kinds.COLORS)); diffs += Diff(x, y, s * .6f, Change.EXTRA); placed = true
                        }
                    }
                    if (!placed) order.add(i)          // try this element again with another change
                }
            }
        }
        return Pair2(sc, left, right.filter { it.size > 0 }, diffs)
    }
}

/** Finding the differences. */
class Spot(val pair: Pair2) {
    val found = BooleanArray(pair.diffs.size)
    var hints = 0; private set
    val done get() = found.all { it }

    /** A tap at (x, y) on either picture (fractions; [aspect] = width / height). Returns a newly found difference. */
    fun tap(x: Float, y: Float, aspect: Float = 1f): Int? {
        fun d(i: Int) = hypot(pair.diffs[i].x - x, (pair.diffs[i].y - y) / aspect)
        val i = pair.diffs.indices.filter { !found[it] && d(it) <= maxOf(pair.diffs[it].r, .07f) * 1.15f }.minByOrNull { d(it) } ?: return null
        found[i] = true; return i
    }
    fun hint(): Int? { val i = pair.diffs.indices.firstOrNull { !found[it] } ?: return null; hints++; return i }
    val stars get() = when (hints) { 0 -> 3; 1 -> 2; else -> 1 }
}
