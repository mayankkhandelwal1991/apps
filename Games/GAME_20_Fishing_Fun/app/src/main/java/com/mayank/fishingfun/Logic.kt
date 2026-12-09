package com.mayank.fishingfun

import kotlin.random.Random

enum class Pattern(val word: String) { PLAIN("plain"), STRIPES("striped"), SPOTS("spotty") }

object Colors { val names = listOf("red", "yellow", "green", "blue", "purple", "orange") }

/** A fish (or, with [boot], an old boot). Lane 0..4 from the top, [speed] lane-widths per loop, [dir] ±1. */
data class Fish(val id: Int, val color: Int, val pattern: Pattern, val big: Boolean, val lane: Int, val speed: Float, val phase: Float, val dir: Int, val boot: Boolean = false) {
    /** Horizontal position 0..1 (wraps) at loop time [t] 0..1. */
    fun x(t: Float) = (((phase + dir * speed * t) % 1f) + 1f) % 1f
}

/** What the order card asks for; null fields mean "any". */
data class Want(val color: Int?, val pattern: Pattern?, val big: Boolean?, val count: Int) {
    fun matches(f: Fish) = !f.boot && (color == null || f.color == color) && (pattern == null || f.pattern == pattern) && (big == null || f.big == big)
    fun words(k: Int = count): String {
        val parts = listOfNotNull(big?.let { if (it) "big" else "little" }, color?.let { Colors.names[it] }, pattern?.takeIf { it != Pattern.PLAIN }?.word)
        return "$k ${(parts + "fish").joinToString(" ")}"
    }
}

enum class Catch { GOOD, NOT_NEEDED, BOOT, NONE }

class Level(val n: Int, val wants: List<Want>, val pondSize: Int, val boots: Boolean, val speed: Float, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0

    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val seed = if (n == DAILY) day * 613 + 11 else n * 6_151L
        val r = Random(seed)
        val kinds = minOf(3, 1 + (k - 1) / 6)
        val colors = (0 until 6).shuffled(r)
        val wants = List(kinds) { i ->
            val cnt = 1 + r.nextInt(if (k < 4) 2 else 3)
            when {
                k <= 10 -> Want(colors[i], null, null, cnt)                                  // colours
                k <= 20 -> if (i % 2 == 0) Want(null, Pattern.entries[1 + i / 2 % 2], null, cnt) else Want(colors[i], null, null, cnt)   // patterns
                else -> Want(colors[i], null, i % 2 == 0, cnt)                               // size + colour
            }
        }
        return Level(n, wants, minOf(10, 5 + k / 5), boots = k >= 4, speed = .08f + minOf(k, 30) * .006f, seed = seed)
    }
}

/** The pond: fish swim in lanes, the child catches them one at a time. */
class Pond(val level: Level) {
    private val r = Random(level.seed + 3)
    private var nextId = 0
    val fish = mutableListOf<Fish>()
    val got = IntArray(level.wants.size)
    var mistakes = 0; private set
    val done get() = level.wants.indices.all { got[it] >= level.wants[it].count }
    fun left(i: Int) = level.wants[i].count - got[i]

    init { repeat(level.pondSize) { fish += spawn() } ; topUp() }

    private fun spawn(want: Want? = null, boot: Boolean = false): Fish {
        val lanes = (0 until 5).toList()
        val lane = lanes.minByOrNull { l -> fish.count { it.lane == l } * 10 + r.nextInt(5) }!!
        val pat = want?.pattern ?: if (level.n in 11..20 || level.n == Levels.DAILY) Pattern.entries[r.nextInt(3)] else Pattern.PLAIN
        // start where this lane is emptiest, so fish do not begin on top of each other
        val others = fish.filter { it.lane == lane }.map { it.phase }
        fun gap(x: Float) = others.minOfOrNull { o -> val d = kotlin.math.abs(o - x); minOf(d, 1 - d) } ?: 1f
        val jitter = r.nextFloat()
        val phase = List(24) { (it + jitter) / 24f }.maxBy { gap(it) }
        val f = Fish(nextId++, want?.color ?: r.nextInt(6), pat, want?.big ?: (level.n > 20 && r.nextBoolean()), lane,
            level.speed * (.7f + r.nextFloat() * .6f), phase, if (r.nextBoolean()) 1 else -1, boot)
        return f
    }
    /** Keeps at least one more fish of each still-wanted kind than needed (so there is always a choice) and one boot. */
    private fun topUp() {
        for ((i, w) in level.wants.withIndex()) {
            while (fish.count { w.matches(it) } < minOf(left(i) + 1, 3) && left(i) > 0) fish += spawn(w)
        }
        if (level.boots && fish.none { it.boot }) fish += spawn(boot = true)
    }

    fun wantIndex(f: Fish) = level.wants.indices.firstOrNull { level.wants[it].matches(f) && left(it) > 0 }

    fun catch(id: Int): Catch {
        val f = fish.firstOrNull { it.id == id } ?: return Catch.NONE
        if (f.boot) { fish.remove(f); mistakes++; topUp(); return Catch.BOOT }
        val i = wantIndex(f) ?: run { mistakes++; return Catch.NOT_NEEDED }   // let go: the fish stays in the pond
        got[i]++; fish.remove(f); fish += spawn(); topUp()
        return Catch.GOOD
    }
    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
