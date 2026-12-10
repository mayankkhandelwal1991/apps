package com.mayank.honeyhive

import kotlin.math.*

class Place(val name: String, val emoji: String)

/** An idle honey business. Each place fills a pot in [time] seconds; helper bees empty it by themselves. */
class Hive {
    var honey = 5.0; var total = 0.0; var ever = 0.0
    var queens = 0
    val level = IntArray(N); val helper = BooleanArray(N); val clock = DoubleArray(N) { -1.0 }
    val goals = mutableSetOf<Int>()

    fun cost(i: Int) = 5 * 16.0.pow(i)
    fun time(i: Int) = 1.7.pow(i)
    fun boost() = (1 + queens * .10) * (1 + goals.size * .05)
    fun doubled(l: Int) = MILES.count { l >= it }
    fun nextMile(l: Int) = MILES.firstOrNull { it > l }
    fun payout(i: Int) = level[i] * .6 * 8.0.pow(i) * time(i) * 2.0.pow(doubled(level[i])) * boost()
    fun price(i: Int, count: Int): Double = cost(i) * G.pow(level[i]) * (G.pow(count) - 1) / (G - 1)
    fun canBuy(i: Int): Int = floor(ln(honey * (G - 1) / (cost(i) * G.pow(level[i])) + 1) / ln(G) + 1e-9).toInt().coerceAtLeast(0)
    fun helperPrice(i: Int) = cost(i) * 60
    fun open(i: Int) = i == 0 || level[i - 1] > 0
    fun rate() = (0 until N).filter { helper[it] }.sumOf { payout(it) / time(it) }

    fun buy(i: Int, count: Int): Boolean { if (count < 1 || !open(i)) return false; val p = price(i, count); if (p > honey) return false; honey -= p; level[i] += count; checkGoals(); return true }
    fun hire(i: Int): Boolean { if (helper[i] || level[i] == 0 || honey < helperPrice(i)) return false; honey -= helperPrice(i); helper[i] = true; return true }
    fun start(i: Int): Boolean { if (level[i] == 0 || clock[i] >= 0) return false; clock[i] = 0.0; return true }
    private fun earn(v: Double) { honey += v; total += v; ever += v }

    /** Returns how many pots were emptied. */
    fun step(dt: Double): Int {
        var pots = 0
        for (i in 0 until N) {
            if (level[i] == 0) continue
            if (clock[i] < 0) { if (helper[i]) clock[i] = 0.0 else continue }
            clock[i] += dt; val t = time(i)
            if (clock[i] >= t) { if (helper[i]) { val k = floor(clock[i] / t); earn(payout(i) * k); clock[i] -= k * t; pots += k.toInt() } else { earn(payout(i)); clock[i] = -1.0; pots++ } }
        }
        return pots
    }
    /** Honey made by helper bees while the game was closed (up to eight hours). */
    fun away(seconds: Double): Double { val v = rate() * seconds.coerceIn(0.0, 8 * 3600.0); earn(v); return v }

    fun newQueens() = floor(sqrt(total / 1e8)).toInt()
    /** Start again with a new queen: places reset, queens (+10% honey each) and goals stay. */
    fun swarm(): Boolean { val q = newQueens(); if (q < 1) return false; queens += q; honey = 5.0; total = 0.0; level.fill(0); helper.fill(false); clock.fill(-1.0); return true }

    /** Goal g: place g / 5 reaches GOALS[g % 5]. */
    fun checkGoals(): Int { var k = 0; for (g in 0 until N * GOALS.size) if (level[g / GOALS.size] >= GOALS[g % GOALS.size] && goals.add(g)) k++; return k }

    fun save() = listOf(honey, total, ever, queens, level.joinToString(","), helper.joinToString(",") { if (it) "1" else "0" }, goals.joinToString(",")).joinToString(";")
    companion object {
        const val N = 12; const val G = 1.09
        val MILES = listOf(25, 50, 100, 150, 200, 250, 300, 400, 500, 750, 1000)
        val GOALS = listOf(10, 50, 100, 250, 500)
        val PLACES = listOf(Place("Clover Patch", "🍀"), Place("Daisy Field", "🌼"), Place("Apple Orchard", "🍎"), Place("Sunflower Farm", "🌻"), Place("Candle Shop", "🕯️"), Place("Honey Bakery", "🥐"),
            Place("Tea House", "🍵"), Place("Sweet Factory", "🍬"), Place("Bee School", "🎓"), Place("Honey Hotel", "🏨"), Place("Honey Harbor", "🚢"), Place("Moon Garden", "🌙"))
        fun load(s: String): Hive = Hive().apply { runCatching {
            val p = s.split(";"); if (p.size < 7) return@runCatching
            honey = p[0].toDouble(); total = p[1].toDouble(); ever = p[2].toDouble(); queens = p[3].toInt()
            p[4].split(",").forEachIndexed { i, v -> level[i] = v.toInt() }; p[5].split(",").forEachIndexed { i, v -> helper[i] = v == "1" }
            if (p[6].isNotEmpty()) goals += p[6].split(",").map { it.toInt() } } }
        private val UNITS = listOf("", "K", "M", "B", "T", "aa", "bb", "cc", "dd", "ee", "ff", "gg", "hh", "ii", "jj")
        fun show(v: Double): String { if (v < 1000) return if (v < 10 && v != floor(v)) String.format(java.util.Locale.US, "%.1f", v) else floor(v).toInt().toString()
            val e = (floor(log10(v) / 3 + 1e-9).toInt()).coerceAtMost(UNITS.size - 1); return String.format(java.util.Locale.US, "%.2f", v / 1000.0.pow(e)) + UNITS[e] }
    }
}
