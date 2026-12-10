package com.mayank.bubblebrigade

import kotlin.math.hypot
import kotlin.random.Random

class Kind(val name: String, val cost: Int, val range: Float, val power: Float, val every: Float, val splash: Float, val slow: Boolean, val from: Int)
class Mud(val type: Int, val full: Float) { var hp = full; var at = 0f; var slow = 0f; var id = 0 }
class Tower(val kind: Int, val x: Int, val y: Int) { var level = 1; var wait = 0f; var spent = 0
    val range get() = Yard.KINDS[kind].range + (level - 1) * .3f
    val power get() = Yard.KINDS[kind].power * (if (level == 1) 1f else if (level == 2) 1.8f else 3.2f) }
class Pop(val x0: Float, val y0: Float, val x1: Float, val y1: Float, val kind: Int) { var age = 0f }

/** Mud blobs slide along the path to the clean house; bubble machines wash them away. */
class Yard(val n: Int, day: Long = 0, val tough: Float = strength(n)) {
    private val k = if (n == 0) 70 else n
    private val r = Random(if (n == 0) day * 997 + 13 else n * 3_571L)
    val path: List<Pair<Int, Int>>
    val towers = mutableListOf<Tower>(); val muds = mutableListOf<Mud>(); val pops = mutableListOf<Pop>()
    var coins = 150; private set
    var lives = LIVES; private set
    var wave = 0; private set                  // waves started so far
    val waves = (4 + k / 22).coerceAtMost(10)
    var rest = 0f; private set                 // seconds until the next wave comes by itself
    var washed = 0; private set
    private val coming = ArrayDeque<Int>(); private var gap = 0f; private var ids = 0

    init {
        val p = mutableListOf<Pair<Int, Int>>(); var x = 1 + r.nextInt(W - 2); var y = 0
        fun go(nx: Int, ny: Int) { while (x != nx || y != ny) { p += x to y; x += nx.compareTo(x); y += ny.compareTo(y) } }
        var ty = 1 + r.nextInt(2); var right = x < W / 2
        while (ty < H - 1) { go(x, ty); go(if (right) W - 1 - r.nextInt(3) else r.nextInt(3), y); right = !right; ty += 2 + r.nextInt(2) }
        go(x, H - 1); p += x to y
        path = p
    }
    val won get() = wave == waves && muds.isEmpty() && coming.isEmpty() && lives > 0
    val lost get() = lives <= 0
    val busy get() = muds.isNotEmpty() || coming.isNotEmpty()
    val stars get() = when { !won -> 0; lives >= LIVES - 1 -> 3; lives >= LIVES / 2 -> 2; else -> 1 }
    fun unlocked(i: Int) = k >= KINDS[i].from
    fun tower(x: Int, y: Int) = towers.firstOrNull { it.x == x && it.y == y }
    fun free(x: Int, y: Int) = x in 0 until W && y in 0 until H && (x to y) !in path && tower(x, y) == null
    fun build(i: Int, x: Int, y: Int): Boolean { val c = KINDS[i].cost; if (!unlocked(i) || !free(x, y) || coins < c) return false; coins -= c; towers += Tower(i, x, y).apply { spent = c }; return true }
    fun upPrice(t: Tower) = KINDS[t.kind].cost * (if (t.level == 1) 9 else 16) / 10
    fun upgrade(t: Tower): Boolean { if (t.level >= 3 || coins < upPrice(t)) return false; coins -= upPrice(t); t.spent += upPrice(t); t.level++; return true }
    fun sell(t: Tower) { if (towers.remove(t)) coins += t.spent * 7 / 10 }

    fun next(): Boolean {
        if (wave >= waves || busy || lost) return false
        wave++; rest = 0f
        val size = 5 + k / 14 + wave; val q = mutableListOf<Int>()
        repeat(size) { q += when { k >= 12 && it % 5 == 4 -> 2; k >= 5 && r.nextInt(4) == 0 -> 1; else -> 0 } }
        if (wave == waves && k % 10 == 0) q += 3
        coming += q; gap = 0f
        return true
    }
    fun pos(at: Float): Pair<Float, Float> { val i = at.toInt().coerceIn(0, path.size - 1); val j = (i + 1).coerceAtMost(path.size - 1); val f = (at - i).coerceIn(0f, 1f); return path[i].first + (path[j].first - path[i].first) * f to path[i].second + (path[j].second - path[i].second) * f }

