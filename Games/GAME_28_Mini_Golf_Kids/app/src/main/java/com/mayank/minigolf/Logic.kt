package com.mayank.minigolf

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

const val W = 10f
const val H = 16f
const val BALL = .28f
const val HOLE = .42f
const val MAX_SPEED = 16f
const val PULL = 4f            // drag of 1 unit = 4 units/s of speed

class Block(val l: Float, val t: Float, val r: Float, val b: Float)
class Bumper(val x: Float, val y: Float, val r: Float)
class Course(val name: String, val par: Int, val sx: Float, val sy: Float, val hx: Float, val hy: Float,
             val blocks: List<Block> = emptyList(), val bumpers: List<Bumper> = emptyList(), val sand: List<Block> = emptyList())

enum class Event { NONE, BOUNCE, BUMP, SAND, STOP, SINK }

object Courses {
    private fun b(l: Number, t: Number, r: Number, bb: Number) = Block(l.toFloat(), t.toFloat(), r.toFloat(), bb.toFloat())
    private fun u(x: Number, y: Number, r: Number) = Bumper(x.toFloat(), y.toFloat(), r.toFloat())
    val base = listOf(
        Course("Straight", 2, 5f, 13f, 5f, 3f),
        Course("Bumper", 2, 5f, 13f, 5f, 3f, bumpers = listOf(u(5, 8, .8))),
        Course("Dogleg", 3, 3f, 13f, 3f, 3f, blocks = listOf(b(0, 7, 6.5, 8))),
        Course("Sand Trap", 2, 5f, 13f, 5f, 3f, sand = listOf(b(1.5, 6, 8.5, 9))),
        Course("Zigzag", 3, 2f, 14f, 8f, 2.5f, blocks = listOf(b(0, 10, 6, 10.6), b(4, 5.4, 10, 6))),
        Course("Pinball", 2, 5f, 13.5f, 5f, 2.5f, bumpers = listOf(u(3, 6, .7), u(7, 6, .7), u(5, 9, .7))),
        Course("Gate", 2, 5f, 13f, 5f, 3f, blocks = listOf(b(0, 8, 4, 8.6), b(6, 8, 10, 8.6))),
        Course("Island", 3, 5f, 13f, 5f, 3f, blocks = listOf(b(3.5, 6, 6.5, 9))),
        Course("Corridor", 2, 5f, 14f, 5f, 2f, blocks = listOf(b(0, 4, 3.5, 12), b(6.5, 4, 10, 12))),
        Course("Ring", 2, 5f, 13f, 5f, 3f, bumpers = listOf(u(3.5, 3, .55), u(6.5, 3, .55), u(5, 1.4, .55))),
    )
}

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun course(n: Int, day: Long = 0): Course {
        if (n == DAILY) { val c = Courses.base[(day % 10).toInt()]; return if (day % 2 == 0L) c else mirrorOf(c) }
        val c = Courses.base[(n - 1) % 10]
        return when ((n - 1) / 10) { 0 -> c; 1 -> mirrorOf(c); else -> sandyOf(mirrorOf(c)) }
    }
    private fun mirrorOf(c: Course) = Course(c.name, c.par, W - c.sx, c.sy, W - c.hx, c.hy,
        c.blocks.map { Block(W - it.r, it.t, W - it.l, it.b) }, c.bumpers.map { Bumper(W - it.x, it.y, it.r) }, c.sand.map { Block(W - it.r, it.t, W - it.l, it.b) })
    private fun sandyOf(c: Course) = Course(c.name, c.par + 1, c.sx, c.sy, c.hx, c.hy, c.blocks, c.bumpers,
        c.sand + Block(0f, 10.6f, W, 11.4f))
}

/** The ball on one course. Fixed 1/120 s physics steps, so the same putt always rolls the same way. */
class Golf(val course: Course) {
    var x = course.sx; var y = course.sy
    var vx = 0f; var vy = 0f
    var strokes = 0; private set
    var sunk = false; private set
    var hitBumper = -1; private set
    private var acc = 0f
    val moving get() = vx != 0f || vy != 0f

    fun copy() = Golf(course).also { it.x = x; it.y = y; it.strokes = strokes }

    /** Putt with velocity (px, py). Too gentle (under 1 unit/s) does nothing. */
    fun putt(px: Float, py: Float): Boolean {
        if (moving || sunk) return false
        val s = hypot(px, py); if (s < 1f) return false
        val k = if (s > MAX_SPEED) MAX_SPEED / s else 1f
        vx = px * k; vy = py * k; strokes++; return true
    }

    fun step(dt: Float): Event {
        var ev = Event.NONE
        acc += dt
        while (acc >= H_STEP && moving) { acc -= H_STEP; val e = sub(); if (e.ordinal > ev.ordinal) ev = e }
        if (!moving) acc = 0f
        return ev
    }

    private fun inSand() = course.sand.any { x in it.l..it.r && y in it.t..it.b }

