package com.mayank.sinkorfloat

import kotlin.random.Random

/** Everyday things and what really happens in a tank of fresh water. Emoji are Unicode 11 or older. */
enum class Thing(val title: String, val emoji: String, val floats: Boolean, val why: String) {
    APPLE("apple", "🍎", true, "An apple has lots of air inside, so it floats."),
    ORANGE("orange", "🍊", true, "The orange peel is full of tiny air pockets, like a life jacket."),
    BANANA("banana", "🍌", true, "A banana is light for its size, so it floats."),
    BALL("ball", "⚽", true, "The ball is full of air, so it floats."),
    BALLOON("balloon", "🎈", true, "A balloon is full of air, so it floats."),
    SPONGE("sponge", "🧽", true, "A sponge has lots of holes full of air, so it floats."),
    PENCIL("pencil", "✏️", true, "The pencil is made of wood, and wood floats."),
    BOAT("boat", "⛵", true, "A boat's shape holds lots of air, so it floats."),
    LEAF("leaf", "🍃", true, "A leaf is thin and light, so it floats."),
    COCONUT("coconut", "🥥", true, "A coconut has air and light fibres inside, so it floats."),
    KEY("key", "🔑", false, "A key is made of metal. Metal is heavy for its size, so it sinks."),
    SPOON("spoon", "🥄", false, "A metal spoon is heavy for its size, so it sinks."),
    SCISSORS("scissors", "✂️", false, "Scissors are made of metal, so they sink."),
    ANCHOR("anchor", "⚓", false, "An anchor is heavy metal. It sinks to hold a ship still."),
    BOLT("nut and bolt", "🔩", false, "A nut and bolt are made of metal, so they sink."),
    BELL("bell", "🔔", false, "A metal bell is heavy for its size, so it sinks."),
    RING("ring", "💍", false, "A ring is small but heavy for its size, so it sinks."),
    EGG("egg", "🥚", false, "A fresh egg is heavy for its size, so it sinks."),
    POTATO("potato", "🥔", false, "A potato is heavy for its size, so it sinks."),
    MAGNET("magnet", "🧲", false, "A magnet is made of metal, so it sinks."),
}

sealed class Round {
    class Predict(val thing: Thing) : Round()
    /** Two things: which one [sinks] (or floats)? */
    class Pick(val a: Thing, val b: Thing, val sinks: Boolean) : Round() { val answer get() = if (a.floats != sinks) a else b }
}

class Level(val n: Int, val rounds: List<Round>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 5
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 271 + 19 else n * 3_331L)
        val floaters = Thing.entries.filter { it.floats }.shuffled(r).toMutableList()
        val sinkers = Thing.entries.filter { !it.floats }.shuffled(r).toMutableList()
        val picks = when { k <= 10 -> 0; k <= 20 -> 2; else -> 3 }
        val rounds = mutableListOf<Round>()
        repeat(picks) { val f = floaters.removeAt(0); val s = sinkers.removeAt(0); val (a, b) = if (r.nextBoolean()) f to s else s to f; rounds += Round.Pick(a, b, r.nextBoolean()) }
        val singles = (floaters.take(3) + sinkers.take(3)).shuffled(r).take(ROUNDS - picks)
        rounds += singles.map { Round.Predict(it) }
        return Level(n, rounds.shuffled(r))
    }
}

/** Guess, then watch. A wrong guess is fine: the round still ends and the reason is shown. */
class Lab(val level: Level) {
    var round = 0; private set
    var right = 0; private set
    val tank = mutableListOf<Thing>()
    val current get() = level.rounds.getOrNull(round)
    val done get() = round >= level.rounds.size

    /** Predict round: did the child say it floats? Returns whether the guess was right. */
    fun guess(floats: Boolean): Boolean? {
        val r = current as? Round.Predict ?: return null
        val ok = r.thing.floats == floats
        if (ok) right++; tank += r.thing; round++
        return ok
    }

    /** Pick round: the child picked [t]. */
    fun pick(t: Thing): Boolean? {
        val r = current as? Round.Pick ?: return null
        if (t != r.a && t != r.b) return null
        val ok = t == r.answer
        if (ok) right++; tank += r.a; tank += r.b; round++
        return ok
    }

    val stars get() = when { right == level.rounds.size -> 3; right >= level.rounds.size - 1 -> 2; else -> 1 }
}
