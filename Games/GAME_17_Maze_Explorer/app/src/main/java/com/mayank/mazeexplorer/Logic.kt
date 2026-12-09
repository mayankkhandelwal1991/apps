package com.mayank.mazeexplorer

import kotlin.random.Random

/** Directions: 0 up, 1 right, 2 down, 3 left. */
object Dir { val dc = intArrayOf(0, 1, 0, -1); val dr = intArrayOf(-1, 0, 1, 0) }

/** A perfect maze (exactly one path between any two cells), made by a seeded depth-first search. */
class Maze(val cols: Int, val rows: Int, seed: Long) {
    /** open[r][c][d]: can you walk from (c, r) in direction d. */
    private val open = Array(rows) { Array(cols) { BooleanArray(4) } }

    init {
        val r = Random(seed)
        val seen = Array(rows) { BooleanArray(cols) }
        val stack = ArrayDeque<Pair<Int, Int>>(); stack.addLast(0 to 0); seen[0][0] = true
        while (stack.isNotEmpty()) {
            val (c, w) = stack.last()
            val dirs = (0..3).filter { d -> val nc = c + Dir.dc[d]; val nr = w + Dir.dr[d]; nc in 0 until cols && nr in 0 until rows && !seen[nr][nc] }
            if (dirs.isEmpty()) { stack.removeLast(); continue }
            val d = dirs[r.nextInt(dirs.size)]; val nc = c + Dir.dc[d]; val nr = w + Dir.dr[d]
            open[w][c][d] = true; open[nr][nc][(d + 2) % 4] = true; seen[nr][nc] = true
            stack.addLast(nc to nr)
        }
    }

    fun canGo(c: Int, r: Int, d: Int) = c in 0 until cols && r in 0 until rows && open[r][c][d]

    /** Shortest (and only) path of cells from a to b, both ends included. */
    fun path(from: Pair<Int, Int>, to: Pair<Int, Int>): List<Pair<Int, Int>> {
        val prev = HashMap<Pair<Int, Int>, Pair<Int, Int>?>(); prev[from] = null
        val q = ArrayDeque<Pair<Int, Int>>(); q.addLast(from)
        while (q.isNotEmpty()) {
            val cur = q.removeFirst(); if (cur == to) break
            for (d in 0..3) if (canGo(cur.first, cur.second, d)) {
                val n = (cur.first + Dir.dc[d]) to (cur.second + Dir.dr[d]); if (n !in prev) { prev[n] = cur; q.addLast(n) }
            }
        }
        val out = mutableListOf<Pair<Int, Int>>(); var cur: Pair<Int, Int>? = to
        while (cur != null) { out += cur; cur = prev[cur] }
        return out.reversed()
    }
    fun openings() = (0 until rows).sumOf { r -> (0 until cols).sumOf { c -> open[r][c].count { it } } } / 2
}

object Levels {
    const val COUNT = 40
    const val DAILY = 0
    /** Animal and treat change every 8 levels. */
    val heroes = listOf("Mouse", "Bunny", "Bee", "Puppy", "Penguin")
    val treats = listOf("cheese", "carrot", "flower", "bone", "fish")

    fun hero(n: Int, day: Long = 0) = if (n == DAILY) (day % heroes.size).toInt() else ((n - 1) / 8) % heroes.size
    /** 4×4 at the start, up to 10×13. */
    fun size(n: Int): Pair<Int, Int> { val k = if (n == DAILY) 18 else n; val c = minOf(10, 4 + (k - 1) / 6); return c to minOf(13, (c * 1.3f).toInt()) }

    fun make(n: Int, day: Long = 0): Explore {
        val (c, r) = size(n); val seed = if (n == DAILY) day * 977 + 3 else n * 7_331L
        val m = Maze(c, r, seed)
        val start = 0 to 0; val goal = (c - 1) to (r - 1)
        // stars sit off the way home (or on it if the maze is tiny), spread out
        val route = m.path(start, goal).toSet()
        val rnd = Random(seed + 1)
        val cells = (0 until r).flatMap { y -> (0 until c).map { x -> x to y } }.filter { it != start && it != goal && goal !in m.path(start, it) }   // never behind home: reaching home ends the maze
        val off = cells.filter { it !in route }.shuffled(rnd); val on = cells.filter { it in route }.shuffled(rnd)
        val stars = (off + on).take(3)
        return Explore(m, start, goal, stars)
    }
}

/** Walking the maze: the hero moves one cell at a time through open walls, picking up stars. */
class Explore(val maze: Maze, val start: Pair<Int, Int>, val goal: Pair<Int, Int>, val stars: List<Pair<Int, Int>>) {
    var at = start; private set
    val got = BooleanArray(stars.size)
    var steps = 0; private set
    val trail = mutableListOf(start)
    val done get() = at == goal

    /** Tries to step in direction d. Returns true if the hero moved. */
    fun step(d: Int): Boolean {
        if (done || !maze.canGo(at.first, at.second, d)) return false
        at = (at.first + Dir.dc[d]) to (at.second + Dir.dr[d]); steps++
        if (trail.size >= 2 && trail[trail.size - 2] == at) trail.removeAt(trail.size - 1) else trail += at
        stars.indexOf(at).takeIf { it >= 0 }?.let { got[it] = true }
        return true
    }

    /** Moves toward the cell (c, r) if it is next to the hero and open. Used while dragging. */
    fun toward(c: Int, r: Int): Boolean {
        for (d in 0..3) if (at.first + Dir.dc[d] == c && at.second + Dir.dr[d] == r) return step(d)
        return false
    }

    fun hint(): List<Pair<Int, Int>> = maze.path(at, goal).drop(1).take(4)
    /** Stars collected, at least 1 for getting home. */
    val rating get() = maxOf(1, got.count { it })
}
