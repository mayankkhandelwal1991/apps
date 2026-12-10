package com.mayank.wordblossom

class Word(val text: String, val x: Int, val y: Int, val down: Boolean) { val cells = text.indices.map { if (down) x to y + it else x + it to y } }

class Garden(line: String) {
    val letters = line.substringBefore("|").toMutableList()
    val words = line.substringAfter("|").split(";").map { s -> s.split(",").let { Word(it[0], it[1].toInt(), it[2].toInt(), it[3] == "1") } }
    val w = words.maxOf { o -> o.cells.maxOf { it.first } } + 1
    val h = words.maxOf { o -> o.cells.maxOf { it.second } } + 1
    val found = mutableSetOf<String>()
    private val shown = mutableSetOf<Pair<Int, Int>>()
    var hints = 0; private set
    val solution = words.flatMap { o -> o.cells.mapIndexed { i, c -> c to o.text[i] } }.toMap()
    val won get() = found.size == words.size
    val stars get() = when { !won -> 0; hints == 0 -> 3; hints <= 2 -> 2; else -> 1 }
    fun open(c: Pair<Int, Int>) = c in shown

    /** true = a new word, false = not in the garden (or already found). */
    fun tryWord(s: String): Boolean {
        val o = words.firstOrNull { it.text == s } ?: return false
        if (!found.add(s)) return false
        shown += o.cells; sweep(); return true
    }
    /** Opens one letter of the first unfinished word. */
    fun hint() { val o = words.firstOrNull { it.text !in found } ?: return; shown += o.cells.first { it !in shown }; hints++; sweep() }
    private fun sweep() { for (o in words) if (o.cells.all { it in shown }) found += o.text }
    fun shuffle(r: kotlin.random.Random = kotlin.random.Random) { val old = letters.toList(); repeat(9) { letters.shuffle(r); if (letters != old) return } }

    companion object {
        const val PER = 50; const val WORLDS = 8; const val COUNT = PER * WORLDS
        fun level(lines: List<String>, n: Int, day: Long) = Garden(lines[if (n == 0) (40 + day * 37 % 200).toInt() else n - 1])
    }
}
