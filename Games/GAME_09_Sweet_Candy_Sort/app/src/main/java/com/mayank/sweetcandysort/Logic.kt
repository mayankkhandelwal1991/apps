package com.mayank.sweetcandysort

import kotlin.random.Random

/** Candy colours; each also has its own shape so colour is never the only clue. -1 = rainbow (fits any jar). */
object Candies {
    const val RAINBOW = -1
    val names = listOf("Strawberry swirl", "Lemon star", "Apple wrap", "Blueberry heart", "Grape pop")
}

data class Level(val jars: List<Int>, val perJar: Int, val speed: Float, val spawnEvery: Float, val rainbow: Float)

object Levels {
    const val COUNT = 30
    const val DAILY = 0

    fun level(n: Int, day: Long = 0): Level {
        val lv = if (n == DAILY) 14 else n
        val r = Random(if (n == DAILY) day * 17 + 5 else n * 31L)
        val count = when { lv <= 5 -> 2; lv <= 15 -> 3; else -> 4 }
        val jars = (0 until 5).shuffled(r).take(count)
        return Level(
            jars = jars,
            perJar = 3 + (lv - 1) / 6,
            speed = .085f + lv * .004f,                 // belt lengths per second
            spawnEvery = (2.3f - lv * .03f).coerceAtLeast(1.3f),
            rainbow = if (lv >= 10) .08f else 0f,
        )
    }

    fun stars(slips: Int) = when { slips == 0 -> 3; slips <= 3 -> 2; else -> 1 }
}

class Candy(val id: Int, val color: Int) {
    var x = 0f                 // 0 = enters on the left, 1 = falls off on the right
    var held = false
}

/**
 * The conveyor belt. Nothing can be lost: a candy that rolls off the end comes round again later, a candy put in
 * the wrong jar hops back onto the belt. Misses and wrong jars are only counted for the stars.
 */
class Belt(val level: Level, seed: Int = 1) {
    private val r = Random(seed)
    val candies = mutableListOf<Candy>()
    val filled = IntArray(level.jars.size)
    var misses = 0; private set
    var wrongs = 0; private set
    private var nextId = 0
    private var timer = level.spawnEvery * .6f

    enum class Drop { OK, WRONG, FULL }
    data class Events(val spawned: Int = 0, val fellOff: Int = 0)

    val finished get() = filled.all { it >= level.perJar }
    val slips get() = misses + wrongs
    fun jarOf(color: Int) = level.jars.indexOf(color)
    private fun needed(color: Int): Int {
        val j = jarOf(color); if (j < 0) return 0
        return level.perJar - filled[j] - candies.count { it.color == color }
    }

    private fun spawn(): Candy? {
        val wanted = level.jars.filter { needed(it) > 0 }
        if (wanted.isEmpty()) return null
        val color = if (r.nextFloat() < level.rainbow) Candies.RAINBOW else wanted[r.nextInt(wanted.size)]
        return Candy(nextId++, color).also { candies += it }
    }

    fun step(dt: Float): Events {
        if (finished) return Events()
        var spawned = 0; var fell = 0
        timer -= dt
        val crowded = candies.any { !it.held && it.x < .16f }
        if (timer <= 0f && !crowded) { if (spawn() != null) spawned++; timer = level.spawnEvery }
        val gone = mutableListOf<Candy>()
        for (c in candies) if (!c.held) {
            c.x += level.speed * dt
            if (c.x >= 1f) { gone += c; if (c.color == Candies.RAINBOW || jarOf(c.color).let { it >= 0 && filled[it] < level.perJar }) { misses++; fell++ } }
        }
        candies -= gone.toSet()
        return Events(spawned, fell)
    }

    fun find(id: Int) = candies.firstOrNull { it.id == id }
    fun hold(id: Int) { find(id)?.held = true }
    fun release(id: Int) { find(id)?.held = false }

    fun drop(id: Int, jar: Int): Drop {
        val c = find(id) ?: return Drop.WRONG
        c.held = false
        if (filled[jar] >= level.perJar) return Drop.FULL
        if (c.color != Candies.RAINBOW && c.color != level.jars[jar]) { wrongs++; return Drop.WRONG }
        filled[jar]++; candies -= c
        return Drop.OK
    }

    val stars get() = Levels.stars(slips)
}
