package com.mayank.balancescale

import kotlin.random.Random

/** Real things with rough real weights in kilograms, for "which is heavier?". Emoji are Unicode 11 or older. */
enum class Thing(val title: String, val emoji: String, val kg: Double) {
    ANT("ant", "🐜", .000005), MOUSE("mouse", "🐭", .02), APPLE("apple", "🍎", .2), BOOK("book", "📕", .5), RABBIT("rabbit", "🐇", 2.0),
    CAT("cat", "🐈", 4.0), WATERMELON("watermelon", "🍉", 6.0), BICYCLE("bicycle", "🚲", 15.0), DOG("dog", "🐕", 30.0), PANDA("panda", "🐼", 100.0),
    BEAR("bear", "🐻", 300.0), HORSE("horse", "🐴", 500.0), COW("cow", "🐄", 700.0), CAR("car", "🚗", 1_500.0), ELEPHANT("elephant", "🐘", 5_000.0), WHALE("whale", "🐋", 100_000.0),
}

/** Things for the left pan in balance rounds, each worth a whole number of blocks. */
enum class Load(val emoji: String) { PUMPKIN("🎃"), BASKET("🧺"), GIFT("🎁"), PINEAPPLE("🍍"), TEDDY("🧸"), CHEESE("🧀") }

sealed class Round {
    /** Put blocks on the right pan to balance [weight] on the left. [hidden] hides the number: use the tilt. */
    class Balance(val load: Load, val weight: Int, val hidden: Boolean) : Round()
    class Heavier(val a: Thing, val b: Thing) : Round() { val answer get() = if (a.kg > b.kg) a else b }
}

class Level(val n: Int, val blocks: List<Int>, val rounds: List<Round>)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 5
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 443 + 31 else n * 6_661L)
        val blocks = when { k <= 8 -> listOf(1, 2); k <= 16 -> listOf(1, 2, 5); else -> listOf(1, 2, 5, 10) }
        val max = when { k <= 8 -> 10; k <= 16 -> 20; else -> 30 }
        val things = Thing.entries
        val rounds = List(ROUNDS) { i ->
            if (k > 4 && i % 2 == 1) {
                var a: Thing; var b: Thing
                do { a = things.random(r); b = things.random(r) } while (a == b || maxOf(a.kg, b.kg) / minOf(a.kg, b.kg) < 3)
                Round.Heavier(a, b)
            } else Round.Balance(Load.entries.random(r), 3 + r.nextInt(max - 2), hidden = k > 20 && i == 4)
        }
        return Level(n, blocks, rounds)
    }
    fun fewest(amount: Int, blocks: List<Int>): Int { var left = amount; var c = 0; for (b in blocks.sortedDescending()) while (left >= b) { left -= b; c++ }; return c }
}

enum class Move { ADDED, REMOVED, BALANCED, RIGHT, WRONG, IGNORED }

class Scale(val level: Level) {
    var round = 0; private set
    val right = mutableListOf<Int>()
    var moves = 0; private set
    var extra = 0; private set
    var mistakes = 0; private set
    val current get() = level.rounds.getOrNull(round)
    val done get() = round >= level.rounds.size
    val rightWeight get() = right.sum()
    /** Positive when the left pan is heavier. */
    val diff get() = ((current as? Round.Balance)?.weight ?: 0) - rightWeight

    fun add(b: Int): Move {
        val r = current as? Round.Balance ?: return Move.IGNORED
        if (b !in level.blocks || right.size >= 16) return Move.IGNORED
        right += b; moves++
        return if (rightWeight == r.weight) finish(r) else Move.ADDED
    }

    fun remove(i: Int): Move {
        val r = current as? Round.Balance ?: return Move.IGNORED
        if (i !in right.indices) return Move.IGNORED
        right.removeAt(i); moves++
        return if (rightWeight == r.weight && right.isNotEmpty()) finish(r) else Move.REMOVED
    }

    private fun finish(r: Round.Balance): Move {
        extra += (moves - Levels.fewest(r.weight, level.blocks)).coerceAtLeast(0)
        next(); return Move.BALANCED
    }

    fun pick(t: Thing): Move {
        val r = current as? Round.Heavier ?: return Move.IGNORED
        if (t != r.a && t != r.b) return Move.IGNORED
        if (t != r.answer) { mistakes++; return Move.WRONG }
        next(); return Move.RIGHT
    }

    private fun next() { round++; right.clear(); moves = 0 }

    val stars get() = (mistakes + extra / 3).let { when { it == 0 -> 3; it <= 2 -> 2; else -> 1 } }
}
