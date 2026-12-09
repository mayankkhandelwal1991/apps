package com.mayank.numberfrog

import kotlin.random.Random

enum class Mode { HOP, GUESS }

/** HOP: use jump cards to land exactly on the fly. GUESS: the frog will jump [jump]; tap where it lands. */
class Round(val mode: Mode, val start: Int, val target: Int, val cards: List<Int>, val jump: Int = target - start)

class Level(val n: Int, val max: Int, val rounds: List<Round>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 5
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 563 + 7 else n * 2_417L)
        val max = when { k <= 8 -> 10; k <= 18 -> 20; else -> 30 }
        val cards = when { k <= 4 -> listOf(1, 2); k <= 8 -> listOf(1, 2, 3); k <= 12 -> listOf(1, 2, 5); k <= 18 -> listOf(-1, 2, 5); k <= 24 -> listOf(-2, 1, 5, 10); else -> listOf(-5, -1, 3, 10) }
        val rounds = List(ROUNDS) { i ->
            val guess = k > 6 && i % 2 == 1
            if (guess) {
                val back = k > 12 && r.nextBoolean()
                val size = 2 + r.nextInt(if (max == 10) 5 else 8)
                val s = if (back) size + r.nextInt(max - size + 1) else r.nextInt(max - size + 1)
                Round(Mode.GUESS, s, if (back) s - size else s + size, emptyList())
            } else {
                var s: Int; var t: Int
                do { s = r.nextInt(max + 1); t = r.nextInt(max + 1) } while (kotlin.math.abs(t - s) < 2 || (cards.all { it > 0 } && t < s))
                Round(Mode.HOP, s, t, cards)
            }
        }
        return Level(n, max, rounds)
    }

    /** Fewest jumps from [from] to [to] using [cards] without leaving 0..[max]. */
    fun fewest(from: Int, to: Int, cards: List<Int>, max: Int): Int {
        val dist = IntArray(max + 1) { -1 }; dist[from] = 0
        val q = ArrayDeque(listOf(from))
        while (q.isNotEmpty()) { val x = q.removeFirst(); if (x == to) return dist[x]
            for (c in cards) { val y = x + c; if (y in 0..max && dist[y] < 0) { dist[y] = dist[x] + 1; q.add(y) } } }
        return -1
    }
}

enum class Hop { MOVED, CAUGHT, OFF_LINE, RIGHT, WRONG, IGNORED }

class Pond(val level: Level) {
    var round = 0; private set
    var frog = level.rounds[0].start; private set
    var jumps = 0; private set
    var extra = 0; private set           // jumps beyond the fewest, over all hop rounds
    var mistakes = 0; private set        // wrong guesses and jumps off the line
    val current get() = level.rounds.getOrNull(round)
    val done get() = round >= level.rounds.size

    fun jump(card: Int): Hop {
        val r = current ?: return Hop.IGNORED
        if (r.mode != Mode.HOP || card !in r.cards) return Hop.IGNORED
        val to = frog + card
        if (to !in 0..level.max) { mistakes++; return Hop.OFF_LINE }
        frog = to; jumps++
        if (frog != r.target) return Hop.MOVED
        extra += (jumps - Levels.fewest(r.start, r.target, r.cards, level.max)).coerceAtLeast(0)
        next(); return Hop.CAUGHT
    }

    fun guess(pad: Int): Hop {
        val r = current ?: return Hop.IGNORED
        if (r.mode != Mode.GUESS) return Hop.IGNORED
        if (pad != r.target) { mistakes++; return Hop.WRONG }
        frog = r.target; next(); return Hop.RIGHT
    }

    private fun next() { round++; jumps = 0; current?.let { frog = it.start } }

    val stars get() = (mistakes + extra / 2).let { when { it == 0 -> 3; it <= 2 -> 2; else -> 1 } }
}
