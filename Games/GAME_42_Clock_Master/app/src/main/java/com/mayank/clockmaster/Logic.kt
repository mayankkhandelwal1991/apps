package com.mayank.clockmaster

import kotlin.math.roundToInt
import kotlin.random.Random

/** A time on a 12-hour clock: [h] 1..12, [m] 0..55 in steps of 5. */
data class Time(val h: Int, val m: Int) {
    val total get() = (h % 12) * 60 + m
    fun digital() = "$h:${m.toString().padStart(2, '0')}"
    fun words(): String {
        val next = h % 12 + 1
        return when (m) {
            0 -> "$h o'clock"
            15 -> "quarter past $h"
            30 -> "half past $h"
            45 -> "quarter to $next"
            in 5..25 -> "$m minutes past $h"
            else -> "${60 - m} minutes to $next"
        }
    }
    companion object { fun of(total: Int): Time { val t = ((total % 720) + 720) % 720; val h = t / 60; return Time(if (h == 0) 12 else h, t % 60) } }
}

/** The clock the child turns. Moving the minute hand past 12 moves the hour on, like a real clock. */
class Clock(start: Time = Time(12, 0)) {
    var total = start.total; private set
    val time get() = Time.of(total)
    fun step(minutes: Int) { total = ((total + minutes) % 720 + 720) % 720 }
    /** Sets the minute hand to [deg] (0 = 12, clockwise), snapped to 5 minutes. */
    fun minuteTo(deg: Float) {
        val newM = ((((deg % 360) + 360) % 360) / 6f / 5f).roundToInt() * 5 % 60
        val oldM = total % 60
        var d = newM - oldM
        if (d < -30) d += 60 else if (d > 30) d -= 60
        step(d)
    }
    /** Sets the hour hand to [deg], keeping the minutes. */
    fun hourTo(deg: Float) {
        val h = ((((deg % 360) + 360) % 360) / 30f).toInt() % 12
        total = h * 60 + total % 60
    }
    val minuteAngle get() = (total % 60) * 6f
    val hourAngle get() = (total % 720) * .5f
}

enum class Kind { OCLOCK, HALF, QUARTER, FIVE }

enum class Activity(val title: String, val emoji: String, val hours: IntRange, val night: Boolean) {
    WAKE("wake up", "⏰", 6..7, false),
    BREAKFAST("eat breakfast", "🥣", 7..8, false),
    SCHOOL("go to school", "🏫", 8..9, false),
    LUNCH("eat lunch", "🥪", 12..12, false),
    PARK("play in the park", "⚽", 3..4, false),
    PIANO("go to music class", "🎹", 4..5, false),
    DINNER("eat dinner", "🍝", 6..7, true),
    BATH("have a bath", "🛁", 7..7, true),
    BED("go to bed", "🛏️", 8..8, true),
}

sealed class Task(val time: Time, val activity: Activity) {
    class Set(time: Time, activity: Activity) : Task(time, activity)
    class Read(time: Time, activity: Activity, val choices: List<Time>) : Task(time, activity)
}

class Level(val n: Int, val tasks: List<Task>, val numbers: Boolean, val kinds: List<Kind>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 5
    fun kinds(k: Int) = when { k <= 6 -> listOf(Kind.OCLOCK); k <= 12 -> listOf(Kind.OCLOCK, Kind.HALF); k <= 18 -> listOf(Kind.HALF, Kind.QUARTER); else -> listOf(Kind.QUARTER, Kind.FIVE) }
    fun minutes(kind: Kind, r: Random) = when (kind) { Kind.OCLOCK -> 0; Kind.HALF -> 30; Kind.QUARTER -> if (r.nextBoolean()) 15 else 45; Kind.FIVE -> listOf(5, 10, 20, 25, 35, 40, 50, 55).random(r) }

    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 131 + 17 else n * 5_153L)
        val ks = kinds(k)
        val acts = Activity.entries.shuffled(r).take(ROUNDS).sortedBy { it.ordinal }     // in day order: a little story
        val tasks = acts.mapIndexed { i, a ->
            val kind = ks[i % ks.size]
            val m = minutes(kind, r)
            val h = a.hours.random(r)
            val t = Time(h, m)
            val read = k > 3 && i % 2 == 1
            if (!read) Task.Set(t, a)
            else {
                val wrong = mutableSetOf<Time>()
                while (wrong.size < 2) { val w = when (r.nextInt(3)) { 0 -> Time.of(t.total + 60 * (1 + r.nextInt(3))); 1 -> Time.of(t.total + (if (t.m == 0) 30 else -t.m)); else -> Time(t.m / 5 % 12 + 1, t.h % 12 * 5) }
                    if (w != t) wrong += w }
                Task.Read(t, a, (wrong + t).shuffled(r))
            }
        }
        return Level(n, tasks, numbers = k <= 12, kinds = ks)
    }
}

class Day(val level: Level) {
    var round = 0; private set
    var mistakes = 0; private set
    val clock = Clock()
    val task get() = level.tasks.getOrNull(round)
    val done get() = round >= level.tasks.size

    fun check(): Boolean? {
        val t = task as? Task.Set ?: return null
        if (clock.time != t.time) { mistakes++; return false }
        round++; return true
    }

    fun pick(choice: Time): Boolean? {
        val t = task as? Task.Read ?: return null
        if (choice != t.time) { mistakes++; return false }
        round++; return true
    }

    /** Shows the next read-task time on the clock. */
    fun showTask() { val t = task; if (t is Task.Read) clock.step(t.time.total - clock.total) }

    val stars get() = when (mistakes) { 0 -> 3; 1, 2 -> 2; else -> 1 }
}
