package com.mayank.brainykidsacademy

import kotlin.random.Random

/** The five subjects of the academy. */
enum class Subject(val title: String, val sub: String) {
    COUNT("Counting", "How many?"),
    ADD_SUB("Plus & Minus", "Add and take away"),
    TIMES("Times & Share", "Tables and division"),
    MEMORY("Memory", "Find the pairs"),
    PATTERN("Patterns", "What comes next?"),
}

enum class Level(val title: String) { EASY("Easy"), MEDIUM("Medium"), HARD("Hard") }

/**
 * A picture token: [thing] (one of [Things]) in [color] (one of [Colors]), or a plain [number].
 * Used for counting pictures, pattern items and answer bubbles.
 */
data class Token(val thing: Int = -1, val color: Int = 0, val number: Int? = null)

/**
 * One question. [groups] are pictures shown above the question (e.g. 3 apples + 2 apples), [sequence] is a
 * pattern row ending with a "?", [text] is the sum written out. Exactly one of [options] equals [answer].
 */
data class Question(
    val text: String,
    val answer: Token,
    val options: List<Token>,
    val groups: List<List<Token>> = emptyList(),
    val operator: String? = null,
    val sequence: List<Token> = emptyList(),
)

object Things { const val COUNT = 8 }      // apple, star, balloon, fish, flower, car, heart, ball (drawn in Art.kt)
object Colors { const val COUNT = 6 }      // red, blue, yellow, green, purple, orange

object Questions {
    const val ROUNDS = 10

    fun lesson(subject: Subject, level: Level, seed: Long): List<Question> {
        val r = Random(seed)
        val out = ArrayList<Question>()
        val seen = HashSet<String>()
        var guard = 0
        while (out.size < ROUNDS && guard++ < 500) {
            val q = one(subject, level, r)
            if (seen.add(q.text + q.sequence + q.groups)) out += q   // no identical question twice in a lesson
        }
        return out
    }

    fun one(subject: Subject, level: Level, r: Random): Question = when (subject) {
        Subject.COUNT -> count(level, r)
        Subject.ADD_SUB -> addSub(level, r)
        Subject.TIMES -> times(level, r)
        Subject.PATTERN -> pattern(level, r)
        Subject.MEMORY -> error("memory has boards, not questions")
    }

    /** Number options around the answer, all distinct, all within [lo]..[hi], shuffled. */
    fun numberOptions(answer: Int, n: Int, lo: Int, hi: Int, r: Random): List<Token> {
        val set = linkedSetOf(answer)
        val near = (-3..3).map { answer + it }.filter { it in lo..hi && it != answer }.shuffled(r)
        for (v in near) { if (set.size >= n) break; set += v }
        while (set.size < n) set += r.nextInt(lo, hi + 1)
        return set.map { Token(number = it) }.shuffled(r)
    }

    private fun count(level: Level, r: Random): Question {
        val (lo, hi) = when (level) { Level.EASY -> 1 to 5; Level.MEDIUM -> 3 to 10; Level.HARD -> 8 to 20 }
        val n = r.nextInt(lo, hi + 1)
        val thing = r.nextInt(Things.COUNT); val color = r.nextInt(Colors.COUNT)
        return Question("How many?", Token(number = n), numberOptions(n, if (level == Level.EASY) 3 else 4, 1, hi + 2, r),
            groups = listOf(List(n) { Token(thing, color) }))
    }

    private fun addSub(level: Level, r: Random): Question {
        val plus = level == Level.EASY && r.nextInt(3) > 0 || level != Level.EASY && r.nextBoolean()
        val max = when (level) { Level.EASY -> 10; Level.MEDIUM -> 20; Level.HARD -> 100 }
        val a: Int; val b: Int; val ans: Int
        if (plus) {
            ans = r.nextInt(if (level == Level.HARD) 20 else 2, max + 1)
            a = r.nextInt(1, ans); b = ans - a
        } else {
            a = r.nextInt(if (level == Level.HARD) 20 else 2, max + 1)
            b = r.nextInt(1, a + 1).coerceAtMost(a); ans = a - b
        }
        val op = if (plus) "+" else "−"
        val thing = r.nextInt(Things.COUNT); val color = r.nextInt(Colors.COUNT)
        // Pictures help on Easy (small numbers only).
        val groups = if (level == Level.EASY) listOf(List(a) { Token(thing, color) }, List(b) { Token(thing, (color + 2) % Colors.COUNT) }) else emptyList()
        return Question("$a $op $b = ?", Token(number = ans), numberOptions(ans, if (level == Level.EASY) 3 else 4, 0, max, r), groups, op)
    }

