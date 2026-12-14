package com.mk.balloonCrush

import kotlin.math.hypot
import kotlin.random.Random

/** The four themes with version 4's speeds. Times are seconds. */
enum class Theme(
    val label: String, val lanes: Int,
    val wave: Float, val waveStep: Float, // time between waves, and how often it drops by 0.1 s
    val rise: Float, val riseStep: Float, // time a balloon takes to the top, and how often it drops by 0.05 s
) {
    EASY("Easy", 3, 4f, 9f, 5f, 5f),
    MEDIUM("Medium", 4, 3.5f, 9f, 4.5f, 4.5f),
    HARD("Hard", 5, 3f, 8f, 4f, 4f),
    COLOR("Color", 5, 3f, 8f, 5f, 5f),
}

enum class Hue(val label: String) {
    GREEN("Green"), ORANGE("Orange"), PINK("Pink"), PURPLE("Purple"), RED("Red"), YELLOW("Yellow"),
    BLUE("Blue"), LIGHT_GREEN("Light Green"), LIGHT_BLUE("Light Blue"), SKY_BLUE("Sky Blue"),
}

/** The colours version 4 asks for in the Color theme. */
val ASKED = Hue.entries.take(6)

const val STAGE_H = 1280f
const val BALLOON_W = 172f
const val BALLOON_H = 314f
const val POP_TIME = 0.3f
const val COIN_TIME = 0.5f
const val MIN_WAVE = 0.5f
const val MIN_RISE = 1.5f
private const val MAX_SCALE = 1.9f // keeps tablets and unfolded phones playable

class Balloon(val hue: Hue, val x: Float, var y: Float, val speed: Float) {
    var popped = -1f // seconds since it was popped, or -1
}

class Coin(val x: Float, val y: Float) { var t = 0f }

/** One round, on a stage [width] x 1280 units. No Android in here, so it can be unit tested. */
class Game(val theme: Theme, private val width: Float, val target: Hue? = null, private val rnd: Random = Random) {
    val balloons = ArrayList<Balloon>()
    val coins = ArrayList<Coin>()
    var score = 0; private set
    var over = false; private set
    /** True once the round has used its one extra try. */
    var revived = false; private set

    val scale = minOf(width / theme.lanes / BALLOON_W, MAX_SCALE)
    private val w = BALLOON_W * scale
    private val h = BALLOON_H * scale

    var wave = theme.wave; private set
    var rise = theme.rise; private set
    private var toWave = 0f
    private var toWaveStep = theme.waveStep
    private var toRiseStep = theme.riseStep

    private val pool = if (target == null) Hue.entries.toList() else ASKED + List(4) { target }

    fun step(dt: Float) {
        coins.forEach { it.t += dt }
        coins.removeAll { it.t >= COIN_TIME }
        for (b in balloons) if (b.popped >= 0) b.popped += dt
        balloons.removeAll { it.popped >= POP_TIME }
        if (over) return

        toWaveStep -= dt
        if (toWaveStep <= 0) { toWaveStep += theme.waveStep; wave = maxOf(MIN_WAVE, wave - 0.1f) }
        toRiseStep -= dt
        if (toRiseStep <= 0) { toRiseStep += theme.riseStep; rise = maxOf(MIN_RISE, rise - 0.05f) }
        toWave -= dt
        if (toWave <= 0) { toWave = wave; spawn() }

        for (b in balloons) if (b.popped < 0) b.y -= b.speed * dt
        if (balloons.any { it.popped < 0 && it.gone() && it.wanted() }) { over = true; return }
        balloons.removeAll { it.popped < 0 && it.gone() } // in Color, the other colours may fly away
    }

    /** One more try after watching a video: the balloons on screen are cleared and the score is kept. */
    fun revive() {
        if (!over || revived) return
        revived = true
        over = false
        balloons.removeAll { it.popped < 0 }
        toWave = 1f // a short breather before the next balloons
    }

    private fun spawn() {
        val lane = width / theme.lanes
        for (i in 0 until theme.lanes) {
            if (rnd.nextInt(4) == 0) continue
            val y = STAGE_H + h / 2 + rnd.nextInt(50, 101) + rnd.nextInt(3) * h / 4
            balloons += Balloon(pool[rnd.nextInt(pool.size)], lane * (i + 0.5f), y, (STAGE_H + h) / rise)
        }
    }

    /** A finger went down at ([x], [y]). True when a balloon popped. */
    fun tap(x: Float, y: Float): Boolean {
        if (over) return false
        val hit = balloons.filter { it.popped < 0 && x in it.x - w / 2..it.x + w / 2 && y in it.y - h / 2..it.y + h / 4 }
        if (hit.isEmpty()) return false
        // Where balloons overlap, a wanted one wins, then the nearest one.
        val b = hit.sortedWith(compareBy({ !it.wanted() }, { hypot(it.x - x, it.y - h / 5 - y) })).first()
        b.popped = 0f
        if (b.wanted()) { score++; coins += Coin(b.x, b.y) } else over = true
        return true
    }

    private fun Balloon.gone() = y < -h / 2
    private fun Balloon.wanted() = target == null || hue == target
}
