package com.mayank.picnictiles

import kotlin.math.abs
import kotlin.random.Random

/** Position in half-tile steps; each tile covers 2 x 2 steps. Higher [layer] lies on top. */
class Tile(val id: Int, val x: Int, val y: Int, val layer: Int) { var type = 0 }

class Picnic(val n: Int, day: Long = 0) {
    private val k = if (n == 0) 100 else n
    private val r = Random(if (n == 0) day * 433 + 17 else n * 5_413L)
    val tiles: List<Tile>
    /** One way to clear everything (tile ids in order). */
    val solution: List<Int>
    val onTable = mutableSetOf<Int>()
    val tray = mutableListOf<Int>()
    var peak = 0; private set

    init {
        val triples = (4 + k / 9).coerceAtMost(30); val layers = (2 + k / 40).coerceAtMost(6); val want = triples * 3
        val spots = mutableListOf<Triple<Int, Int, Int>>()
        var l = 0
        while (spots.size < want) {       // mirrored piles, a little smaller on each layer
            val off = l % 2; val inset = minOf(l % layers / 2, 2)
            val cells = (inset until COLS - off - inset).flatMap { x -> (inset until ROWS - off - inset).map { y -> x to y } }.shuffled(r)
            val quota = maxOf(4, want / layers)
            for ((x, y) in cells.take(quota / 2 + 1)) for (mx in setOf(x, COLS - off - 1 - x)) { val t = Triple(mx * 2 + off, y * 2 + off, l); if (spots.size < want && t !in spots) spots += t }
            l++
        }
        tiles = spots.mapIndexed { i, (x, y, z) -> Tile(i, x, y, z) }
        onTable += tiles.map { it.id }
        // Take the pile apart in a random legal order, then hand out pictures along that order so the tray never overfills.
        val rest = onTable.toMutableSet(); val order = mutableListOf<Int>()
        while (rest.isNotEmpty()) { val t = rest.filter { free(tiles[it], rest) }.random(r); rest -= t; order += t }
        val kinds = (4 + k / 14).coerceIn(4, FOOD.size); val open = mutableMapOf<Int, Int>(); var need = 0; var hand = 0
        val maxOpen = if (k < 12) 2 else 3
        order.forEachIndexed { i, id ->
            val left = order.size - i
            val start = open.isEmpty() || (hand < 5 && open.size < maxOpen && left - need >= 3 && r.nextBoolean())
            val close = open.filterValues { it == 1 }.keys
            val t = if (hand >= 5) close.random(r) else if (start) (0 until kinds).filter { it !in open }.random(r) else open.keys.random(r)
            if (start) { open[t] = 2; need += 2 } else { need--; if (open[t] == 1) { open.remove(t); hand -= 3 } else open[t] = 1 }
            hand++
            tiles[id].type = t
        }
        solution = order
    }

    private fun free(t: Tile, set: Set<Int>) = set.none { val o = tiles[it]; o.layer > t.layer && abs(o.x - t.x) < 2 && abs(o.y - t.y) < 2 }
    fun free(id: Int) = id in onTable && free(tiles[id], onTable)
    val won get() = onTable.isEmpty() && tray.isEmpty()
    val lost get() = tray.size >= TRAY
    val stars get() = when { !won -> 0; peak <= 5 -> 3; peak == 6 -> 2; else -> 1 }

    /** Picks a free tile. Returns the tiles that matched (3 of a kind), possibly none; null if it can't be picked. */
    fun pick(id: Int): List<Int>? {
        if (won || lost || !free(id)) return null
        onTable -= id; tray += id
        val same = tray.filter { tiles[it].type == tiles[id].type }
        if (same.size < 3) { peak = maxOf(peak, tray.size); return emptyList() }
        tray -= same.toSet(); return same
    }
    /** Puts the last unmatched tile back. */
    fun undo(): Boolean { if (tray.isEmpty()) return false; onTable += tray.removeAt(tray.lastIndex); return true }

    companion object {
        const val COLS = 7; const val ROWS = 8; const val TRAY = 7; const val PER = 30; const val WORLDS = 10; const val COUNT = PER * WORLDS
        val FOOD = listOf("🍎", "🍌", "🍇", "🍓", "🥕", "🌽", "🍩", "🧀", "🍉", "🍋", "🍒", "🥐", "🍪", "🍑", "🥨", "🍍", "🍰", "🌶️", "🍄", "🥝", "🍦", "🥥", "🍬", "🥦")
    }
}
