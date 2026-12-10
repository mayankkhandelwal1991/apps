package com.mayank.macaronstacks

import kotlin.random.Random

/** Plates on a honeycomb table. Piles run bottom to top. Touching piles with the same top flavour slide together;
 *  ten of one flavour on top are boxed up. */
class Table(val n: Int, day: Long = 0) {
    private val k = if (n == 0) 90 else n
    private val r = Random(if (n == 0) day * 379 + 7 else n * 4_111L)
    val cols = (4 + k / 100).coerceAtMost(5); val rows = (4 + k / 70).coerceAtMost(6)
    val flavours = (3 + k / 45).coerceAtMost(7)
    val goal = (20 + k).coerceAtMost(200) / 10 * 10
    val shut: Set<Int>                     // places with a flower vase on them
    val plates = Array(cols * rows) { mutableListOf<Int>() }
    val tray = arrayOfNulls<List<Int>>(3)
    var boxed = 0; private set
    var placed = 0; private set
    val par = goal / 3 + 6

    init {
        shut = plates.indices.shuffled(r).take((k % 10) / 3).toSet()
        val warm = plates.indices.filter { it !in shut }.shuffled(r).take((1 + k / 25).coerceAtMost(6))
        for (c in warm) plates[c] += pile(null)
        while (step() != null) Unit
        deal()
    }
    val won get() = boxed >= goal
    val lost get() = !won && plates.indices.none { it !in shut && plates[it].isEmpty() }
    val stars get() = when { !won -> 0; placed <= par -> 3; placed <= par * 3 / 2 -> 2; else -> 1 }

    private fun pile(like: Int?): List<Int> {
        val a = like ?: r.nextInt(flavours); val b = r.nextInt(flavours); val size = 3 + r.nextInt(3)
        val low = if (r.nextInt(3) == 0) 0 else 1 + r.nextInt(size - 1)
        return List(size) { if (it < low) b else a }
    }
    /** Most new piles are topped with a flavour already showing on the table, so there is usually a good move. */
    private fun deal() { for (i in 0..2) { val tops = plates.filter { it.isNotEmpty() }.map { it.last() }; tray[i] = pile(if (tops.isNotEmpty() && r.nextInt(10) < 7) tops.random(r) else null) } }

    fun near(c: Int): List<Int> {
        val x = c % cols; val y = c / cols; val s = if (y % 2 == 1) 0 else -1
        return listOf(x - 1 to y, x + 1 to y, x + s to y - 1, x + s + 1 to y - 1, x + s to y + 1, x + s + 1 to y + 1).filter { (a, b) -> a in 0 until cols && b in 0 until rows }.map { (a, b) -> b * cols + a }.filter { it !in shut }
    }
    private fun run(p: List<Int>) = p.takeLastWhile { it == p.last() }.size
    private fun layers(p: List<Int>) = p.zipWithNext().count { (a, b) -> a != b } + 1

    fun place(i: Int, c: Int): Boolean {
        val p = tray[i] ?: return false
        if (won || lost || c in shut || plates[c].isNotEmpty()) return false
        plates[c] += p; tray[i] = null; placed++
        return true
    }
    /** One slide or one boxing; null when the table is calm. Returns the plates that changed. Each slide leaves
     *  one layer fewer on the table, so it always comes to rest. */
    fun step(): List<Int>? {
        for (c in plates.indices) { val p = plates[c]; if (p.isNotEmpty() && run(p) >= BOX) { val m = run(p); repeat(m) { p.removeAt(p.lastIndex) }; boxed += m; return listOf(c) } }
        var best: Pair<Int, Int>? = null; var top = Int.MIN_VALUE
        for (a in plates.indices) if (plates[a].isNotEmpty()) for (b in near(a)) if (plates[b].isNotEmpty() && plates[a].last() == plates[b].last()) {
            val v = layers(plates[a]) * 20 - layers(plates[b]) * 20 + run(plates[b]) - run(plates[a])     // mixed piles give, plain piles take
            if (v > top) { top = v; best = a to b }
        }
        val (a, b) = best ?: return null
        val m = run(plates[a]); repeat(m) { plates[b] += plates[a].removeAt(plates[a].lastIndex) }
        return listOf(a, b)
    }
    fun rest() { if (tray.all { it == null }) deal() }
    fun play(i: Int, c: Int): Boolean { if (!place(i, c)) return false; while (step() != null) Unit; rest(); return true }
    /** A helper: clears the tallest pile. */
    fun spoon() { plates.maxByOrNull { it.size }?.clear() }

    companion object { const val BOX = 10; const val PER = 30; const val WORLDS = 8; const val COUNT = PER * WORLDS }
}
/** A sensible move: try every one and keep the calmest table. Used by tests. */
fun Table.bestMove(): Pair<Int, Int> {
    val free = plates.indices.filter { it !in shut && plates[it].isEmpty() }
    var best = -1 to -1; var top = -1e9
    for (i in 0..2) { val t = tray[i] ?: continue
        for (c in free) {
            val same = near(c).filter { plates[it].isNotEmpty() && plates[it].last() == t.last() }
            val s = same.sumOf { 10.0 + plates[it].takeLastWhile { f -> f == t.last() }.size } + (if (same.isEmpty()) near(c).count { plates[it].isEmpty() } * .5 else 0.0) - (if (t.first() == t.last()) 0 else 2) - near(c).count { plates[it].isNotEmpty() && it !in same } * .3 + (t.first().let { b -> near(c).count { p -> plates[p].isNotEmpty() && b != t.last() && plates[p].last() == b } }) * 3
            if (s > top) { top = s; best = i to c }
        } }
    return best
}
