package com.mayank.harborhop

import kotlin.random.Random

class Boat(val id: Int, val kind: Int) { var seats = 0 }

/** Animals wait in one line. Boats wait in lanes; only the front boat of a lane can sail to a dock. An animal only
 *  boards a docked boat of its own kind, and a boat with three animals sails away and frees its dock. */
class Harbor(val n: Int, day: Long = 0) {
    private val k = if (n == 0) 120 else n
    private val r = Random(if (n == 0) day * 701 + 3 else n * 8_017L)
    val line = ArrayDeque<Int>()
    val lanes: List<ArrayDeque<Boat>>
    val docks = mutableListOf<Boat>()
    /** Lane numbers in an order that always works. */
    val solution: List<Int>
    val easyDocks = (2 + k / 60).coerceAtMost(4)
    var sent = 0; private set
    var peak = 0; private set

    init {
        val kinds = (3 + k / 40).coerceAtMost(8); val count = (5 + k / 8).coerceAtMost(36)
        val bag = ArrayDeque<Int>(); while (bag.size < count) bag += (0 until kinds).shuffled(r)
        val boats = List(count) { Boat(it, bag.removeFirst()) }
        // Play it once in secret: boats dock a few at a time and animals turn up for the boats that are in.
        val inDock = mutableListOf<Pair<Boat, IntArray>>(); var next = 0
        while (next < count || inDock.isNotEmpty()) {
            if (next < count && inDock.size < easyDocks && (inDock.isEmpty() || r.nextInt(3) > 0)) { inDock += boats[next++] to intArrayOf(0); continue }
            val kind = inDock.random(r).first.kind; val b = inDock.first { it.first.kind == kind }
            line += kind; if (++b.second[0] == SEATS) inDock -= b
        }
        val w = (3 + k / 50).coerceAtMost(5)
        lanes = List(w) { ArrayDeque() }
        solution = boats.map { b -> val few = lanes.minOf { it.size }; val i = lanes.indices.filter { lanes[it].size <= few + 2 }.random(r); lanes[i] += b; i }
    }
    val left get() = line.size
    val won get() = line.isEmpty()
    val lost get() = !won && docks.size >= DOCKS && docks.none { it.kind == line.first() }
    val stars get() = when { !won -> 0; peak <= easyDocks -> 3; peak < DOCKS -> 2; else -> 1 }

    /** Sends the front boat of [lane] to a free dock. */
    fun send(lane: Int): Boolean {
        if (won || lost || docks.size >= DOCKS || lanes[lane].isEmpty()) return false
        docks += lanes[lane].removeFirst(); sent++; peak = maxOf(peak, docks.size); return true
    }
    val canBoard get() = !won && docks.any { it.kind == line.first() }
    /** One animal boards; returns the boat if it is now full and sails off. */
    fun board(): Boat? {
        val b = docks.first { it.kind == line.first() }
        line.removeFirst(); b.seats++
        return if (b.seats == SEATS) b.also { docks.remove(it) } else null
    }
    fun settle() { while (canBoard) board() }
    companion object { const val SEATS = 3; const val DOCKS = 5; const val PER = 30; const val WORLDS = 10; const val COUNT = PER * WORLDS }
}
