package com.mayank.circuitbuilder

import kotlin.random.Random

/** Openings: N=1, E=2, S=4, W=8. */
object Dir {
    const val N = 1; const val E = 2; const val S = 4; const val W = 8
    val all = listOf(N, E, S, W)
    fun opposite(d: Int) = when (d) { N -> S; S -> N; E -> W; else -> E }
    fun dr(d: Int) = when (d) { N -> -1; S -> 1; else -> 0 }
    fun dc(d: Int) = when (d) { E -> 1; W -> -1; else -> 0 }
    fun rotate(mask: Int) = ((mask shl 1) or (mask shr 3)) and 15     // clockwise
}

enum class Kind { EMPTY, WIRE, BULB, FAN, BELL, SWITCH }

class Tile(val kind: Kind, var mask: Int, val target: Int = mask) {
    var closed = kind != Kind.SWITCH          // a switch starts open
    val turns get() = kind == Kind.WIRE
    val device get() = kind == Kind.BULB || kind == Kind.FAN || kind == Kind.BELL
    /** Openings that conduct right now (an open switch conducts nothing). */
    val live get() = if (kind == Kind.SWITCH && !closed) 0 else mask
    fun need(): Int { if (!turns) return 0; var m = mask; for (k in 0..3) { if (m == target) return k; m = Dir.rotate(m) }; return 0 }
}

class Level(val n: Int, val rows: Int, val cols: Int, val plusRow: Int, val minusRow: Int, val devices: Int, val switch: Boolean, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val seed = if (n == DAILY) day * 787 + 23 else n * 8_111L
        val (r, c) = when { k <= 5 -> 3 to 3; k <= 12 -> 4 to 4; k <= 20 -> 5 to 4; else -> 5 to 5 }
        val dev = when { k <= 8 -> 1; k <= 20 -> 2; else -> 3 }
        return Level(n, r, c, 0, r - 1, dev, switch = k > 10, seed = seed)
    }
}

/** The puzzle: turn wires so a loop runs from the battery's + end, through every device (and the switch), to its - end. */
class Board(val level: Level) {
    val rows = level.rows; val cols = level.cols
    val tiles: Array<Tile>
    val path: List<Pair<Int, Int>>
    var taps = 0; private set
    val minTaps: Int

    init {
        val r = Random(level.seed)
        path = walk(r)
        val masks = IntArray(rows * cols)
        for ((i, cell) in path.withIndex()) {
            val (pr, pc) = cell
            val inDir = if (i == 0) Dir.W else dirTo(path[i - 1], cell)
            val outDir = if (i == path.size - 1) Dir.W else dirTo(path[i + 1], cell)
            masks[pr * cols + pc] = inDir or outDir
        }
        // devices and the switch sit on path cells (not the two ends)
        val spots = path.indices.drop(1).dropLast(1).shuffled(r)
        val kinds = listOf(Kind.BULB, Kind.FAN, Kind.BELL).take(level.devices) + if (level.switch) listOf(Kind.SWITCH) else emptyList()
        val special = spots.take(kinds.size).zip(kinds).associate { (i, k) -> path[i] to k }
        tiles = Array(rows * cols) { idx ->
            val cell = idx / cols to idx % cols
            val m = masks[idx]
            when {
                cell in special -> Tile(special.getValue(cell), m)
                m != 0 -> Tile(Kind.WIRE, scramble(m, r), m)
                r.nextFloat() < .55f -> { val t = if (r.nextBoolean()) Dir.N or Dir.S else Dir.N or Dir.E; Tile(Kind.WIRE, scramble(t, r), -1) }
                else -> Tile(Kind.EMPTY, 0)
            }
        }
        // never start solved
        if (solved()) tiles.first { it.turns && it.target >= 0 && Dir.rotate(it.mask) != it.mask }.mask = Dir.rotate(tiles.first { it.turns && it.target >= 0 && Dir.rotate(it.mask) != it.mask }.mask)
        minTaps = tiles.sumOf { if (it.target >= 0) it.need() else 0 } + if (level.switch) 1 else 0
    }

