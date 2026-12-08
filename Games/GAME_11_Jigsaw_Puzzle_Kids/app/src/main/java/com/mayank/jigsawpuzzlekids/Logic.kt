package com.mayank.jigsawpuzzlekids

import kotlin.math.hypot
import kotlin.random.Random

/** Edge of a piece: 0 = flat (border), 1 = knob sticks out, -1 = hole goes in. */
data class Edges(val top: Int, val right: Int, val bottom: Int, val left: Int)

/** A cols × rows jigsaw. Neighbouring pieces always have matching knob / hole pairs. */
class Cut(val cols: Int, val rows: Int, seed: Long) {
    private val r = Random(seed)
    private val vertical = Array(rows) { IntArray(cols - 1) { if (r.nextBoolean()) 1 else -1 } }      // edge right of (c, row)
    private val horizontal = Array(rows - 1) { IntArray(cols) { if (r.nextBoolean()) 1 else -1 } }    // edge below (col, r)
    val count get() = cols * rows
    fun col(i: Int) = i % cols
    fun row(i: Int) = i / cols

    fun edges(i: Int): Edges {
        val c = col(i); val w = row(i)
        return Edges(
            top = if (w == 0) 0 else -horizontal[w - 1][c],
            right = if (c == cols - 1) 0 else vertical[w][c],
            bottom = if (w == rows - 1) 0 else horizontal[w][c],
            left = if (c == 0) 0 else -vertical[w][c - 1],
        )
    }
}

object Levels {
    const val COUNT = 30
    const val DAILY = 0

    /** Grid for a level: 4 pieces at the start, 20 at the end. */
    fun grid(n: Int): Pair<Int, Int> = when (if (n == DAILY) 14 else n) {
        in 1..3 -> 2 to 2
        in 4..7 -> 3 to 2
        in 8..12 -> 3 to 3
        in 13..18 -> 4 to 3
        in 19..24 -> 4 to 4
        else -> 4 to 5
    }

    fun picture(n: Int, day: Long = 0) = if (n == DAILY) (day % Scenes.COUNT).toInt() else (n - 1) % Scenes.COUNT
    fun cut(n: Int, day: Long = 0) = grid(n).let { (c, r) -> Cut(c, r, if (n == DAILY) day else n * 977L) }

    /** Stars from extra drops (a piece let go away from its place): none = 3, a few = 2. */
    fun stars(misses: Int, pieces: Int) = when { misses == 0 -> 3; misses <= pieces / 2 -> 2; else -> 1 }
}

/** Where pieces are and which are placed. Positions are in board units: one piece = 1 × 1, the board is cols × rows. */
class Board(val cut: Cut, seed: Long) {
    companion object {
        /** Tray rows under the board: 2 for small puzzles, 3 from 7 pieces. */
        fun trayRows(count: Int) = if (count > 6) 3 else 2
        private fun perRow(count: Int) = (count + trayRows(count) - 1) / trayRows(count)
        /** Size of a piece while it waits in the tray, so that pieces (knobs included, 1.4 wide) never overlap. */
        fun trayScale(cut: Cut) = minOf(.72f, cut.cols.toFloat() / perRow(cut.count) / 1.4f)
        /** Distance between tray rows. */
        fun trayStep(cut: Cut) = 1.4f * trayScale(cut) + .05f
        /** Board + tray height in piece units. */
        fun height(cut: Cut) = cut.rows + .3f + trayRows(cut.count) * trayStep(cut) + .2f
    }

    val x = FloatArray(cut.count); val y = FloatArray(cut.count)
    val placed = BooleanArray(cut.count)
    var misses = 0; private set
    val done get() = placed.all { it }

    init {
        // pieces start in the tray below the board, shuffled, each centred in its own cell
        val order = (0 until cut.count).shuffled(Random(seed))
        val perRow = perRow(cut.count)
        val gap = cut.cols.toFloat() / perRow; val step = trayStep(cut)
        for ((k, i) in order.withIndex()) {
            x[i] = (k % perRow) * gap + gap / 2f - .5f
            y[i] = cut.rows + .3f + (k / perRow) * step + step / 2f - .5f
        }
    }

    /** The piece was let go at (px, py). Snaps when close to its own place. Returns true if it snapped. */
    fun drop(i: Int, px: Float, py: Float, snap: Float = .35f): Boolean {
        if (placed[i]) return true
        val tx = cut.col(i).toFloat(); val ty = cut.row(i).toFloat()
        if (hypot(px - tx, py - ty) <= snap) { x[i] = tx; y[i] = ty; placed[i] = true; return true }
        x[i] = px; y[i] = py
        if (py < cut.rows - .2f) misses++                     // dropped on the board in the wrong place
        return false
    }

    val stars get() = Levels.stars(misses, cut.count)
}
