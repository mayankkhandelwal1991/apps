package com.mayank.animalrescuepuzzle

import kotlin.random.Random

/** Road openings of a tile as a bit mask. */
object Dir {
    const val N = 1; const val E = 2; const val S = 4; const val W = 8
    val all = listOf(N, E, S, W)
    fun opposite(d: Int) = when (d) { N -> S; S -> N; E -> W; else -> E }
    fun dc(d: Int) = when (d) { E -> 1; W -> -1; else -> 0 }
    fun dr(d: Int) = when (d) { S -> 1; N -> -1; else -> 0 }
    /** Turns a mask a quarter clockwise [times] times. */
    fun rotate(mask: Int, times: Int): Int { var m = mask; repeat(((times % 4) + 4) % 4) { m = ((m shl 1) or (m shr 3)) and 15 }; return m }
}

/**
 * A puzzle: a [w]×[h] meadow. The lost animal waits left of row [startRow], its home is right of row [goalRow].
 * [solved] holds each tile's road in the solved position (0 = no road: rock or flowers), [turns] the starting
 * quarter-turns the player sees. [path] is the road that was built when the level was made.
 */
data class Level(
    val number: Int, val w: Int, val h: Int, val startRow: Int, val goalRow: Int,
    val solved: IntArray, val turns: IntArray, val path: List<Int>, val animal: Int,
)

class Puzzle(val level: Level) {
    val turns: IntArray = level.turns.copyOf()
    var taps = 0
    fun mask(i: Int) = Dir.rotate(level.solved[i], turns[i])
    fun tap(i: Int) { if (level.solved[i] != 0) { turns[i] = (turns[i] + 1) % 4; taps++ } }

    /** Tiles reachable from the animal along joined roads, in walking order (BFS parents), and whether home is reached. */
    fun reach(): Pair<List<Int>, Boolean> {
        val w = level.w; val h = level.h
        val start = level.startRow * w
        if (mask(start) and Dir.W == 0) return emptyList<Int>() to false
        val seen = LinkedHashMap<Int, Int>(); seen[start] = -1
        val q = ArrayDeque(listOf(start)); var home = false
        while (q.isNotEmpty()) {
            val i = q.removeFirst(); val r = i / w; val c = i % w; val m = mask(i)
            if (c == w - 1 && r == level.goalRow && m and Dir.E != 0) home = true
            for (d in Dir.all) {
                if (m and d == 0) continue
                val nr = r + Dir.dr(d); val nc = c + Dir.dc(d)
                if (nr !in 0 until h || nc !in 0 until w) continue
                val j = nr * w + nc
                if (j !in seen && mask(j) and Dir.opposite(d) != 0) { seen[j] = i; q += j }
            }
        }
        return seen.keys.toList() to home
    }

    val solved get() = reach().second

    /** Walking route from the animal to home through joined roads (empty if not joined yet). */
    fun route(): List<Int> {
        val w = level.w; val start = level.startRow * w; val goal = level.goalRow * w + w - 1
        if (!solved) return emptyList()
        val parent = HashMap<Int, Int>(); parent[start] = -1
        val q = ArrayDeque(listOf(start))
        while (q.isNotEmpty()) {
            val i = q.removeFirst(); if (i == goal && mask(i) and Dir.E != 0) break
            val r = i / w; val c = i % w; val m = mask(i)
            for (d in Dir.all) {
                if (m and d == 0) continue
                val nr = r + Dir.dr(d); val nc = c + Dir.dc(d)
                if (nr !in 0 until level.h || nc !in 0 until w) continue
                val j = nr * w + nc
                if (j !in parent && mask(j) and Dir.opposite(d) != 0) { parent[j] = i; q += j }
            }
        }
        val out = ArrayList<Int>(); var x = goal
        while (x != -1) { out += x; x = parent[x] ?: break }
        return out.reversed()
    }

    /** Taps needed to turn the built road back into place (straights look the same after two turns). */
    val minTaps get() = level.path.sumOf { i ->
        val straight = level.solved[i] == (Dir.N or Dir.S) || level.solved[i] == (Dir.E or Dir.W)
        if (straight) (2 - turns[i] % 2) % 2 else (4 - turns[i]) % 4
    }
}

