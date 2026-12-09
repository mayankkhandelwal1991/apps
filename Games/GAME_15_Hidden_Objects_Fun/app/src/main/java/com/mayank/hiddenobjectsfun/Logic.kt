package com.mayank.hiddenobjectsfun

import kotlin.math.hypot
import kotlin.random.Random

/** The things that can be hidden. The index is the drawing (see Items.kt). */
object Things {
    val names = listOf("Ball", "Star", "Duck", "Key", "Apple", "Teddy", "Car", "Shoe", "Cup", "Book", "Clock", "Umbrella",
        "Kite", "Sock", "Crayon", "Bell", "Fish", "Flower", "Hat", "Balloon")
    val COUNT = names.size
}

/** One placed thing: kind, centre (0..1 of the scene), size (fraction of scene width), tilt in degrees. */
data class Placed(val kind: Int, val x: Float, val y: Float, val size: Float, val tilt: Float)

object Levels {
    const val COUNT = 40
    const val DAILY = 0
    const val SCENES = 8
    val sceneNames = listOf("Bedroom", "Kitchen", "Garden", "Beach", "Toy Shop", "Forest", "Space", "Under the Sea")

    fun scene(n: Int, day: Long = 0) = if (n == DAILY) (day % SCENES).toInt() else (n - 1) % SCENES
    /** How many to find: 4 at first, up to 10. */
    fun targets(n: Int) = if (n == DAILY) 7 else minOf(10, 4 + (n - 1) / 4)
    /** Other things lying around to make it harder. */
    fun decoys(n: Int) = if (n == DAILY) 10 else minOf(16, 5 + (n - 1) / 3)
    /** Things get smaller as levels go on. */
    fun size(n: Int) = if (n == DAILY) .12f else maxOf(.085f, .15f - (n - 1) * .0018f)

    /** Places targets and decoys without overlaps, inside the scene (top band kept clear for the sky / wall top). */
    fun layout(n: Int, day: Long = 0): Pair<List<Placed>, List<Placed>> {
        val r = Random(if (n == DAILY) day * 31 + 7 else n * 7919L)
        val kinds = (0 until Things.COUNT).shuffled(r)
        val t = targets(n); val dc = decoys(n); val s = size(n)
        val spots = mutableListOf<Placed>()
        var tries = 0
        while (spots.size < t + dc && tries < 5_000) {
            tries++
            val sz = s * (if (spots.size < t) 1f else r.nextFloat() * .4f + .8f)
            val x = r.nextFloat() * (1 - 2 * sz) + sz; val y = r.nextFloat() * (.84f - 2 * sz) + sz + .12f
            if (spots.any { hypot(it.x - x, it.y - y) < (it.size + sz) * .62f }) continue
            // targets are unique kinds; decoys reuse the other kinds (never a target kind, so a find is never ambiguous)
            val kind = if (spots.size < t) kinds[spots.size] else kinds[t + (spots.size - t) % (Things.COUNT - t)]
            spots += Placed(kind, x, y, sz, (r.nextFloat() - .5f) * 50f)
        }
        return spots.take(t) to spots.drop(t)
    }

    /** Stars from hints used: none = 3, one = 2, more = 1. */
    fun stars(hints: Int) = when (hints) { 0 -> 3; 1 -> 2; else -> 1 }
}

/** A round of finding. */
class Hunt(val targets: List<Placed>, val decoys: List<Placed>) {
    val found = BooleanArray(targets.size)
    var hints = 0; private set
    val done get() = found.all { it }

    /** A tap at (x, y) (fractions of the scene; [aspect] = width / height): returns the index of a newly found target, or
     *  null. Generous hit area for small fingers. Distances are measured in scene widths. */
    fun tap(x: Float, y: Float, aspect: Float = 1f): Int? {
        fun d(it: Int) = hypot(targets[it].x - x, (targets[it].y - y) / aspect)
        val i = targets.indices.filter { !found[it] && d(it) <= targets[it].size * .75f }.minByOrNull { d(it) } ?: return null
        found[i] = true
        return i
    }

    /** Picks one not-yet-found target to show, and counts the hint. */
    fun hint(): Int? { val i = targets.indices.firstOrNull { !found[it] } ?: return null; hints++; return i }
    val stars get() = Levels.stars(hints)
}
