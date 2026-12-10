package com.mayank.cometkeeper

import kotlin.math.*
import kotlin.random.Random

class Rock(var x: Float, var y: Float, val type: Int, var hp: Float) { var hit = 0f; var orb = 0f }
class Spark(var x: Float, var y: Float, val vx: Float, val vy: Float) { var life = 1.1f }
class Gem(var x: Float, var y: Float)
class Boost(val emoji: String, val name: String, val text: String)

/** Fly the keeper ship; it shoots sparks by itself. Last until the timer ends; gems bring boosts. */
class Space(val n: Int, day: Long = 0, val tough: Float = Strength.of(n)) {
    private val k = if (n == 0) 50 else n
    private val r = Random(if (n == 0) day * 619 + 29 else n * 2_903L)
    val length = (40 + k / 3).coerceAtMost(80).toFloat()
    var time = 0f; private set
    var x = W / 2; var y = H / 2; var hearts = HEARTS; var safe = 0f
    var gems = 0; private set
    var level = 1; private set
    val got = IntArray(BOOSTS.size)
    val rocks = mutableListOf<Rock>(); val sparks = mutableListOf<Spark>(); val drops = mutableListOf<Gem>()
    var offer: List<Int> = emptyList(); private set
    var broken = 0; private set
    var nova = 4f; private set
    private var spawn = 0f; private var gun = 0f; private var bossDue = k % 5 == 0
    var spin = 0f; private set

    val won get() = time >= length && hearts > 0
    val lost get() = hearts <= 0
    val need get() = 4 + level * 3
    val stars get() = when { !won -> 0; hearts >= HEARTS - 1 -> 3; hearts >= 3 -> 2; else -> 1 }
    val speed get() = 3.6f + got[3] * .5f
    val power get() = 10f + got[1] * 5f
    val magnet get() = 1.3f + got[4] * .7f

    fun choose(i: Int) { if (i !in offer) return; got[i]++; if (i == 7) hearts = min(hearts + 1, HEARTS); offer = emptyList() }
    private fun edge(): Pair<Float, Float> = when (r.nextInt(4)) { 0 -> r.nextFloat() * W to -.6f; 1 -> r.nextFloat() * W to H + .6f; 2 -> -.6f to r.nextFloat() * H; else -> W + .6f to r.nextFloat() * H }
    private fun add(t: Int, at: Pair<Float, Float> = edge()) { rocks += Rock(at.first, at.second, t, HP[t] * (.6f + .4f * tough) * (1f + time / length * .5f)) }
    private fun shatter(q: Rock) { broken++; drops += Gem(q.x, q.y); if (q.type == 2) repeat(2) { add(1, q.x + (it - .5f) to q.y) }; if (q.type == 3) repeat(6) { drops += Gem(q.x + r.nextFloat() - .5f, q.y + r.nextFloat() - .5f) } }

