package com.mayank.towerstack

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** A block in the tower: centre and width as fractions of the play width; [face] picks the animal drawn on it. */
data class Block(val cx: Float, val w: Float, val face: Int)

enum class Drop { PERFECT, TRIM, MISS }

class Level(val n: Int, val target: Int, val baseW: Float, val swingMs: Long, val amp: Float)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 15 else n
        val baseW = maxOf(.34f, .56f - k * .006f)
        // the swing grows with the level but the block never leaves the screen
        return Level(n, target = minOf(24, 5 + k * 2 / 3), baseW = baseW, swingMs = maxOf(1_300L, 3_000L - k * 55L), amp = minOf(.47f - baseW / 2, .2f + k * .005f))
    }
}

/** Stacking. The swinging block's centre at time [ms] since it appeared is [swingX]. */
class Tower(val level: Level, private val faces: Int = 6) {
    val blocks = mutableListOf(Block(.5f, level.baseW, 0))
    var misses = 0; private set
    var perfects = 0; private set
    val height get() = blocks.size - 1
    val done get() = height >= level.target
    val top get() = blocks.last()
    /** Width the next block starts with. */
    var nextW = level.baseW; private set
    /** The next block starts at an edge of its swing (alternating sides), never already lined up. */
    val phase get() = if (height % 2 == 0) .25f else .75f

    fun swingX(ms: Long): Float = .5f + level.amp * sin(2 * PI * (ms.toDouble() / level.swingMs + phase.toDouble())).toFloat()

    /** Drops the swinging block at centre [x]. Returns what happened and the piece that fell off (centre, width), if any. */
    fun drop(x: Float): Pair<Drop, Block?> {
        if (done) return Drop.MISS to null
        val t = top; val w = nextW
        val off = x - t.cx
        if (abs(off) <= PERFECT * t.w) {
            perfects++
            nextW = minOf(level.baseW, w + .02f)                  // a perfect drop gives a little width back
            blocks += Block(t.cx, minOf(w, t.w), face()); return Drop.PERFECT to null
        }
        val left = maxOf(x - w / 2, t.cx - t.w / 2); val right = minOf(x + w / 2, t.cx + t.w / 2)
        if (right - left < MIN_W) { misses++; return Drop.MISS to Block(x, w, face()) }
        val keep = Block((left + right) / 2, right - left, face())
        val cutW = w - keep.w
        val cut = Block(if (x > t.cx) right + cutW / 2 else left - cutW / 2, cutW, keep.face)
        blocks += keep; nextW = keep.w
        return Drop.TRIM to cut
    }
    private fun face() = (blocks.size * 7 + 3) % faces
    val stars get() = when { misses == 0 -> 3; misses <= 2 -> 2; else -> 1 }

    companion object {
        /** Within 4 % of the top block's width counts as perfect. */
        const val PERFECT = .04f
        /** A drop leaving less than this on the tower misses instead. */
        const val MIN_W = .06f
    }
}
