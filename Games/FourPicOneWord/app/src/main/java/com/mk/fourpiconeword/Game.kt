package com.mk.fourpiconeword

import kotlin.random.Random

const val WIN_COINS = 10
const val START_COST = 5 // taken once when a new level is opened
const val HINT1_COST = 20 // removes four wrong letters
const val HINT2_COST = 50 // shows the answer faintly in the boxes
const val AD_EVERY = 5 // a full-screen ad after every fifth level

/** Ask for a rating after solving levels 3, 13, 23... (never together with an ad). */
fun asksRating(solved: Int) = solved % 10 == 3

/** Coins left after opening a new level. Someone with fewer than [START_COST] pays what they have: nobody is ever locked out. */
fun afterStart(coins: Int) = (coins - START_COST).coerceAtLeast(0)

/** One puzzle. [oldNumber] is its level number in version 34, used to carry players' progress over. */
data class Level(val answer: String, val keys: List<Char>, val oldNumber: Int) {
    fun image(n: Int) = "theme1_images/${answer.lowercase()}$n.jpg"
}

fun parseLevels(text: String): List<Level> = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.map {
    val (word, keys, old) = it.split('#')
    Level(word, keys.split(',').map { k -> k.single() }, old.toInt())
}.toList()

/** Index of the level where a version-34 player at [oldLevel] continues; past the last puzzle means finished. */
fun migratedIndex(levels: List<Level>, oldLevel: Int): Int =
    levels.indexOfFirst { it.oldNumber >= oldLevel }.let { if (it < 0) levels.size else it }

/** The four keys the first hint takes away. Always the same for a level, so a paid hint survives a restart. */
fun removedByHint(level: Level): Set<Int> {
    val wrong = level.keys.indices.toMutableList()
    for (c in level.answer) wrong.remove(wrong.first { level.keys[it] == c })
    return wrong.shuffled(Random(level.oldNumber)).take(4).toSet()
}
