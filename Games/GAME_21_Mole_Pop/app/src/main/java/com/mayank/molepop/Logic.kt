package com.mayank.molepop

import kotlin.random.Random

/** MOLE = tap it; GOLD = a golden mole worth 3; HEDGEHOG = leave it alone (prickly!). */
enum class Kind { MOLE, GOLD, HEDGEHOG }

/** One pop: [hole] shows [kind] from [at] ms for [stay] ms (including rising and sinking). */
data class Pop(val id: Int, val at: Long, val hole: Int, val kind: Kind, val stay: Long) {
    fun up(now: Long) = now in at until at + stay
}

enum class Hit { MOLE, GOLD, PRICKLY, MISS }

class Level(val n: Int, val cols: Int, val rows: Int, val pops: List<Pop>) {
    val holes get() = cols * rows
    val length get() = pops.maxOf { it.at + it.stay } + 300
    val goal get() = pops.sumOf { when (it.kind) { Kind.MOLE -> 1; Kind.GOLD -> 3; Kind.HEDGEHOG -> 0 }.toInt() }
}

object Levels {
    const val COUNT = 30
    const val DAILY = 0

    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 15 else n
        val r = Random(if (n == DAILY) day * 271 + 9 else n * 3_571L)
        val (cols, rows) = when { k < 8 -> 2 to 3; k < 18 -> 3 to 3; else -> 3 to 4 }
        val count = minOf(32, 14 + k / 2)
        val stay = maxOf(850L, 1_900L - k * 40L)
        val gap = maxOf(380L, 1_050L - k * 25L)
        val pops = mutableListOf<Pop>()
        var t = 1_200L
        repeat(count) { i ->
            val busy = pops.filter { it.up(t) || it.up(t + stay) || it.at in t..t + stay }.map { it.hole }.toSet()
            val free = (0 until cols * rows).filter { it !in busy }
            val hole = free[r.nextInt(free.size)]
            val kind = when {
                k >= 5 && i > 2 && r.nextInt(100) < minOf(30, 10 + k) -> Kind.HEDGEHOG
                k >= 3 && r.nextInt(100) < 8 -> Kind.GOLD
                else -> Kind.MOLE
            }
            pops += Pop(i, t, hole, kind, if (kind == Kind.GOLD) stay * 3 / 4 else stay)
            // sometimes two at once in later levels
            t += if (k >= 10 && r.nextInt(100) < 25) gap / 3 else gap + r.nextLong(0, gap / 2)
        }
        return Level(n, cols, rows, pops)
    }
}

/** A round in progress. Time is given by the screen (ms since the round started). */
class Round(val level: Level) {
    private val hit = mutableSetOf<Int>()
    var score = 0; private set
    var prickles = 0; private set
    var moles = 0; private set

    /** What is up in each hole at [now] (and not yet tapped). */
    fun visible(now: Long): Map<Int, Pop> = level.pops.filter { it.up(now) && it.id !in hit }.associateBy { it.hole }

    fun tap(hole: Int, now: Long): Hit {
        val p = visible(now)[hole] ?: return Hit.MISS
        hit += p.id
        return when (p.kind) {
            Kind.MOLE -> { score += 1; moles++; Hit.MOLE }
            Kind.GOLD -> { score += 3; moles++; Hit.GOLD }
            Kind.HEDGEHOG -> { prickles++; score = maxOf(0, score - 1); Hit.PRICKLY }
        }
    }
    fun wasHit(id: Int) = id in hit
    fun over(now: Long) = now >= level.length
    /** Share of the possible points. */
    val stars get() = (score.toFloat() / level.goal).let { when { it >= .8f -> 3; it >= .5f -> 2; else -> 1 } }
}
