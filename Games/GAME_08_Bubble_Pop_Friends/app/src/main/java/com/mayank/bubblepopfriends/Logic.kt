package com.mayank.bubblepopfriends

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** A bubble: [color] 0..5; [friend] = a little chick waiting inside to be freed. */
data class Bubble(val color: Int, val friend: Boolean = false)

data class Pt(val x: Float, val y: Float)

/**
 * Hex grid in bubble units (diameter 1). Even rows hold [COLS] bubbles, odd rows [COLS]-1, shifted half a bubble right.
 * The launcher sits at ([LX], [LY]) below the grid.
 */
object Geo {
    const val COLS = 9
    const val ROWS = 12
    const val ROW_H = 0.866f
    const val LX = 4.5f
    const val LY = 12.9f
    const val HEIGHT = 13.7f          // drawing area height in bubble units (width = COLS)

    fun cols(r: Int) = if (r % 2 == 0) COLS else COLS - 1
    fun valid(r: Int, c: Int) = r in 0 until ROWS && c in 0 until cols(r)
    fun center(r: Int, c: Int) = Pt(c + 0.5f + (r % 2) * 0.5f, r * ROW_H + 0.5f)
    fun idx(r: Int, c: Int) = r * COLS + c
    fun rc(i: Int) = i / COLS to i % COLS

    fun neighbours(r: Int, c: Int): List<Pair<Int, Int>> {
        val d = if (r % 2 == 0) listOf(-1 to -1, -1 to 0, 0 to -1, 0 to 1, 1 to -1, 1 to 0)
        else listOf(-1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to 0, 1 to 1)
        return d.map { (dr, dc) -> r + dr to c + dc }.filter { (a, b) -> valid(a, b) }
    }

    /** Aim angle (radians, 0 = right, -π/2 = straight up), kept pointing upwards. */
    fun clampAngle(a: Float): Float = a.coerceIn((-Math.PI + 0.17).toFloat(), (-0.17).toFloat())
    fun angleTo(x: Float, y: Float) = clampAngle(atan2(y - LY, x - LX))
}

/** Result of one shot, for the screen to animate. */
data class Shot(
    val path: List<Pt>, val landed: Int, val popped: List<Int>, val dropped: List<Int>,
    val freed: Int, val board: Grid,
)

class Grid(val cells: Array<Bubble?>) {
    fun copy() = Grid(cells.copyOf())
    fun at(r: Int, c: Int) = cells[Geo.idx(r, c)]
    val friends get() = cells.count { it?.friend == true }
    fun colors(): Set<Int> = cells.filterNotNull().map { it.color }.toSet()
    fun isEmpty() = cells.all { it == null }

    /** Flight path for a shot at [angle], bouncing off the side walls, up to where it touches a bubble or the ceiling. */
    fun trace(angle: Float): Pair<List<Pt>, Pt> {
        var x = Geo.LX; var y = Geo.LY
        var dx = cos(angle); var dy = sin(angle)
        val path = arrayListOf(Pt(x, y))
        val step = 0.05f
        repeat(2000) {
            x += dx * step; y += dy * step
            if (x < 0.5f) { x = 1f - x; dx = -dx; path += Pt(0.5f, y) }
            if (x > Geo.COLS - 0.5f) { x = 2 * (Geo.COLS - 0.5f) - x; dx = -dx; path += Pt(Geo.COLS - 0.5f, y) }
            if (y <= 0.5f) { path += Pt(x, 0.5f); return path to Pt(x, 0.5f) }
            for (i in cells.indices) {
                if (cells[i] == null) continue
                val (r, c) = Geo.rc(i); val p = Geo.center(r, c)
                if (hypot(p.x - x, p.y - y) < 0.82f) { path += Pt(x, y); return path to Pt(x, y) }
            }
        }
        path += Pt(x, y); return path to Pt(x, y)
    }

    /** The empty cell nearest to where a shot stopped. */
    fun snap(p: Pt): Int {
        var best = -1; var bd = Float.MAX_VALUE
        for (r in 0 until Geo.ROWS) for (c in 0 until Geo.cols(r)) {
            if (at(r, c) != null) continue
            val q = Geo.center(r, c); val d = hypot(q.x - p.x, q.y - p.y)
            if (d < bd) { bd = d; best = Geo.idx(r, c) }
        }
        return best
    }

