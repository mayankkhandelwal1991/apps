package com.mayank.skyhop

import kotlin.math.abs
import kotlin.random.Random

/** A gap between two cloud columns: world x of its centre (in screen widths), gap centre y and height (0..1 of the sky). */
data class Gap(val x: Float, val cy: Float, val h: Float)

class Level(val n: Int, val gaps: List<Gap>, val speed: Float) {
    val end get() = gaps.last().x + .6f
}

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val SPACING = .7f
    const val COL_W = .16f

    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 15 else n
        val r = Random(if (n == DAILY) day * 733 + 1 else n * 4_409L)
        val count = minOf(30, 8 + k * 3 / 4)
        val h = maxOf(.3f, .46f - k * .005f)
        var cy = .5f
        val gaps = List(count) { i ->
            val step = minOf(.25f, .12f + k * .005f)
            cy = (cy + (r.nextFloat() * 2 - 1) * step).coerceIn(.28f, .72f)
            Gap(1.0f + i * SPACING, cy, h)
        }
        return Level(n, gaps, speed = minOf(.36f, .22f + k * .005f))
    }
}

enum class Event { NONE, PASSED, BONK }

/** The flight. Units: y 0 (top) .. 1 (ground), x in screen widths; the chick flies at x = [pos] + BIRD_X. */
class Flight(val level: Level) {
    var pos = 0f; private set          // camera position: how far the world has scrolled
    var y = .45f; private set
    var vy = 0f; private set
    var bonks = 0; private set
    var berries = 0; private set
    private var next = 0               // first gap not passed yet
    private var bonkedThis = false
    val done get() = pos + BIRD_X > level.end
    val nextGap get() = level.gaps.getOrNull(next)
    val passed get() = next

    fun flap() { if (!done) vy = FLAP }

    /** Advances [dt] seconds. Returns what happened at a gap in this step. */
    fun step(dt: Float): Event {
        if (done) return Event.NONE
        pos += level.speed * dt
        vy = minOf(MAX_FALL, vy + GRAVITY * dt)
        y += vy * dt
        if (y < R) { y = R; vy = 0f }
        if (y > 1 - R) { y = 1 - R; vy = FLAP * .6f }                 // the grass is bouncy
        val g = nextGap ?: return Event.NONE
        val bx = pos + BIRD_X
        var ev = Event.NONE
        if (abs(bx - g.x) < Levels.COL_W / 2 + R * .6f) {
            val top = g.cy - g.h / 2; val bottom = g.cy + g.h / 2
            if (y - R < top || y + R > bottom) {
                // a soft bump: nudge back into the gap, never stop the flight
                if (!bonkedThis) { bonks++; bonkedThis = true; ev = Event.BONK }
                y = y.coerceIn(top + R, bottom - R); vy = if (y < g.cy) .25f else -.25f
            }
        }
        if (bx > g.x + Levels.COL_W / 2 + R) { if (!bonkedThis) { berries++; ev = Event.PASSED }; next++; bonkedThis = false }
        return ev
    }

    val stars get() = when { bonks == 0 -> 3; bonks <= 2 -> 2; else -> 1 }

    companion object {
        const val BIRD_X = .3f
        const val R = .035f
        const val GRAVITY = 1.15f
        const val FLAP = -.52f
        const val MAX_FALL = .75f
    }
}
