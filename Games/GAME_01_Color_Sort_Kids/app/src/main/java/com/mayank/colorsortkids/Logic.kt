package com.mayank.colorsortkids

import kotlin.random.Random

/** One move: pour the top balls of tube [from] into tube [to]. */
data class Move(val from: Int, val to: Int, val count: Int)

/**
 * Tubes of coloured balls (bottom first). A pour moves all same-coloured top balls that fit.
 * Solved when every tube is empty or full with one colour.
 */
data class Board(val tubes: List<List<Int>>, val capacity: Int = 4) {
    fun top(i: Int) = tubes[i].lastOrNull()

    /** Same-colour run on top of tube [i]. */
    fun run(i: Int): Int {
        val t = tubes[i]; if (t.isEmpty()) return 0
        var n = 1; while (n < t.size && t[t.size - 1 - n] == t.last()) n++
        return n
    }

    fun isComplete(i: Int) = tubes[i].size == capacity && run(i) == capacity

    fun canPour(from: Int, to: Int): Boolean {
        if (from == to) return false
        val a = tubes[from]; val b = tubes[to]
        if (a.isEmpty() || b.size >= capacity) return false
        return b.isEmpty() || b.last() == a.last()
    }

    fun pour(from: Int, to: Int): Pair<Board, Move>? {
        if (!canPour(from, to)) return null
        val n = minOf(run(from), capacity - tubes[to].size)
        val a = tubes[from]; val color = a.last()
        val t = tubes.toMutableList()
        t[from] = a.dropLast(n)
        t[to] = tubes[to] + List(n) { color }
        return Board(t, capacity) to Move(from, to, n)
    }

    val solved: Boolean get() = tubes.indices.all { tubes[it].isEmpty() || isComplete(it) }

    /** Moves that could make progress (skips pointless ones like moving a whole single-colour tube into an empty tube). */
    fun usefulMoves(): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        for (f in tubes.indices) {
            if (tubes[f].isEmpty() || isComplete(f)) continue
            val singleColour = run(f) == tubes[f].size
            var emptyTried = false
            for (to in tubes.indices) {
                if (!canPour(f, to)) continue
                if (tubes[to].isEmpty()) {
                    if (singleColour || emptyTried) continue  // one empty target is enough; never empty-to-empty shuffles
                    emptyTried = true
                }
                out += f to to
            }
        }
        return out
    }

    fun key(): String = tubes.map { it.joinToString(",") }.sorted().joinToString("|")
}

object Solver {
    /** Depth-first search with memo and move ordering; returns a solution (not always the shortest) or null. */
    fun solve(start: Board, nodeLimit: Int = 250_000): List<Pair<Int, Int>>? {
        val seen = HashSet<String>()
        val path = ArrayList<Pair<Int, Int>>()
        var nodes = 0
        fun score(b: Board, m: Pair<Int, Int>): Int {
            val to = b.tubes[m.second]
            var s = 0
            if (to.isNotEmpty()) s += 10 + b.run(m.second) * 2      // stack on the same colour
            if (b.tubes[m.first].size == b.run(m.first)) s += 4     // emptying a tube
            return -s
        }
        fun dfs(b: Board): Boolean {
            if (b.solved) return true
            if (++nodes > nodeLimit) return false
            if (!seen.add(b.key())) return false
            for (m in b.usefulMoves().sortedBy { score(b, it) }) {
                val next = b.pour(m.first, m.second)?.first ?: continue
                path += m
                if (dfs(next)) return true
                path.removeAt(path.size - 1)
                if (nodes > nodeLimit) return false
            }
            return false
        }
        return if (dfs(start)) path.toList() else null
    }
}

/** A level: the starting board and par (moves of the solver's solution, used for stars). */
data class Level(val number: Int, val board: Board, val par: Int)

object Levels {
    const val COUNT = 150
    const val CAPACITY = 4

    /** Colours grow from 3 to 12 over the 150 levels; always two empty tubes. */
    fun colours(level: Int) = (3 + (level - 1) / 15).coerceAtMost(Palette.size)

    fun level(n: Int): Level = make(n, colours(n), seed = n * 7919L + 17)

    /** Daily challenge: same puzzle for everybody on a day, medium size. */
    fun daily(epochDay: Long): Level = make(-1, 6 + (epochDay % 3).toInt(), seed = epochDay * 104729L + 3)

    private fun make(number: Int, colours: Int, seed: Long): Level {
        if (number == 1) {
            // First level is a guided warm-up: two pours finish it.
            val b = Board(listOf(listOf(0, 0, 0, 1), listOf(1, 1, 1, 0), listOf(2, 2, 2, 2), listOf()), CAPACITY)
            return Level(1, b, Solver.solve(b)?.size ?: 3)
        }
        var attempt = 0
        while (true) {
            val rnd = Random(seed + attempt * 31L)
            val balls = (0 until colours).flatMap { c -> List(CAPACITY) { c } }.shuffled(rnd)
            val tubes = balls.chunked(CAPACITY).map { it } + List(2) { emptyList<Int>() }
            val b = Board(tubes, CAPACITY)
            attempt++
            if (b.tubes.indices.any { b.run(it) >= 3 }) continue  // no tube starts (nearly) sorted
            val sol = Solver.solve(b) ?: continue
            if (sol.size < colours + 2) continue
            return Level(number, b, sol.size)
        }
    }

    /** 3 stars: no hint and within par; 2 stars: within 1.5 × par or one hint; else 1. */
    fun stars(moves: Int, par: Int, hints: Int): Int = when {
        hints == 0 && moves <= par -> 3
        hints <= 1 && moves <= par * 3 / 2 -> 2
        else -> 1
    }

    /** Ball colours (and a shape for each, for colour-blind players). */
    object Palette {
        val colors = longArrayOf(
            0xFFFF4D6D, 0xFF3D8BFF, 0xFFFFC233, 0xFF2ECC71, 0xFFA259FF, 0xFFFF8A3D,
            0xFF1DD3C4, 0xFFFF6FD8, 0xFF8D6E63, 0xFF9BE15D, 0xFF34495E, 0xFFFFFFFF,
        )
        val shapes = listOf("●", "▲", "■", "★", "♥", "◆", "✚", "✿", "⬣", "☀", "☾", "♪")
        const val size = 12
    }
}
