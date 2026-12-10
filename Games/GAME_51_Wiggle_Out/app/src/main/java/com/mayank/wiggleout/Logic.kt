package com.mayank.wiggleout

import kotlin.random.Random

/** A worm on the lawn. [cells] run head first; the head faces [dir] (0 up, 1 right, 2 down, 3 left). */
class Worm(val id: Int, val cells: List<Int>, val dir: Int)

class Board(val w: Int, val h: Int, val worms: List<Worm>) {
    val left = worms.toMutableList()
    val maxBumps = 3
    var bumps = 0; private set
    val won get() = left.isEmpty()
    val lost get() = bumps >= maxBumps && !won
    val stars get() = if (lost) 0 else 3 - bumps.coerceAtMost(2)

    /** The first worm in the way, or null when the path to the edge is clear. */
    fun blocker(worm: Worm): Worm? { for (c in ray(w, h, worm.cells[0], worm.dir)) left.firstOrNull { c in it.cells }?.let { return it }; return null }
    fun at(cell: Int) = left.firstOrNull { cell in it.cells }
    fun hint() = left.firstOrNull { blocker(it) == null }

    /** Taps a worm: true = it wiggles out, false = it bumps into another. */
    fun tap(worm: Worm): Boolean {
        if (won || lost || worm !in left) return false
        if (blocker(worm) != null) { bumps++; return false }
        left.remove(worm); return true
    }

    companion object {
        val DX = intArrayOf(0, 1, 0, -1); val DY = intArrayOf(-1, 0, 1, 0)
        fun next(w: Int, h: Int, c: Int, d: Int): Int { val x = c % w + DX[d]; val y = c / w + DY[d]; return if (x in 0 until w && y in 0 until h) y * w + x else -1 }
        fun ray(w: Int, h: Int, from: Int, d: Int): List<Int> { val out = mutableListOf<Int>(); var c = next(w, h, from, d); while (c >= 0) { out += c; c = next(w, h, c, d) }; return out }
    }
}

object Levels {
    const val PER = 30
    const val WORLDS = 10
    const val COUNT = PER * WORLDS

    /** Worms are laid down one at a time, each with a clear way out at that moment. Taking them off in the
     *  opposite order therefore always works, and taking one off never blocks another: no level can get stuck. */
    fun board(n: Int, day: Long = 0): Board {
        // Keep the first layout that is full and really tangled (a few clear worms are fine, all clear is not a puzzle).
        val tries = (0 until 40).asSequence().map { build(n, day, it) }
        return tries.firstOrNull { b -> b.worms.sumOf { it.cells.size } > b.w * b.h * .6 && (n in 1..3 || b.worms.count { b.blocker(it) != null } * 10 >= b.worms.size * 4) }
            ?: (0 until 40).map { build(n, day, it) }.maxByOrNull { b -> b.worms.count { b.blocker(it) != null } }!!
    }

    private fun build(n: Int, day: Long, attempt: Int): Board {
        val k = if (n == 0) 120 else n
        val r = Random((if (n == 0) day * 911 + 5 else n * 7_919L) + attempt * 1_000_003L)
        val w = (4 + (k - 1) / 40 + if (k % 5 == 0) 1 else 0).coerceAtMost(11); val h = w + 2 + (k / 60).coerceAtMost(3)
        val maxLen = 3 + (k / 25).coerceAtMost(7)
        val used = BooleanArray(w * h); val worms = mutableListOf<Worm>()
        repeat(w * h * 60) {
            val head = r.nextInt(w * h); val d = r.nextInt(4)
            if (used[head]) return@repeat
            val ray = Board.ray(w, h, head, d)
            if (ray.any { used[it] }) return@repeat
            val body = mutableListOf(head); val neck = Board.next(w, h, head, (d + 2) % 4)
            if (neck < 0 || used[neck]) return@repeat
            body += neck
            val len = 2 + r.nextInt(maxLen)
            while (body.size < len) {
                val o = (0..3).map { Board.next(w, h, body.last(), it) }.filter { it >= 0 && !used[it] && it !in body && it !in ray }
                if (o.isEmpty()) break
                body += o.random(r)
            }
            for (c in body) used[c] = true
            worms += Worm(worms.size, body, d)
        }
        return Board(w, h, worms)
    }
}
