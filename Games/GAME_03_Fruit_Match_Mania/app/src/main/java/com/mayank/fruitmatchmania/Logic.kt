package com.mayank.fruitmatchmania

import kotlin.random.Random

/** Special fruits: a line of 4 makes a striped fruit (clears its row or column), 5 makes a rainbow fruit (clears one kind). */
enum class Special { NONE, ROW, COL, RAINBOW }

/** One fruit on the board. [id] stays the same while it moves, so the screen can animate it. */
data class Tile(val id: Int, val kind: Int, val special: Special = Special.NONE)

/** What one step of a move did, for the screen to animate: cells cleared, specials made, tiles dropped in. */
data class Step(val cleared: Set<Int>, val made: Map<Int, Tile>, val collected: IntArray, val board: Board, val spawnedFrom: Map<Int, Int>)

class Board(val w: Int, val h: Int, val cells: Array<Tile?>) {
    fun at(c: Int, r: Int) = cells[r * w + c]
    fun copy() = Board(w, h, cells.copyOf())
    fun adjacent(a: Int, b: Int) = (a / w == b / w && kotlin.math.abs(a - b) == 1) || kotlin.math.abs(a - b) == w

    fun swapped(a: Int, b: Int): Board = copy().also { val t = it.cells[a]; it.cells[a] = it.cells[b]; it.cells[b] = t }

    /** Horizontal and vertical runs of 3 or more of the same kind (rainbows never match by colour). */
    fun runs(): List<List<Int>> {
        val out = ArrayList<List<Int>>()
        fun kind(i: Int) = cells[i]?.takeIf { it.special != Special.RAINBOW }?.kind ?: -1
        for (r in 0 until h) { var c = 0; while (c < w) { val k = kind(r * w + c); var e = c + 1
            while (e < w && k >= 0 && kind(r * w + e) == k) e++
            if (k >= 0 && e - c >= 3) out += (c until e).map { r * w + it }; c = e } }
        for (c in 0 until w) { var r = 0; while (r < h) { val k = kind(r * w + c); var e = r + 1
            while (e < h && k >= 0 && kind(e * w + c) == k) e++
            if (k >= 0 && e - r >= 3) out += (r until e).map { it * w + c }; r = e } }
        return out
    }

    fun hasMatch() = runs().isNotEmpty()

    /** All swaps that do something: make a run, or move a rainbow fruit. */
    fun moves(): List<Pair<Int, Int>> {
        val out = ArrayList<Pair<Int, Int>>()
        for (i in cells.indices) for (j in listOf(i + 1, i + w)) {
            if (j >= cells.size || !adjacent(i, j) || cells[i] == null || cells[j] == null) continue
            if (cells[i]!!.special == Special.RAINBOW || cells[j]!!.special == Special.RAINBOW || swapped(i, j).hasMatch()) out += i to j
        }
        return out
    }
}

class Engine(val w: Int, val h: Int, val kinds: Int, seed: Long) {
    private val rnd = Random(seed)
    private var nextId = 1

    fun newTile(kind: Int = rnd.nextInt(kinds)) = Tile(nextId++, kind)

    /** A fresh board with no ready-made runs and at least one possible move. */
    fun deal(): Board {
        while (true) {
            val cells = arrayOfNulls<Tile>(w * h)
            for (i in cells.indices) {
                val c = i % w; val r = i / w
                var k: Int
                do { k = rnd.nextInt(kinds) } while (
                    (c >= 2 && cells[i - 1]?.kind == k && cells[i - 2]?.kind == k) || (r >= 2 && cells[i - w]?.kind == k && cells[i - 2 * w]?.kind == k))
                cells[i] = newTile(k)
            }
            val b = Board(w, h, cells)
            if (b.moves().isNotEmpty()) return b
        }
    }

    /** Shuffles the fruits already on the board until there is a move and no ready-made run. */
    fun shuffle(b: Board): Board {
        repeat(200) {
            val t = b.cells.filterNotNull().shuffled(rnd)
            val nb = Board(w, h, t.toTypedArray())
            if (!nb.hasMatch() && nb.moves().isNotEmpty()) return nb
        }
        return deal()
    }

    /**
     * Plays the swap [a]↔[b] and every cascade after it. Returns the steps (empty if the swap does nothing,
     * in which case the fruits swap back).
     */
    fun play(start: Board, a: Int, b: Int): List<Step> {
        val ta = start.cells[a] ?: return emptyList(); val tb = start.cells[b] ?: return emptyList()
        var board = start.swapped(a, b)
        val steps = ArrayList<Step>()
        // Rainbow: clears every fruit of the other one's kind (two rainbows: the whole board).
        if (ta.special == Special.RAINBOW || tb.special == Special.RAINBOW) {
            val other = if (ta.special == Special.RAINBOW) tb else ta
            val clear = if (other.special == Special.RAINBOW) board.cells.indices.toSet()
            else board.cells.indices.filter { board.cells[it]?.kind == other.kind || it == a || it == b }.toSet()
            steps += resolve(board, expand(board, clear), emptyMap())
            board = steps.last().board
        } else {
            if (!board.hasMatch()) return emptyList()
        }
        var moved = setOf(a, b)
        while (true) {
            val runs = board.runs()
            if (runs.isEmpty()) break
            val made = makeSpecials(board, runs, moved)
            val clear = expand(board, runs.flatten().toSet())
            steps += resolve(board, clear, made)
            board = steps.last().board
            moved = emptySet()
        }
        return steps
    }