    /** Shoots [ball] at [angle]: lands, pops a same-colour group of 3+, drops everything no longer hanging from the top. */
    fun shoot(ball: Bubble, angle: Float): Shot {
        val (path, stop) = trace(angle)
        val g = copy()
        val at = g.snap(stop)
        if (at < 0) return Shot(path, -1, emptyList(), emptyList(), 0, g)
        g.cells[at] = ball
        val (r0, c0) = Geo.rc(at)
        // same-colour group
        val group = HashSet<Int>(); val q = ArrayDeque(listOf(at))
        while (q.isNotEmpty()) {
            val i = q.removeFirst(); if (!group.add(i)) continue
            val (r, c) = Geo.rc(i)
            for ((a, b) in Geo.neighbours(r, c)) { val j = Geo.idx(a, b); if (j !in group && g.cells[j]?.color == ball.color) q += j }
        }
        val popped = if (group.size >= 3) group.toList() else emptyList()
        var freed = popped.count { g.cells[it]?.friend == true }
        popped.forEach { g.cells[it] = null }
        // everything still connected to the top row stays
        val hold = HashSet<Int>(); val q2 = ArrayDeque<Int>()
        for (c in 0 until Geo.cols(0)) if (g.at(0, c) != null) q2 += Geo.idx(0, c)
        while (q2.isNotEmpty()) {
            val i = q2.removeFirst(); if (!hold.add(i)) continue
            val (r, c) = Geo.rc(i)
            for ((a, b) in Geo.neighbours(r, c)) { val j = Geo.idx(a, b); if (j !in hold && g.cells[j] != null) q2 += j }
        }
        val dropped = g.cells.indices.filter { g.cells[it] != null && it !in hold }
        freed += dropped.count { g.cells[it]?.friend == true }
        dropped.forEach { g.cells[it] = null }
        val endPath = path.dropLast(1) + Geo.center(r0, c0)
        return Shot(endPath, at, popped, dropped, freed, g)
    }
}

data class Level(val number: Int, val colors: Int, val rows: Int, val friends: Int, val shots: Int, val seed: Long)

class Game(val level: Level, round: Int = 0) {
    private val rnd = Random(level.seed + round * 9_973L)
    var grid: Grid = build()
    var current: Bubble = next(); var upcoming: Bubble = next()
    var shotsLeft = level.shots

    private fun build(): Grid {
        val cells = arrayOfNulls<Bubble>(Geo.ROWS * Geo.COLS)
        for (r in 0 until level.rows) for (c in 0 until Geo.cols(r)) {
            // Clumps of the same colour make satisfying pops: copy a neighbour above or left half of the time.
            val nb = Geo.neighbours(r, c).filter { (a, b) -> a < r || (a == r && b < c) }.mapNotNull { (a, b) -> cells[Geo.idx(a, b)] }
            val col = if (nb.isNotEmpty() && rnd.nextFloat() < 0.5f) nb.random(rnd).color else rnd.nextInt(level.colors)
            cells[Geo.idx(r, c)] = Bubble(col)
        }
        // friends: spread over the lower half of the filled rows so they can be reached
        val spots = cells.indices.filter { cells[it] != null && Geo.rc(it).first >= level.rows / 3 }.shuffled(rnd).take(level.friends)
        for (i in spots) cells[i] = cells[i]!!.copy(friend = true)
        return Grid(cells)
    }

    /** Next bubble: a colour still on the board, so every shot can help. */
    fun next(): Bubble {
        val present = grid.colors().toList().sorted()
        return Bubble(if (present.isEmpty()) rnd.nextInt(level.colors) else present[rnd.nextInt(present.size)])
    }

    fun swap() { val t = current; current = upcoming; upcoming = t }

    fun shoot(angle: Float): Shot {
        val s = grid.shoot(current, angle)
        grid = s.board; shotsLeft--
        current = upcoming
        if (current.color !in grid.colors() && grid.colors().isNotEmpty()) current = next()
        upcoming = next()
        return s
    }

    val won get() = grid.friends == 0
}

object Levels {
    const val COUNT = 60

    fun level(n: Int): Level {
        val colors = when { n <= 8 -> 3; n <= 30 -> 4; else -> 5 }
        val rows = (4 + n / 8).coerceAtMost(8)
        val friends = (2 + n / 6).coerceAtMost(10)
        return Level(n, colors, rows, friends, SHOTS.getOrElse(n - 1) { 30 }, n * 6_151L + 13)
    }

    fun daily(epochDay: Long): Level = Level(-1, 4, 6, 6, 24, epochDay * 733 + 9)

    /**
     * Shot limits from LogicTest.calibrate (CALIBRATE=1): the bot's worst of 5 games, then doubled + 4 because the bot
     * aims perfectly and children do not; between 15 and 45.
     */
    val SHOTS = intArrayOf(
        16, 16, 24, 17, 16, 16, 17, 24, 33, 16, 20, 28, 33, 24, 16,
        16, 17, 21, 24, 20, 16, 24, 21, 33, 37, 21, 24, 29, 20, 21,
        45, 45, 45, 40, 28, 25, 36, 24, 40, 36, 40, 25, 25, 32, 45,
        36, 33, 25, 45, 37, 45, 45, 45, 45, 24, 45, 29, 45, 40, 45,
    )

    fun stars(shotsLeft: Int, shots: Int) = when { shotsLeft * 10 >= shots * 3 -> 3; shotsLeft * 10 >= shots -> 2; else -> 1 }
}
