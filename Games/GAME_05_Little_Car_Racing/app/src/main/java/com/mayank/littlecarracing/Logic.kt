package com.mayank.littlecarracing

import kotlin.random.Random

enum class Kind { COIN, CONE, PUDDLE, BOOST }

/** Something on the road at [row] (distance from the start) in [lane] 0..2. */
data class Item(val row: Int, val lane: Int, val kind: Kind) { val obstacle get() = kind == Kind.CONE || kind == Kind.PUDDLE }

data class Track(val length: Int, val speed: Float, val items: List<Item>) {
    val coins get() = items.count { it.kind == Kind.COIN }
}

object Tracks {
    const val COUNT = 30
    const val DAILY = 0
    const val LANES = 3
    /** Obstacle rows are at least this far apart, so a child always has time to change lanes. */
    const val GAP = 4

    fun track(level: Int, day: Long = 0): Track {
        val lv = if (level == DAILY) 15 else level
        val r = Random(if (level == DAILY) day * 131 + 3 else level * 1_000_003L)
        val length = 110 + lv * 4
        val speed = 4.2f + lv * .07f                           // rows per second
        val density = (.35f + lv * .02f).coerceAtMost(.85f)    // chance an obstacle row appears once allowed
        val items = mutableListOf<Item>()
        val blocked = HashSet<Pair<Int, Int>>()
        var lastObstacle = 6
        var row = 10
        while (row < length - 6) {
            if (row - lastObstacle >= GAP && r.nextFloat() < density) {
                val n = if (lv >= 8 && r.nextFloat() < .3f + lv * .01f) 2 else 1
                for (lane in (0 until LANES).shuffled(r).take(n)) {
                    val k = if (lv >= 4 && r.nextFloat() < .35f) Kind.PUDDLE else Kind.CONE
                    items += Item(row, lane, k); blocked += row to lane
                }
                lastObstacle = row
            }
            row++
        }
        // coin runs in lanes that are free, so they can be collected
        row = 8
        while (row < length - 8) {
            val lane = r.nextInt(LANES); val run = 3 + r.nextInt(4)
            var placed = 0
            for (k in 0 until run) {
                val rr = row + k
                if (rr >= length - 6) break
                if ((rr to lane) in blocked || (rr - 1 to lane) in blocked || (rr + 1 to lane) in blocked) break
                items += Item(rr, lane, Kind.COIN); placed++
            }
            row += maxOf(placed, 1) + 3 + r.nextInt(4)
        }
        // a few boost pads on empty cells
        for (k in 0 until 2 + lv / 10) {
            val rr = 20 + r.nextInt(length - 40); val lane = r.nextInt(LANES)
            if (items.none { it.row in rr - 1..rr + 1 && it.lane == lane }) items += Item(rr, lane, Kind.BOOST)
        }
        return Track(length, speed, items.sortedBy { it.row })
    }

    /** Most coins a car can get moving at most one lane per row and never touching an obstacle. */
    fun bestCoins(t: Track): Int {
        val coin = t.items.filter { it.kind == Kind.COIN }.map { it.row to it.lane }.toSet()
        val obs = t.items.filter { it.obstacle }.map { it.row to it.lane }.toSet()
        var dp = IntArray(LANES) { if (it == 1) 0 else Int.MIN_VALUE / 2 }
        for (row in 0..t.length) {
            dp = IntArray(LANES) { l ->
                if (row to l in obs) Int.MIN_VALUE / 2
                else (maxOf(l - 1, 0)..minOf(l + 1, LANES - 1)).maxOf { dp[it] } + if (row to l in coin) 1 else 0
            }
        }
        return dp.max()
    }

    /** 3 stars for most of the coins, 2 for half; reaching the finish always gives at least 1. */
    fun stars(coins: Int, total: Int) = when { total == 0 || coins * 100 >= total * 80 -> 3; coins * 2 >= total -> 2; else -> 1 }
}

/**
 * A race. Nothing ends it early: bumping a cone only slows the car for a moment, a puddle makes it spin.
 * The car changes lanes instantly in the logic; the screen animates the move.
 */
class Race(val track: Track) {
    var distance = 0f; private set
    var lane = 1; private set
    var coins = 0; private set
    var bumps = 0; private set
    var slow = 0f; private set          // seconds of slow-down left
    var boost = 0f; private set         // seconds of boost left
    var spin = 0f; private set          // seconds of puddle spin left
    val finished get() = distance >= track.length
    private var next = 0                // index of the next item not yet passed

    val speed get() = track.speed * (if (boost > 0f) 1.6f else 1f) * (if (slow > 0f) .5f else 1f)

    fun steer(dir: Int) { lane = (lane + dir).coerceIn(0, Tracks.LANES - 1) }
    fun moveTo(l: Int) { lane = l.coerceIn(0, Tracks.LANES - 1) }

    /** Moves on by [dt] seconds; returns what the car touched. */
    fun step(dt: Float): List<Kind> {
        if (finished) return emptyList()
        val before = distance
        distance = minOf(track.length.toFloat(), distance + speed * dt)
        slow = maxOf(0f, slow - dt); boost = maxOf(0f, boost - dt); spin = maxOf(0f, spin - dt)
        val hit = mutableListOf<Kind>()
        while (next < track.items.size && track.items[next].row <= distance) {
            val it = track.items[next++]
            if (it.row <= before || it.lane != lane) continue
            when (it.kind) {
                Kind.COIN -> coins++
                Kind.CONE -> { bumps++; slow = 1f; boost = 0f }
                Kind.PUDDLE -> { bumps++; spin = .8f; slow = .6f; boost = 0f }
                Kind.BOOST -> boost = 1.5f
            }
            hit += it.kind
        }
        return hit
    }

    val stars get() = Tracks.stars(coins, track.coins)
}

/** Cars in the garage; unlocked by total stars. */
object Garage {
    data class Car(val name: String, val body: Long, val stars: Int)
    val cars = listOf(Car("Zippy", 0xFFFF4D4D, 0), Car("Bluey", 0xFF3D8BFF, 12), Car("Sunny", 0xFFFFC233, 30), Car("Minty", 0xFF2ECC71, 50), Car("Grape", 0xFFA259FF, 70))
}