    private fun times(level: Level, r: Random): Question {
        val tables = when (level) { Level.EASY -> listOf(2, 5, 10); Level.MEDIUM -> (2..10).toList(); Level.HARD -> (2..10).toList() }
        val t = tables.random(r); val k = r.nextInt(1, 11)
        return if (level == Level.HARD && r.nextBoolean()) {
            val total = t * k   // division always exact
            Question("$total ÷ $t = ?", Token(number = k), numberOptions(k, 4, 1, 12, r), operator = "÷")
        } else {
            val ans = t * k
            Question("$t × $k = ?", Token(number = ans), timesOptions(ans, t, k, r), operator = "×")
        }
    }

    /** Wrong answers a child might really give: neighbouring products and ±1. */
    private fun timesOptions(ans: Int, t: Int, k: Int, r: Random): List<Token> {
        val set = linkedSetOf(ans)
        listOf(t * (k + 1), t * (k - 1), ans + 1, ans - 1, (t + 1) * k, ans + 10).filter { it > 0 && it != ans }.shuffled(r).forEach { if (set.size < 4) set += it }
        return set.map { Token(number = it) }.shuffled(r)
    }

    private fun pattern(level: Level, r: Random): Question {
        if (level == Level.HARD && r.nextBoolean()) {
            // Skip counting: 2, 4, 6, ?  /  5, 10, 15, ?  /  20, 18, 16, ?
            val step = listOf(2, 3, 5, 10, -2).random(r)
            val start = if (step < 0) r.nextInt(14, 31) else r.nextInt(0, 11)
            val seq = List(4) { start + it * step }
            val ans = start + 4 * step
            return Question("What comes next?", Token(number = ans), numberOptions(ans, 4, maxOf(0, ans - 10), ans + 10, r),
                sequence = seq.map { Token(number = it) } + Token(number = null))
        }
        val unit: List<Int> = when (level) {
            Level.EASY -> listOf(0, 1)                              // AB
            Level.MEDIUM -> listOf(listOf(0, 1, 2), listOf(0, 0, 1), listOf(0, 1, 1)).random(r)
            Level.HARD -> listOf(listOf(0, 1, 2, 1), listOf(0, 0, 1, 2), listOf(0, 1, 2, 3)).random(r)
        }
        val kinds = unit.distinct().size
        val things = (0 until Things.COUNT).shuffled(r).take(kinds)
        val colors = (0 until Colors.COUNT).shuffled(r).take(kinds)
        val byColor = r.nextBoolean() && level != Level.EASY   // same picture, pattern in colour only
        fun tok(i: Int) = if (byColor) Token(things[0], colors[i]) else Token(things[i], colors[i])
        val shown = (if (level == Level.EASY) 5 else unit.size * 2 + 1).coerceAtMost(7)
        val seq = List(shown) { tok(unit[it % unit.size]) }
        val ans = tok(unit[shown % unit.size])
        val opts = linkedSetOf<Token>().apply { (0 until kinds).forEach { add(tok(it)) } }
        while (opts.size < 3) opts += Token(r.nextInt(Things.COUNT), r.nextInt(Colors.COUNT))
        return Question("What comes next?", ans, opts.toList().take(4).let { if (ans in it) it else it.dropLast(1) + ans }.shuffled(r), sequence = seq + Token(number = null))
    }

    /** Daily quiz: the same 10 mixed questions for everybody on [epochDay]. */
    fun daily(epochDay: Long): List<Question> {
        val r = Random(epochDay * 131 + 7)
        val subjects = listOf(Subject.COUNT, Subject.ADD_SUB, Subject.TIMES, Subject.PATTERN)
        return List(ROUNDS) { one(subjects[it % subjects.size], if (it < 4) Level.EASY else Level.MEDIUM, r) }
    }

    /** Memory board: pairs of picture cards, shuffled. */
    fun memory(level: Level, seed: Long): List<Token> {
        val r = Random(seed)
        val pairs = when (level) { Level.EASY -> 3; Level.MEDIUM -> 6; Level.HARD -> 8 }
        val cards = (0 until Things.COUNT).shuffled(r).take(pairs).mapIndexed { i, t -> Token(t, i % Colors.COUNT) }
        return (cards + cards).shuffled(r)
    }

    /** Memory stars: some wrong flips are luck, so allow one per pair for 3 stars. */
    fun memoryStars(misses: Int, pairs: Int): Int = when { misses <= pairs -> 3; misses <= pairs * 2 -> 2; else -> 1 }

    /** Stars from mistakes. */
    fun stars(mistakes: Int, rounds: Int = ROUNDS): Int = when {
        mistakes <= rounds / 10 -> 3
        mistakes <= rounds * 3 / 10 -> 2
        else -> 1
    }
}
