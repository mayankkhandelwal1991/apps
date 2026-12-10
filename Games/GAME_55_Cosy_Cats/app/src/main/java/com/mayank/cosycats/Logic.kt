package com.mayank.cosycats

/** One cat in every row, column and rug; cats never touch, not even at corners. */
class Cats(line: String) {
    val n: Int; val answer: List<Int>; val rug: IntArray
    init { val p = line.trim().split(" "); n = p[0].toInt(); answer = p[1].map { it - '0' }; rug = IntArray(n * n) { p[2][it] - 'a' } }
    /** 0 empty, 1 paw mark (no cat here), 2 cat. */
    val cell = IntArray(n * n)
    var slips = 0; private set
    val found get() = cell.count { it == 2 }
    val won get() = found == n
    val lost get() = slips >= 3
    val stars get() = if (!won || lost) 0 else 3 - slips
    fun isAnswer(c: Int) = answer[c / n] == c % n

    fun mark(c: Int) { if (cell[c] < 2) cell[c] = 1 - cell[c] }
    /** Puts a cat down: true = right. A wrong cat becomes a paw mark and counts as a slip. */
    fun cat(c: Int): Boolean {
        if (won || lost || cell[c] == 2) return false
        if (!isAnswer(c)) { slips++; cell[c] = 1; return false }
        cell[c] = 2
        for (o in cell.indices) if (cell[o] == 0 && clash(c, o)) cell[o] = 1
        return true
    }
    fun clash(a: Int, b: Int) = a != b && (a / n == b / n || a % n == b % n || rug[a] == rug[b] || (kotlin.math.abs(a / n - b / n) <= 1 && kotlin.math.abs(a % n - b % n) <= 1))
    fun hint(): Int = (0 until n).first { cell[it * n + answer[it]] != 2 }.let { it * n + answer[it] }
    companion object {
        const val PER = 30; const val WORLDS = 8; const val COUNT = PER * WORLDS; const val DAILIES = 60
        fun level(lines: List<String>, n: Int, day: Long) = Cats(lines[if (n == 0) COUNT + (day % DAILIES).toInt() else n - 1])
    }
}