object Levels {
    const val COUNT = 60

    fun size(n: Int) = when { n <= 8 -> 3 to 4; n <= 20 -> 4 to 5; n <= 40 -> 5 to 6; else -> 6 to 7 }

    fun level(n: Int): Level = make(n, n * 3_571L + 17)
    fun daily(epochDay: Long): Level = make(-1, epochDay * 911 + 3, 5 to 6)

    fun make(n: Int, seed: Long, wh: Pair<Int, Int> = size(n)): Level {
        val r = Random(seed)
        val (w, h) = wh
        repeat(400) {
            val sr = r.nextInt(h); val gr = r.nextInt(h)
            val path = walk(w, h, sr, gr, r) ?: return@repeat
            if (path.size < w + (h / 2)) return@repeat                      // a little winding, not a straight line
            val solved = IntArray(w * h)
            for ((k, i) in path.withIndex()) {
                val prev = if (k == 0) i - 1 else path[k - 1]
                val next = if (k == path.lastIndex) i + 1 else path[k + 1]
                solved[i] = dirTo(i, prev, w) or dirTo(i, next, w)
            }
            // Other tiles: mostly decoy roads (corners, straights, a few T-junctions), some rocks and flowers.
            val tPart = if (n in 1..10) 0.0 else 0.18
            for (i in solved.indices) if (solved[i] == 0) solved[i] = when {
                r.nextDouble() < 0.16 -> 0
                r.nextDouble() < tPart -> Dir.rotate(Dir.N or Dir.E or Dir.S, r.nextInt(4))
                r.nextBoolean() -> Dir.rotate(Dir.N or Dir.E, r.nextInt(4))
                else -> Dir.rotate(Dir.N or Dir.S, r.nextInt(2))
            }
            val turns = IntArray(w * h) { if (solved[it] == 0) 0 else r.nextInt(4) }
            for (i in path) if (r.nextDouble() < 0.85) turns[i] = 1 + r.nextInt(3)   // most of the road starts turned
            val lv = Level(n, w, h, sr, gr, solved, turns, path, r.nextInt(Animals.COUNT))
            if (!Puzzle(lv).solved && Puzzle(lv).minTaps >= 2) return lv
        }
        error("could not make level $n")
    }

    private fun dirTo(i: Int, j: Int, w: Int): Int = when (j - i) { 1 -> Dir.E; -1 -> Dir.W; w -> Dir.S; else -> Dir.N }

    /** Random self-avoiding road from the left edge (row [sr]) to the right edge (row [gr]). */
    private fun walk(w: Int, h: Int, sr: Int, gr: Int, r: Random): List<Int>? {
        val path = ArrayList<Int>(); val used = BooleanArray(w * h)
        var budget = 3_000
        fun go(i: Int): Boolean {
            if (--budget < 0) return false
            path += i; used[i] = true
            if (i == gr * w + w - 1 && path.size >= w) return true
            val c = i % w; val row = i / w
            val dirs = Dir.all.shuffled(r).sortedBy { if (it == Dir.E) r.nextInt(3) else r.nextInt(4) }
            for (d in dirs) {
                val nr = row + Dir.dr(d); val nc = c + Dir.dc(d)
                if (nr !in 0 until h || nc !in 0 until w) continue
                val j = nr * w + nc
                if (!used[j] && go(j)) return true
            }
            path.removeAt(path.lastIndex); used[i] = false; return false
        }
        return if (go(sr * w)) path else null
    }

    /** 3 stars within 2 taps of the fewest needed, 2 stars within double + 4, else 1. */
    fun stars(taps: Int, minTaps: Int) = when { taps <= minTaps + 2 -> 3; taps <= minTaps * 2 + 4 -> 2; else -> 1 }
}

object Animals {
    const val COUNT = 6
    val names = listOf("Puppy", "Kitten", "Bunny", "Duckling", "Piglet", "Lamb")
}
