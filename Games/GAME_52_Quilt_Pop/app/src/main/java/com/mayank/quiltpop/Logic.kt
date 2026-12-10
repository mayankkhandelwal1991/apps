package com.mayank.quiltpop

import kotlin.random.Random

/** A patch of cloth: cells as (x, y) from its top-left corner. */
class Patch(val cells: List<Pair<Int, Int>>, val color: Int) { val w = cells.maxOf { it.first } + 1; val h = cells.maxOf { it.second } + 1 }

object Shapes {
    private val BASE = listOf("#", "##", "###", "####", "#####", "##|##", "#.|##", "#..|###", "..#|###", "###|.#.", "##.|.##", ".##|##.", "###|###", "#..|#..|###", "###|###|###")
    private fun parse(s: String) = s.split("|").flatMapIndexed { y, r -> r.mapIndexedNotNull { x, c -> if (c == '#') x to y else null } }
    private fun turn(c: List<Pair<Int, Int>>): List<Pair<Int, Int>> { val h = c.maxOf { it.second }; return c.map { (x, y) -> (h - y) to x }.sortedWith(compareBy({ it.second }, { it.first })) }
    val all = BASE.flatMap { s -> generateSequence(parse(s)) { turn(it) }.take(4).toList() }.distinct()
}

/** [board]: -1 empty, else a colour. [buttons] are the cells to free by finishing their row or column. */
class Quilt(val n: Int, day: Long = 0) {
    private val k = if (n == 0) 90 else n
    private val r = Random(if (n == 0) day * 577 + 11 else n * 6_271L)
    val board = IntArray(S * S) { -1 }
    val buttons = mutableSetOf<Int>()
    val tray = arrayOfNulls<Patch>(3)
    var used = 0; private set
    val goal: Int
    val par: Int

    init {
        goal = (3 + k / 12).coerceAtMost(18)
        val cells = (0 until S * S).shuffled(r)
        cells.take(goal).forEach { buttons += it; board[it] = it % COLORS }
        cells.drop(goal).take((k / 20).coerceAtMost(9)).forEach { board[it] = it % COLORS }    // plain patches already sewn on
        par = 8 + goal * 2
        deal()
    }
    val won get() = buttons.isEmpty()
    val stuck get() = !won && tray.none { p -> p != null && spots(p).any() }
    val stars get() = when { !won -> 0; used <= par -> 3; used <= par * 3 / 2 -> 2; else -> 1 }

    fun fits(p: Patch, x: Int, y: Int) = p.cells.all { (a, b) -> x + a in 0 until S && y + b in 0 until S && board[(y + b) * S + x + a] < 0 }
    fun spots(p: Patch) = sequence { for (y in 0..S - p.h) for (x in 0..S - p.w) if (fits(p, x, y)) yield(x to y) }

    fun deal() {
        // A kind dealer: every hand of three can be sewn on in some order. Each patch is the most useful of a few
        // random ones, imagining the earlier patches already sewn on well.
        var b = board.copyOf(); val hand = mutableListOf<Patch>()
        repeat(3) {
            val best = (List(PICKS) { Shapes.all[r.nextInt(Shapes.all.size)] } + listOf(listOf(0 to 0)))
                .mapNotNull { s -> bestSpot(b, s)?.let { s to it } }.maxByOrNull { it.second.first }
            val shape = best?.first ?: listOf(0 to 0)
            hand += Patch(shape, r.nextInt(COLORS))
            if (best != null) b = best.second.second
        }
        hand.shuffled(r).forEachIndexed { i, p -> tray[i] = p }
    }

    /** The tidiest way to sew shape [s] on board [b]: its score and the board afterwards. */
    private fun bestSpot(b: IntArray, s: List<Pair<Int, Int>>): Pair<Double, IntArray>? {
        val w = s.maxOf { it.first }; val h = s.maxOf { it.second }
        var out: Pair<Double, IntArray>? = null
        for (y in 0 until S - h) for (x in 0 until S - w) {
            if (s.any { (p, q) -> b[(y + q) * S + x + p] >= 0 }) continue
            val c = b.copyOf(); for ((p, q) in s) c[(y + q) * S + x + p] = 0
            val score = settle(c) + s.size * .9
            if (out == null || score > out.first) out = score to c
        }
        return out
    }

    /** Pops full lines on [c] and returns how tidy the result is. */
    private fun settle(c: IntArray): Double {
        val pop = mutableSetOf<Int>(); var s = 0.0
        for (l in LINES) { val f = l.count { c[it] >= 0 }; if (f == S) pop += l else s += f * f * .05 * (1 + l.count { it in buttons }) }
        s += pop.size * 4 + pop.count { it in buttons } * 20
        for (i in pop) c[i] = -1
        for (i in c.indices) if (c[i] < 0) {
            val x = i % S; val y = i / S; var open = 0
            if (x > 0 && c[i - 1] < 0) open++; if (x < S - 1 && c[i + 1] < 0) open++; if (y > 0 && c[i - S] < 0) open++; if (y < S - 1 && c[i + S] < 0) open++
            s -= when (open) { 0 -> 6.0; 1 -> 2.0; else -> 0.0 }
        } else s -= .8
        return s
    }

    /** Sews tray piece [i] at (x, y). Returns the cells that popped, or null when it doesn't fit. */
    fun place(i: Int, x: Int, y: Int): Set<Int>? {
        val p = tray[i] ?: return null
        if (won || !fits(p, x, y)) return null
        for ((a, b) in p.cells) board[(y + b) * S + x + a] = p.color
        tray[i] = null; used++
        val out = mutableSetOf<Int>()
        for (j in 0 until S) {
            val row = (0 until S).map { j * S + it }; val col = (0 until S).map { it * S + j }
            if (row.all { board[it] >= 0 }) out += row
            if (col.all { board[it] >= 0 }) out += col
        }
        for (c in out) { board[c] = -1; buttons -= c }
        if (tray.all { it == null }) deal()
        return out
    }
    companion object { private const val PICKS = 5; private val LINES = (0..7).flatMap { j -> listOf(List(8) { j * 8 + it }, List(8) { it * 8 + j }) }
        const val S = 8; const val COLORS = 6; const val PER = 30; const val WORLDS = 8; const val COUNT = PER * WORLDS }
}
