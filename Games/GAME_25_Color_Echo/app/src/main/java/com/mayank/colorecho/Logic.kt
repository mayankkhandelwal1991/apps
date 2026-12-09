package com.mayank.colorecho

import kotlin.random.Random

enum class Press { RIGHT, ROUND_DONE, ALL_DONE, WRONG, IGNORED }

class Level(val n: Int, val birds: Int, val target: Int, val noteMs: Long, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    val names = listOf("Ruby", "Sunny", "Leafy", "Bluebell", "Plum", "Peaches")
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 14 else n
        val birds = when { k <= 6 -> 3; k <= 15 -> 4; k <= 23 -> 5; else -> 6 }
        return Level(n, birds, target = minOf(10, 3 + (k - 1) / 3), noteMs = maxOf(380L, 720L - k * 12L), seed = if (n == DAILY) day * 197 + 13 else n * 2_053L)
    }
}

/** The birds sing the first [shown] notes of [tune]; the child echoes them. Each round adds one note. */
class Echo(val level: Level) {
    val tune: List<Int>
    var shown = 1; private set
    var at = 0; private set           // next note the child has to sing
    var mistakes = 0; private set
    var done = false; private set

    init {
        val r = Random(level.seed)
        val t = mutableListOf<Int>()
        repeat(level.target) { // no bird three times in a row: easier to hear, nicer to watch
            var b: Int
            do { b = r.nextInt(level.birds) } while (t.size >= 2 && t[t.size - 1] == b && t[t.size - 2] == b)
            t += b
        }
        tune = t
    }

    val round get() = tune.take(shown)

    fun press(bird: Int): Press {
        if (done || bird !in 0 until level.birds) return Press.IGNORED
        if (tune[at] != bird) { mistakes++; at = 0; return Press.WRONG }   // the same round is sung again
        at++
        if (at < shown) return Press.RIGHT
        at = 0
        if (shown >= level.target) { done = true; return Press.ALL_DONE }
        shown++
        return Press.ROUND_DONE
    }

    val stars get() = when { mistakes == 0 -> 3; mistakes <= 2 -> 2; else -> 1 }
}