    private fun sub(): Event {
        var ev = Event.NONE
        val h = H_STEP
        val sand = inSand()
        var sp = hypot(vx, vy)
        val dec = if (sand) 14f else 4.5f
        // the hole pulls a slow ball in a little
        val dx = course.hx - x; val dy = course.hy - y; val dh = hypot(dx, dy)
        if (dh < HOLE * 2.2f && sp < 6f && dh > 0f) { vx += dx / dh * 9f * h; vy += dy / dh * 9f * h; sp = hypot(vx, vy) }
        val ns = sp - dec * h
        if (ns <= .12f) { vx = 0f; vy = 0f; return Event.STOP }
        vx *= ns / sp; vy *= ns / sp
        x += vx * h; y += vy * h
        if (sand) ev = Event.SAND
        // walls of the course
        if (x < BALL) { x = BALL; vx = abs(vx) * .8f; ev = Event.BOUNCE }
        if (x > W - BALL) { x = W - BALL; vx = -abs(vx) * .8f; ev = Event.BOUNCE }
        if (y < BALL) { y = BALL; vy = abs(vy) * .8f; ev = Event.BOUNCE }
        if (y > H - BALL) { y = H - BALL; vy = -abs(vy) * .8f; ev = Event.BOUNCE }
        for (b in course.blocks) {
            val cx = x.coerceIn(b.l, b.r); val cy = y.coerceIn(b.t, b.b)
            var nx = x - cx; var ny = y - cy; val d = hypot(nx, ny)
            if (d < BALL) {
                if (d == 0f) { // centre inside: push out the nearest side
                    val m = listOf(x - b.l, b.r - x, y - b.t, b.b - y); val i = m.indices.minBy { m[it] }
                    nx = listOf(-1f, 1f, 0f, 0f)[i]; ny = listOf(0f, 0f, -1f, 1f)[i]
                    x += nx * (m[i] + BALL); y += ny * (m[i] + BALL)
                } else { nx /= d; ny /= d; x = cx + nx * BALL; y = cy + ny * BALL }
                val vn = vx * nx + vy * ny
                if (vn < 0) { vx -= 1.8f * vn * nx; vy -= 1.8f * vn * ny; ev = maxOf(ev, Event.BOUNCE) }
            }
        }
        for ((i, b) in course.bumpers.withIndex()) {
            var nx = x - b.x; var ny = y - b.y; val d = hypot(nx, ny)
            if (d < b.r + BALL && d > 0f) {
                nx /= d; ny /= d; x = b.x + nx * (b.r + BALL); y = b.y + ny * (b.r + BALL)
                val vn = vx * nx + vy * ny
                if (vn < 0) {
                    vx -= 2f * vn * nx; vy -= 2f * vn * ny
                    val s = hypot(vx, vy); val ns2 = minOf(MAX_SPEED, s * 1.1f + 1f); vx *= ns2 / s; vy *= ns2 / s
                    hitBumper = i; ev = Event.BUMP
                }
            }
        }
        val d2 = hypot(course.hx - x, course.hy - y)
        if (d2 < HOLE && hypot(vx, vy) < 7f) { sunk = true; x = course.hx; y = course.hy; vx = 0f; vy = 0f; return Event.SINK }
        return ev
    }

    /** Rolls until the ball stops or sinks (for planning shots). */
    fun roll(maxSeconds: Float = 10f): Golf { var t = 0f; while (moving && t < maxSeconds) { step(H_STEP); t += H_STEP }; return this }

    val stars get() = when { strokes <= course.par -> 3; strokes <= course.par + 2 -> 2; else -> 1 }

    companion object { const val H_STEP = 1f / 120f }
}

/** Shot finder, used by the unit tests, the device tests and the "help me" button. */
object Caddie {
    private fun shots() = sequence { for (a in 0 until 360 step 3) for (s in listOf(4f, 6f, 8f, 10f, 12f, 14f, 16f)) { val r = a * PI / 180; yield((cos(r) * s).toFloat() to (sin(r) * s).toFloat()) } }

    /** Walking distance to the hole on a 0.25 grid, going round blocks. */
    class Field(val c: Course) {
        private val g = .25f; private val nx = (W / g).toInt(); private val ny = (H / g).toInt()
        private val d = IntArray(nx * ny) { Int.MAX_VALUE }
        private fun free(i: Int, j: Int): Boolean { val x = (i + .5f) * g; val y = (j + .5f) * g
            return c.blocks.none { x > it.l - BALL && x < it.r + BALL && y > it.t - BALL && y < it.b + BALL } && c.bumpers.none { hypot(x - it.x, y - it.y) < it.r + BALL } }
        init {
            val q = ArrayDeque<Int>(); val hi = (c.hx / g).toInt(); val hj = (c.hy / g).toInt(); d[hj * nx + hi] = 0; q.add(hj * nx + hi)
            while (q.isNotEmpty()) { val k = q.removeFirst(); val i = k % nx; val j = k / nx
                for ((di, dj) in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) { val a = i + di; val b = j + dj
                    if (a in 0 until nx && b in 0 until ny && d[b * nx + a] == Int.MAX_VALUE && free(a, b)) { d[b * nx + a] = d[k] + 1; q.add(b * nx + a) } } }
        }
        fun at(x: Float, y: Float): Int { val i = (x / g).toInt().coerceIn(0, nx - 1); val j = (y / g).toInt().coerceIn(0, ny - 1); return d[j * nx + i] }
    }

    /** A putt that sinks (and still sinks a little off), else the one that ends nearest the hole by walking distance. */
    fun shot(g: Golf): Pair<Float, Float> {
        val f = Field(g.course)
        var best: Pair<Float, Float>? = null; var bestD = Int.MAX_VALUE
        for ((px, py) in shots()) {
            val r = g.copy().also { it.putt(px, py) }.roll()
            if (r.sunk) {
                val ok = listOf(1.02f, .98f).all { k -> g.copy().also { it.putt(px * k, py * k) }.roll().sunk } &&
                    listOf(.012f, -.012f).all { a -> val c = cos(a); val s = sin(a); g.copy().also { it.putt(px * c - py * s, px * s + py * c) }.roll().sunk }
                if (ok) return px to py
            }
            val d = f.at(r.x, r.y); if (d < bestD) { bestD = d; best = px to py }
        }
        return best!!
    }
}
