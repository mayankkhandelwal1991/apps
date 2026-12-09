package com.mayank.rocketlander

import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

const val W = 10f
const val H = 16f
const val GROUND = 15f
const val GRAVITY = 2.2f
const val THRUST = 4.6f
const val SIDE = 2.6f
const val HALF_W = .45f
const val FOOT = .6f            // centre to feet

enum class Event { NONE, LIFTOFF, LANDED, DELIVERED, DONE, BUMP }

/** A landing pad on a pillar. [amp] > 0 makes it slide side to side. */
class Pad(val cx: Float, val top: Float, val w: Float, val amp: Float = 0f, val speed: Float = .5f) {
    fun x(t: Float) = cx + amp * sin(t * speed * 2 * Math.PI.toFloat())
    fun vx(t: Float) = amp * speed * 2 * Math.PI.toFloat() * kotlin.math.cos(t * speed * 2 * Math.PI.toFloat())
}

class Level(val n: Int, val pads: List<Pad>, val wind: Float, val safe: Float)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 53 + 1 else n * 6_151L)
        val count = when { k <= 5 -> 1; k <= 20 -> 2; else -> 3 }
        // Lay the pads out left to right so they always fit: share the spare room at random.
        val w = when { k <= 10 -> 2.2f; k <= 20 -> 1.8f; else -> 1.6f }
        val slider = if (k > 20) r.nextInt(count) else -1
        val amps = List(count) { if (it == slider) .6f else 0f }
        val gap = 1.1f; val edge = .35f
        val need = amps.sumOf { (w + 2 * it).toDouble() }.toFloat() + gap * (count - 1) + 2 * edge
        val cuts = List(count + 1) { r.nextFloat() }; val sum = cuts.sum()
        val spare = (W - need) * .9f
        val pads = mutableListOf<Pad>()
        var x = edge + spare * cuts[0] / sum
        for (i in 0 until count) {
            x += amps[i] + w / 2
            pads += Pad(x, 8.5f + r.nextFloat() * 5f, w, amps[i])
            x += w / 2 + amps[i] + gap + spare * cuts[i + 1] / sum
        }
        val wind = if (k > 12) (if (r.nextBoolean()) 1 else -1) * (.25f + r.nextFloat() * .25f) else 0f
        return Level(n, pads, wind, safe = if (k <= 5) 3.2f else 2.6f)
    }
}

/** The rocket. Fixed 1/120 s steps: the same holds always give the same flight. */
class Flight(val level: Level) {
    var x = W / 2; var y = 2f
    var vx = 0f; var vy = 0f
    var t = 0f; private set
    var target = 0; private set
    var bumps = 0; private set
    var landedOn = -2; private set          // -2 flying, -1 ground, else pad index
    var thrust = false
    var dir = 0                             // -1 left, 0 straight, 1 right (only while thrusting)
    private var acc = 0f
    private var lastBump = -9f             // one push against a pillar counts once
    val done get() = target >= level.pads.size
    val flying get() = landedOn == -2

    fun step(dt: Float): Event {
        var ev = Event.NONE
        acc += dt
        while (acc >= STEP - 1e-6f && !done) { acc -= STEP; val e = sub(); if (e.ordinal > ev.ordinal) ev = e }
        return ev
    }

    private fun sub(): Event {
        val h = STEP; t += h
        if (!flying) {
            if (!thrust) { if (landedOn >= 0) x += level.pads[landedOn].vx(t) * h; return Event.NONE }
            landedOn = -2; vy = -.5f
            return Event.LIFTOFF
        }
        val ax = (if (thrust) dir * SIDE else 0f) + level.wind
        vx = (vx + ax * h) * (1 - .6f * h)
        vy = (vy + (GRAVITY - if (thrust) THRUST else 0f) * h).coerceIn(-4f, 6f)
        val oldFeet = y + FOOT
        x += vx * h; y += vy * h
        var ev = Event.NONE
        if (x < .5f) { x = .5f; vx = abs(vx) * .5f }
        if (x > W - .5f) { x = W - .5f; vx = -abs(vx) * .5f }
        if (y < 1f) { y = 1f; vy = maxOf(vy, 0f) }
        // pillars push the rocket out sideways (a little bonk)
        for (p in level.pads) {
            val px = p.x(t); val half = p.w / 2 * .45f
            if (y + FOOT > p.top + .35f && abs(x - px) < half + HALF_W) {
                x = px + (if (x < px) -1 else 1) * (half + HALF_W); vx = -vx * .5f
                if (t - lastBump > .5f) { bumps++; lastBump = t; ev = Event.BUMP }
            }
        }
        val feet = y + FOOT
        for ((i, p) in level.pads.withIndex()) {
            val px = p.x(t)
            if (abs(x - px) <= p.w / 2 + .15f && feet >= p.top && oldFeet <= p.top + .3f) return touch(i, p.top, p.vx(t))
        }
        if (feet >= GROUND) return touch(-1, GROUND, 0f)
        return ev
    }

    private fun touch(i: Int, top: Float, surfaceVx: Float): Event {
        y = top - FOOT
        if (vy > level.safe || abs(vx - surfaceVx) > 2f) { vy = -maxOf(1.5f, vy * .45f); bumps++; return Event.BUMP }
        vy = 0f; vx = 0f; landedOn = i
        if (i == target) { target++; return if (done) Event.DONE else Event.DELIVERED }
        return Event.LANDED
    }

    val stars get() = when { bumps == 0 -> 3; bumps <= 2 -> 2; else -> 1 }

    companion object { const val STEP = 1f / 120f }
}

/** A calm pilot: cruise above the pads, slide over the target, sink down gently. Used by tests and the demo. */
object Autopilot {
    fun decide(f: Flight): Pair<Boolean, Int> {
        if (f.done) return false to 0
        val p = f.level.pads[f.target]
        val dx = p.cx - f.x            // a sliding pad always covers the middle of its slide: wait there
        if (!f.flying) return (f.landedOn != f.target) to 0
        val cruise = (f.level.pads.minOf { it.top } - 2.6f).coerceAtLeast(2f)
        val over = abs(dx) < .3f
        val wantVx = if (!over && f.y > cruise + .8f) 0f else (dx * .9f).coerceIn(-2f, 2f)     // climb before crossing
        val side = wantVx - f.vx
        val dir = if (side > .2f) 1 else if (side < -.2f) -1 else 0
        val wantVy = if (!over) ((cruise - f.y) * 1.2f).coerceIn(-2f, 1.6f)
            else if (p.top - (f.y + FOOT) > 1.6f) 1.4f else .7f
        val thrust = f.vy > wantVy || (dir != 0 && f.vy > wantVy - .8f)
        return thrust to (if (thrust) dir else 0)
    }
}