    fun step(dt: Float) {
        if (lost || won) return
        if (coming.isNotEmpty()) { gap -= dt; if (gap <= 0f) { val t = coming.removeFirst(); val hp = HP[t] * tough * (1f + .17f * (wave - 1)); muds += Mud(t, hp).apply { id = ids++ }; gap = if (t == 1) .5f else .8f } }
        for (m in muds) { m.slow -= dt; m.at += SPEED[m.type] * (if (m.slow > 0) .5f else 1f) * dt }
        muds.removeAll { m -> (m.at >= path.size - 1).also { if (it) lives = (lives - if (m.type == 3) 4 else 1).coerceAtLeast(0) } }
        for (t in towers) {
            t.wait -= dt; if (t.wait > 0) continue
            val kd = KINDS[t.kind]
            val aim = muds.filter { val (x, y) = pos(it.at); hypot(x - t.x, y - t.y) <= t.range }.maxByOrNull { if (kd.slow && it.slow > .3f) it.at - 100f else it.at } ?: continue
            t.wait = kd.every; val (ax, ay) = pos(aim.at)
            pops += Pop(t.x.toFloat(), t.y.toFloat(), ax, ay, t.kind)
            for (m in if (kd.splash > 0) muds.filter { val (x, y) = pos(it.at); hypot(x - ax, y - ay) <= kd.splash } else listOf(aim)) { m.hp -= t.power; if (kd.slow) m.slow = 1.2f }
        }
        muds.removeAll { m -> (m.hp <= 0).also { if (it) { coins += GAIN[m.type]; washed++ } } }
        for (q in pops) q.age += dt; pops.removeAll { it.age > .35f }
        if (!busy && wave in 1 until waves) { if (rest <= 0f) { rest = 10f; coins += 20 }; rest -= dt; if (rest <= .05f) next() }
    }

    companion object {
        const val W = 7; const val H = 10; const val LIVES = 10; const val PER = 20; const val WORLDS = 8; const val COUNT = PER * WORLDS
        val KINDS = listOf(Kind("Bubbler", 50, 1.8f, 10f, .6f, 0f, false, 1), Kind("Bucket", 90, 1.6f, 15f, 1.3f, .95f, false, 4), Kind("Breeze", 70, 1.7f, 4f, .7f, .7f, true, 8), Kind("Rainbow", 140, 3.1f, 50f, 1.8f, 0f, false, 14))
        val HP = listOf(30f, 20f, 95f, 420f); val SPEED = listOf(.85f, 1.45f, .6f, .42f); val GAIN = listOf(6, 5, 13, 60)
        /** How tough the mud is: a share of what the test player can still beat with nearly all its lives (Strength.kt). */
        fun strength(n: Int): Float { val k = if (n == 0) 70 else n; return Strength.T[k - 1] * (.42f + .33f * (k - 1) / (COUNT - 1)) * (if (n == 0) .8f else 1f) }
    }
}

/** A steady test player: machines where they see most path, then upgrades. Also calibrates the levels. */
class Player(val y: Yard) {
    private fun seen(i: Int, x: Int, yy: Int) = y.path.count { (a, b) -> hypot((a - x).toFloat(), (b - yy).toFloat()) <= Yard.KINDS[i].range }
    /** What to do now: build (kind, x, y), or upgrade the machine at (x, y) when kind is -1, or null to save up. */
    fun wish(): Triple<Int, Int, Int>? {
        val have = y.towers.size
        val kind = listOf(0, 0, 1, 3, 2, 0, 1, 3, 1, 3).let { o -> o[have % o.size] }.let { if (y.unlocked(it)) it else 0 }
        val up = y.towers.filter { it.level < 3 }.minByOrNull { it.level * 100 + y.upPrice(it) }
        if (have >= 4 && up != null && (have >= 10 || have % 2 == 0 && up.level == 1 || have >= 7)) return if (y.coins >= y.upPrice(up)) Triple(-1, up.x, up.y) else null
        if (y.coins < Yard.KINDS[kind].cost) return null
        val spot = (0 until Yard.W * Yard.H).map { it % Yard.W to it / Yard.W }.filter { y.free(it.first, it.second) }.maxByOrNull { (a, b) -> seen(kind, a, b) * 100 - b } ?: return null
        return Triple(kind, spot.first, spot.second)
    }
    fun act() { while (true) { val (k, a, b) = wish() ?: return; if (!(if (k < 0) y.upgrade(y.tower(a, b)!!) else y.build(k, a, b))) return } }
    fun run(): Yard { act(); y.next(); var t = 0; while (!y.won && !y.lost && t++ < 60_000) { act(); y.step(1 / 30f) }; return y }
}
