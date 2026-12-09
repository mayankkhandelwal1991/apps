package com.mayank.slidepuzzle

import kotlin.random.Random

/** A sliding puzzle. cells[pos] = tile number (0 until size*size-1) or BLANK; tile k belongs at position k. */
class Board(val size: Int, shuffles: Int, seed: Long) {
    private val n = size * size
    val blankTile = n - 1
    val cells = IntArray(n) { it }
    /** Tiles moved while shuffling, newest last: replaying them backwards solves the puzzle. */
    private val history = mutableListOf<Int>()
    var moves = 0; private set
    val shuffleMoves get() = history.size

    init {
        val r = Random(seed)
        var lastTile = -1
        while (history.size < shuffles || solved) {
            val opts = neighbours(blankPos()).map { cells[it] }.filter { it != lastTile }
            val t = opts[r.nextInt(opts.size)]
            swap(t); history += t; lastTile = t
        }
    }

    fun posOf(tile: Int) = cells.indexOf(tile)
    fun blankPos() = posOf(blankTile)
    val solved get() = cells.withIndex().all { (i, t) -> i == t }

    private fun neighbours(p: Int): List<Int> {
        val s = size; val r = p / s; val c = p % s
        return buildList { if (r > 0) add(p - s); if (r < s - 1) add(p + s); if (c > 0) add(p - 1); if (c < s - 1) add(p + 1) }
    }
    private fun swap(tile: Int) { val a = posOf(tile); val b = blankPos(); cells[b] = tile; cells[a] = blankTile }

    /** Taps [tile]: if it is in the blank's row or column, it and the tiles between slide one step toward the blank.
     *  Returns the tiles that moved (empty if none). Each moved tile counts as one move. */
    fun tap(tile: Int): List<Int> {
        if (tile == blankTile || solved) return emptyList()
        val p = posOf(tile); val b = blankPos()
        val pr = p / size; val pc = p % size; val br = b / size; val bc = b % size
        if (pr != br && pc != bc) return emptyList()
        val step = when { pr == br && pc < bc -> -1; pr == br -> 1; pc == bc && pr < br -> -size; else -> size }
        val moved = mutableListOf<Int>()
        var cur = b
        while (cur != p) { val from = cur + step; val t = cells[from]; cells[cur] = t; cells[from] = blankTile; moved += t; cur = from }
        moves += moved.size
        return moved
    }

    /** A sequence of single taps that solves the puzzle from the start position (the shuffle, backwards). */
    fun solution(): List<Int> = history.reversed()

    /** Stars from moves compared with the shuffle length. */
    val stars get() = when { moves <= shuffleMoves * 2 -> 3; moves <= shuffleMoves * 4 -> 2; else -> 1 }
}

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val PICTURES = 10
    val names = listOf("Lion", "Rocket", "Fish Tank", "Castle", "Hot-Air Balloon", "Turtle", "Ice Cream", "Train", "Garden", "Owl at Night")

    fun picture(n: Int, day: Long = 0) = if (n == DAILY) (day % PICTURES).toInt() else (n - 1) % PICTURES
    fun size(n: Int) = if (n == DAILY) 3 else if (n <= 20) 3 else 4
    fun shuffles(n: Int) = when { n == DAILY -> 24; n <= 10 -> 6 + n * 2; n <= 20 -> 20 + (n - 10) * 2; else -> 30 + (n - 20) * 3 }
    fun board(n: Int, day: Long = 0) = Board(size(n), shuffles(n), if (n == DAILY) day * 1_103 + 3 else n * 9_157L)
}
