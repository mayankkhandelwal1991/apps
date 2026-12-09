package com.mayank.littlegarden

import kotlin.random.Random

enum class Crop(val emoji: String, val one: String, val many: String) {
    CARROT("🥕", "carrot", "carrots"), TOMATO("🍅", "tomato", "tomatoes"), SUNFLOWER("🌻", "sunflower", "sunflowers"),
    STRAWBERRY("🍓", "strawberry", "strawberries"), PUMPKIN("🎃", "pumpkin", "pumpkins"), CORN("🌽", "corn cob", "corn cobs");
    fun count(k: Int) = "$k ${if (k == 1) one else many}"
}
/** What a growing plant needs next. BUG = a ladybird to shoo away with the hand. */
enum class Need { WATER, SUN, BUG }

sealed class Tool {
    data class Seed(val crop: Crop) : Tool()
    data object Water : Tool()
    data object Sun : Tool()
    data object Hand : Tool()
}

enum class Result { PLANTED, GREW, RIPE, PICKED, WRONG, NOTHING }

/** A patch of soil. Stages: 0 seed, 1 sprout, 2 leafy, 3 budding, 4 ripe. Each stage up needs one [Need]. */
class Plot {
    var crop: Crop? = null; private set
    var stage = 0; private set
    private var needs: List<Need> = emptyList()
    val ripe get() = crop != null && stage >= 4
    val need: Need? get() = if (crop == null || ripe) null else needs[stage]
    internal fun plant(c: Crop, n: List<Need>) { crop = c; stage = 0; needs = n }
    internal fun grow() { stage++ }
    internal fun clear() { crop = null; stage = 0; needs = emptyList() }
}

class Level(val n: Int, val plots: Int, val crops: List<Crop>, val order: Map<Crop, Int>, val bugs: Boolean, val readThePlant: Boolean, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0

    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 14 else n
        val seed = if (n == DAILY) day * 389 + 7 else n * 7_919L
        val r = Random(seed)
        val crops = Crop.entries.take(minOf(6, 2 + (k - 1) / 5))
        val total = minOf(8, 2 + (k - 1) / 4)
        val kinds = crops.shuffled(r).take(minOf(crops.size, 1 + (total + 1) / 3))
        val order = LinkedHashMap<Crop, Int>(); repeat(total) { i -> val c = kinds[i % kinds.size]; order[c] = (order[c] ?: 0) + 1 }
        return Level(n, minOf(6, 3 + (k - 1) / 8), crops, order, bugs = k >= 6, readThePlant = k >= 16, seed = seed)
    }
}

/** The whole garden: plots, a basket, mistakes. */
class Garden(val level: Level) {
    val plots = List(level.plots) { Plot() }
    val basket = LinkedHashMap<Crop, Int>()
    var mistakes = 0; private set
    private var planted = 0
    private val r = Random(level.seed + 1)

    val done get() = level.order.all { (c, k) -> (basket[c] ?: 0) >= k }
    fun wanted(c: Crop) = (level.order[c] ?: 0) - (basket[c] ?: 0)

    private fun needsFor(): List<Need> {
        val pool = if (level.bugs) listOf(Need.WATER, Need.SUN, Need.BUG) else listOf(Need.WATER, Need.SUN)
        // always starts with water (a seed needs water first), never the same need twice in a row
        val out = mutableListOf(Need.WATER)
        while (out.size < 4) out += pool.filter { it != out.last() }.random(r)
        return out
    }

    fun use(tool: Tool, i: Int): Result {
        val p = plots.getOrNull(i) ?: return Result.NOTHING
        return when (tool) {
            is Tool.Seed -> if (p.crop == null) { p.plant(tool.crop, needsFor()); planted++; Result.PLANTED } else Result.NOTHING
            else -> when {
                p.crop == null -> Result.NOTHING
                p.ripe -> if (tool == Tool.Hand) { val c = p.crop!!; basket[c] = (basket[c] ?: 0) + 1; p.clear(); Result.PICKED } else { mistakes++; Result.WRONG }
                matches(tool, p.need!!) -> { p.grow(); if (p.ripe) Result.RIPE else Result.GREW }
                else -> { mistakes++; Result.WRONG }
            }
        }
    }
    private fun matches(t: Tool, n: Need) = (t == Tool.Water && n == Need.WATER) || (t == Tool.Sun && n == Need.SUN) || (t == Tool.Hand && n == Need.BUG)
    fun toolFor(n: Need): Tool = when (n) { Need.WATER -> Tool.Water; Need.SUN -> Tool.Sun; Need.BUG -> Tool.Hand }

    val stars get() = when { mistakes <= 1 -> 3; mistakes <= 4 -> 2; else -> 1 }
}