    /** New special fruits from runs of 4 and 5, placed where the player moved (or in the middle of the run). */
    private fun makeSpecials(b: Board, runs: List<List<Int>>, moved: Set<Int>): Map<Int, Tile> {
        val out = HashMap<Int, Tile>()
        for (run in runs) {
            if (run.size < 4) continue
            val at = run.firstOrNull { it in moved } ?: run[run.size / 2]
            val horizontal = run[1] - run[0] == 1
            val sp = if (run.size >= 5) Special.RAINBOW else if (horizontal) Special.COL else Special.ROW
            out[at] = Tile(nextId++, b.cells[at]!!.kind, sp)
        }
        return out
    }

    /** Adds what striped fruits inside [clear] also clear (chains). */
    private fun expand(b: Board, clear: Set<Int>): Set<Int> {
        val all = clear.toMutableSet(); val queue = ArrayDeque(clear)
        val fired = HashSet<Int>()
        while (queue.isNotEmpty()) {
            val i = queue.removeFirst(); val t = b.cells[i] ?: continue
            if (!fired.add(i)) continue
            val extra = when (t.special) {
                Special.ROW -> (0 until b.w).map { (i / b.w) * b.w + it }
                Special.COL -> (0 until b.h).map { it * b.w + i % b.w }
                else -> emptyList()
            }
            for (e in extra) if (all.add(e)) queue += e
        }
        return all
    }

    /** Clears [clear] (except where a new special is made), drops fruits down and fills the gaps from above. */
    private fun resolve(b: Board, clear: Set<Int>, made: Map<Int, Tile>): Step {
        val collected = IntArray(kinds)
        val nb = b.copy()
        for (i in clear) {
            val t = nb.cells[i] ?: continue
            collected[t.kind]++
            nb.cells[i] = null
        }
        for ((i, t) in made) nb.cells[i] = t
        val spawnedFrom = HashMap<Int, Int>()          // tile id → row it falls from (negative = above the board)
        for (c in 0 until w) {
            var write = h - 1
            for (r in h - 1 downTo 0) {
                val t = nb.cells[r * w + c] ?: continue
                nb.cells[r * w + c] = null; nb.cells[write * w + c] = t; write--
            }
            var above = -1
            for (r in write downTo 0) { val t = newTile(); nb.cells[r * w + c] = t; spawnedFrom[t.id] = above--; }
        }
        return Step(clear - made.keys, made, collected, nb, spawnedFrom)
    }
}

/** A level: collect [goals] (fruit kind → how many) within [moves] swaps. */
data class Level(val number: Int, val kinds: Int, val goals: Map<Int, Int>, val moves: Int, val seed: Long)

object Levels {
    const val COUNT = 60
    const val W = 7
    const val H = 8

    /** Fruit kinds and goals for level [n] (gentle growth). The move limit comes from [MOVES]. */
    fun level(n: Int): Level {
        val r = Random(n * 4_271L + 99)
        val kinds = if (n <= 12) 4 else 5
        val goalKinds = when { n <= 6 -> 1; n <= 30 -> 2; else -> 3 }
        val per = when (goalKinds) { 1 -> 12 + n * 2; 2 -> 10 + n / 3; else -> 10 + n / 5 }
        val goals = (0 until kinds).shuffled(r).take(goalKinds).associateWith { per + r.nextInt(0, 3) }
        return Level(n, kinds, goals, MOVES.getOrElse(n - 1) { 30 }, n * 7_919L + 3)
    }

    /**
     * Move limits, calibrated by LogicTest.calibrate: a greedy bot plays each level with 5 different refills,
     * limit = its worst result × 1.5 + 3 (children play less sharply than a bot), at least 15.
     */
    val MOVES = intArrayOf(
        15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 15, 22, 25, 21,
        18, 18, 21, 21, 19, 18, 28, 19, 21, 22, 21, 22, 19, 24, 25,
        21, 25, 18, 19, 21, 28, 22, 16, 19, 19, 24, 22, 19, 33, 21,
        24, 19, 25, 24, 25, 30, 24, 19, 30, 30, 24, 25, 22, 22, 30,
    )

    fun daily(epochDay: Long): Level {
        val r = Random(epochDay * 31 + 5)
        val kinds = 5
        val goals = (0 until kinds).shuffled(r).take(3).associateWith { 14 + r.nextInt(0, 4) }
        return Level(-1, kinds, goals, 26, epochDay * 977 + 1)
    }

    /** 3 stars with ≥ 30 % of moves left, 2 with ≥ 10 %, else 1. */
    fun stars(movesLeft: Int, moves: Int): Int = when {
        movesLeft * 10 >= moves * 3 -> 3
        movesLeft * 10 >= moves -> 2
        else -> 1
    }
}