    private fun scramble(m: Int, r: Random): Int { var x = m; repeat(1 + r.nextInt(3)) { x = Dir.rotate(x) }; return x }
    private fun dirTo(other: Pair<Int, Int>, cell: Pair<Int, Int>): Int = when {
        other.first < cell.first -> Dir.N; other.first > cell.first -> Dir.S; other.second > cell.second -> Dir.E; else -> Dir.W
    }

    /** A random self-avoiding path from (plusRow, 0) to (minusRow, 0), long enough to be fun. */
    private fun walk(r: Random): List<Pair<Int, Int>> {
        val want = (rows * cols * .55f).toInt().coerceAtLeast(rows + 1)
        var best: List<Pair<Int, Int>> = emptyList()
        repeat(400) {
            val seen = HashSet<Pair<Int, Int>>(); val p = mutableListOf(level.plusRow to 0); seen += p[0]
            fun dfs(): Boolean {
                val cur = p.last()
                if (cur == level.minusRow to 0) return p.size >= want
                for (d in Dir.all.shuffled(r)) {
                    val nx = cur.first + Dir.dr(d) to cur.second + Dir.dc(d)
                    if (nx.first !in 0 until rows || nx.second !in 0 until cols || nx in seen) continue
                    seen += nx; p += nx
                    if (dfs()) return true
                    seen -= nx; p.removeAt(p.size - 1)
                    if (p.size > rows * cols) return false
                }
                return false
            }
            if (dfs()) return p.toList()
            if (p.size > best.size) best = p.toList()
        }
        return best
    }

    fun at(rr: Int, cc: Int) = tiles[rr * cols + cc]

    fun tap(rr: Int, cc: Int): Boolean {
        val t = at(rr, cc)
        when {
            t.turns -> t.mask = Dir.rotate(t.mask)
            t.kind == Kind.SWITCH -> t.closed = !t.closed
            else -> return false
        }
        taps++; return true
    }

    /** Cells electricity reaches from the + end, following matching openings. */
    fun powered(): Set<Pair<Int, Int>> {
        val start = level.plusRow to 0
        if (at(start.first, 0).live and Dir.W == 0) return emptySet()
        val seen = mutableSetOf(start); val q = ArrayDeque(listOf(start))
        while (q.isNotEmpty()) {
            val (cr, cc) = q.removeFirst(); val m = at(cr, cc).live
            for (d in Dir.all) if (m and d != 0) {
                val nr = cr + Dir.dr(d); val nc = cc + Dir.dc(d)
                if (nr !in 0 until rows || nc !in 0 until cols) continue
                if (at(nr, nc).live and Dir.opposite(d) == 0) continue
                if (seen.add(nr to nc)) q.add(nr to nc)
            }
        }
        return seen
    }

    fun solved(): Boolean {
        val p = powered()
        val end = level.minusRow to 0
        return end in p && at(end.first, 0).live and Dir.W != 0 &&
            tiles.indices.filter { tiles[it].device || tiles[it].kind == Kind.SWITCH }.all { (it / cols to it % cols) in p }
    }

    val stars get() = when { taps <= minTaps + 4 -> 3; taps <= minTaps + 14 -> 2; else -> 1 }
}

object Facts {
    val all = listOf(
        "Electricity needs a complete loop to flow. That loop is called a circuit.",
        "A battery stores energy and pushes electricity around the circuit.",
        "A bulb turns electricity into light.",
        "A fan has a motor. It turns electricity into movement.",
        "A bell turns electricity into sound.",
        "A switch opens and closes the circuit, like a gate.",
        "Metal wires let electricity flow through them.",
        "Plugs and sockets are only for grown-ups. Little batteries in toys are the safe kind.",
    )
}