    /** One moment with the stick pushed to ([dx], [dy]) (each -1..1). Nothing moves while a boost is on offer. */
    fun step(dt: Float, dx: Float, dy: Float) {
        if (won || lost || offer.isNotEmpty()) return
        time += dt; safe -= dt; spin += dt * 2.6f
        val l = hypot(dx, dy); if (l > .05f) { val f = speed * dt * min(1f, l) / l; x = (x + dx * f).coerceIn(.4f, W - .4f); y = (y + dy * f).coerceIn(.4f, H - .4f) }
        spawn -= dt
        if (spawn <= 0f && rocks.size < 45) {
            spawn = (1.25f / tough * (1f - time / length * .3f)).coerceAtLeast(.22f)
            val q = r.nextInt(10); add(when { k >= 8 && q == 0 -> 2; k >= 3 && q <= 3 -> 1; else -> 0 })
        }
        if (bossDue && time > length * .6f) { bossDue = false; add(3) }
        for (q in rocks) { q.hit -= dt; q.orb -= dt; val d = hypot(x - q.x, y - q.y).coerceAtLeast(.01f); val s = PACE[q.type] * (1f + k * .001f); q.x += (x - q.x) / d * s * dt; q.y += (y - q.y) / d * s * dt }
        for (i in rocks.indices) for (j in i + 1 until rocks.size) { val a = rocks[i]; val b = rocks[j]; val d = hypot(a.x - b.x, a.y - b.y); val m = (SIZE[a.type] + SIZE[b.type]) * .8f; if (d in .001f..m) { val p = (m - d) / d * .25f; a.x += (a.x - b.x) * p; a.y += (a.y - b.y) * p; b.x -= (a.x - b.x) * p; b.y -= (a.y - b.y) * p } }
        gun -= dt
        if (gun <= 0f) rocks.filter { it.x in -.3f..W + .3f && it.y in -.3f..H + .3f }.minByOrNull { hypot(it.x - x, it.y - y) }?.let { q ->
            if (hypot(q.x - x, q.y - y) < 5.5f) { gun = .55f * .84f.pow(got[0]); val a = atan2(q.y - y, q.x - x); val c = 1 + got[2]; for (i in 0 until c) { val b = a + (i - (c - 1) / 2f) * .16f; sparks += Spark(x, y, cos(b) * 9f, sin(b) * 9f) } } }
        for (s in sparks) { s.x += s.vx * dt; s.y += s.vy * dt; s.life -= dt }
        for (s in sparks) if (s.life > 0) rocks.firstOrNull { hypot(it.x - s.x, it.y - s.y) < SIZE[it.type] + .15f }?.let { it.hp -= power; it.hit = .12f; s.life = 0f }
        sparks.removeAll { it.life <= 0 }
        for (i in 0 until got[5]) { val a = spin + i * 6.283f / got[5]; val ox = x + cos(a) * 1.25f; val oy = y + sin(a) * 1.25f; for (q in rocks) if (q.orb <= 0 && hypot(q.x - ox, q.y - oy) < SIZE[q.type] + .25f) { q.hp -= power * .8f; q.hit = .12f; q.orb = .35f } }
        if (got[6] > 0) { nova -= dt; if (nova <= 0f) { nova = 4.5f - got[6] * .5f; for (q in rocks) if (hypot(q.x - x, q.y - y) < NOVA) { q.hp -= power * (1f + got[6] * .5f); q.hit = .2f } } }
        val gone = rocks.filter { it.hp <= 0 }; rocks.removeAll(gone); gone.forEach(::shatter)
        if (safe <= 0f && rocks.any { hypot(it.x - x, it.y - y) < SIZE[it.type] * .85f + .28f }) { hearts--; safe = 1.6f; for (q in rocks) { val d = hypot(q.x - x, q.y - y).coerceAtLeast(.01f); if (d < 2f) { q.x += (q.x - x) / d * 1.2f; q.y += (q.y - y) / d * 1.2f } } }
        for (g in drops) { val d = hypot(g.x - x, g.y - y); if (d < magnet && d > .01f) { g.x += (x - g.x) / d * 8f * dt; g.y += (y - g.y) / d * 8f * dt } }
        if (drops.removeAll { (hypot(it.x - x, it.y - y) < .45f).also { t -> if (t) gems++ } } && gems >= need) { gems -= need; level++; offer = BOOSTS.indices.filter { got[it] < (if (it == 7) 9 else 5) && (it != 7 || hearts < HEARTS) }.shuffled(r).take(3) }
    }
    companion object {
        const val W = 8f; const val H = 12f; const val HEARTS = 5; const val NOVA = 2.4f; const val PER = 20; const val WORLDS = 8; const val COUNT = PER * WORLDS
        val HP = listOf(12f, 9f, 38f, 320f); val PACE = listOf(.85f, 1.35f, .62f, .55f); val SIZE = listOf(.34f, .25f, .52f, .85f)
        val BOOSTS = listOf(Boost("⚡", "Quick sparks", "Shoot faster"), Boost("💪", "Strong sparks", "Hit harder"), Boost("✨", "More sparks", "One more each time"), Boost("🚀", "Fast engine", "Fly faster"), Boost("🧲", "Gem magnet", "Pull gems in"), Boost("🛡️", "Guard star", "A star circles you"), Boost("💫", "Star burst", "A ring of light"), Boost("❤️", "Heart", "One heart back"))
    }
}

/** A careful test pilot: keeps away from rocks and walls, drifts towards gems. */
class Pilot(private val s: Space) {
    fun stick(): Pair<Float, Float> {
        var dx = 0f; var dy = 0f
        for (q in s.rocks) { val d = hypot(s.x - q.x, s.y - q.y) - Space.SIZE[q.type]; if (d < 3.2f) { val f = 1.6f / d.coerceAtLeast(.2f).pow(2); dx += (s.x - q.x) / (d + 1) * f; dy += (s.y - q.y) / (d + 1) * f } }
        val wall = { v: Float, m: Float -> 1.1f / v.coerceAtLeast(.15f).pow(2) - 1.1f / (m - v).coerceAtLeast(.15f).pow(2) }
        dx += wall(s.x, Space.W) * .5f; dy += wall(s.y, Space.H) * .5f
        s.drops.minByOrNull { hypot(it.x - s.x, it.y - s.y) }?.let { val d = hypot(it.x - s.x, it.y - s.y); if (d > .1f) { dx += (it.x - s.x) / d * .7f; dy += (it.y - s.y) / d * .7f } }
        val l = hypot(dx, dy); return if (l < .01f) 0f to 0f else dx / l to dy / l
    }
    fun pick() = listOf(2, 1, 0, 5, 6, 7, 3, 4).first { it in s.offer }
    fun run(): Space { while (!s.won && !s.lost) { if (s.offer.isNotEmpty()) s.choose(pick()); val (a, b) = stick(); s.step(1 / 60f, a, b) }; return s }
}
