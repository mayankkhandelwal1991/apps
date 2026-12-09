package com.mayank.wordbuilder

import kotlin.random.Random

class Word(val text: String, val emoji: String)

object Words {
    val three = listOf(
        Word("CAT", "🐱"), Word("DOG", "🐶"), Word("SUN", "☀️"), Word("BUS", "🚌"), Word("HAT", "🎩"), Word("PIG", "🐷"),
        Word("COW", "🐮"), Word("BEE", "🐝"), Word("EGG", "🥚"), Word("CUP", "☕"), Word("BED", "🛏️"), Word("FOX", "🦊"),
        Word("OWL", "🦉"), Word("ANT", "🐜"), Word("BAT", "🦇"), Word("KEY", "🔑"), Word("BOX", "📦"), Word("CAR", "🚗"),
        Word("PEN", "🖊️"), Word("MAP", "🗺️"),
    )
    val four = listOf(
        Word("FISH", "🐟"), Word("FROG", "🐸"), Word("DUCK", "🦆"), Word("CAKE", "🎂"), Word("BALL", "⚽"), Word("MOON", "🌙"),
        Word("STAR", "⭐"), Word("TREE", "🌳"), Word("BOOK", "📖"), Word("SHIP", "🚢"), Word("BEAR", "🐻"), Word("LION", "🦁"),
        Word("BIRD", "🐦"), Word("DRUM", "🥁"), Word("RING", "💍"), Word("SOCK", "🧦"), Word("HAND", "✋"), Word("BOAT", "⛵"),
        Word("CRAB", "🦀"), Word("MILK", "🥛"), Word("PEAR", "🍐"), Word("CORN", "🌽"), Word("BELL", "🔔"), Word("GOAT", "🐐"),
    )
}

enum class Tap { RIGHT, WORD_DONE, ALL_DONE, WRONG, USED, IGNORED }

class Level(val n: Int, val words: List<Word>, val decoys: Int, val ghost: Boolean, val sayWord: Boolean, val seed: Long)

object Levels {
    const val COUNT = 30
    const val DAILY = 0
    const val ROUNDS = 4
    fun level(n: Int, day: Long = 0): Level {
        val k = if (n == DAILY) 16 else n
        val r = Random(if (n == DAILY) day * 211 + 3 else n * 3_571L)
        val pool = when { k <= 10 -> Words.three; k <= 20 -> Words.three.shuffled(r).take(8) + Words.four.shuffled(r).take(8); else -> Words.four }
        return Level(n, pool.shuffled(r).take(ROUNDS), decoys = when { k <= 10 -> 0; k <= 20 -> 1; else -> 2 }, ghost = k <= 5, sayWord = k <= 15, seed = r.nextLong())
    }
}

/** Spell each picture's word by tapping letter tiles in order. Wrong letters shake back (a mistake). */
class Spell(val level: Level) {
    private val r = Random(level.seed)
    var round = 0; private set
    var filled = 0; private set
    var mistakes = 0; private set
    lateinit var tiles: List<Char>; private set
    val used = mutableSetOf<Int>()
    val word get() = level.words[round.coerceAtMost(level.words.size - 1)]
    val done get() = round >= level.words.size

    init { deal() }

    private fun deal() {
        used.clear(); filled = 0
        if (done) return
        val letters = word.text.toMutableList()
        val alphabet = ('A'..'Z').filter { it !in word.text && it !in "QXZ" }
        repeat(level.decoys) { letters += alphabet[r.nextInt(alphabet.size)] }
        var t: List<Char>
        do t = letters.shuffled(r) while (t.size > 2 && t.joinToString("").startsWith(word.text))   // never already spelled
        tiles = t
    }

    fun tap(i: Int): Tap {
        if (done || i !in tiles.indices) return Tap.IGNORED
        if (i in used) return Tap.USED
        if (tiles[i] != word.text[filled]) { mistakes++; return Tap.WRONG }
        used += i; filled++
        if (filled < word.text.length) return Tap.RIGHT
        round++
        val all = done
        deal()
        return if (all) Tap.ALL_DONE else Tap.WORD_DONE
    }

    /** The tile to tap next (for the hint button and tests). */
    fun next(): Int = tiles.indices.first { it !in used && tiles[it] == word.text[filled] }

    val stars get() = when { mistakes == 0 -> 3; mistakes <= 3 -> 2; else -> 1 }
}
