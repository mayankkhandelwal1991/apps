package com.mayank.brainykidsacademy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionsTest {
    private val quizSubjects = Subject.entries.filter { it != Subject.MEMORY }

    @Test fun everyQuestionHasExactlyOneRightOption() {
        for (s in quizSubjects) for (l in Level.entries) for (seed in 1L..300L) {
            val qs = Questions.lesson(s, l, seed)
            assertEquals("$s $l $seed", Questions.ROUNDS, qs.size)
            for (q in qs) {
                assertEquals("$s $l $q", 1, q.options.count { it == q.answer })
                assertEquals("distinct options $q", q.options.size, q.options.distinct().size)
                assertTrue("3-4 options $q", q.options.size in 3..4)
            }
        }
    }

    @Test fun answersAreCorrectMaths() {
        for (l in Level.entries) for (seed in 1L..300L) {
            for (q in Questions.lesson(Subject.ADD_SUB, l, seed) + Questions.lesson(Subject.TIMES, l, seed)) {
                val m = Regex("""(\d+) (.) (\d+) = \?""").matchEntire(q.text)!!
                val (a, op, b) = Triple(m.groupValues[1].toInt(), m.groupValues[2], m.groupValues[3].toInt())
                val want = when (op) { "+" -> a + b; "−" -> a - b; "×" -> a * b; else -> { assertEquals(0, a % b); a / b } }
                assertEquals(q.text, want, q.answer.number)
                assertTrue("no negatives ${q.text}", want >= 0)
            }
            for (q in Questions.lesson(Subject.COUNT, l, seed)) assertEquals(q.groups[0].size, q.answer.number)
        }
    }

    @Test fun easyStaysSmall() {
        for (seed in 1L..300L) {
            Questions.lesson(Subject.COUNT, Level.EASY, seed).forEach { assertTrue(it.answer.number!! <= 5) }
            Questions.lesson(Subject.ADD_SUB, Level.EASY, seed).forEach { assertTrue(it.answer.number!! <= 10) }
        }
    }

    @Test fun memoryBoardsArePairs() {
        for (l in Level.entries) for (seed in 1L..100L) {
            val b = Questions.memory(l, seed)
            assertTrue(b.groupBy { it }.values.all { it.size == 2 })
        }
    }

    @Test fun dailyIsSameForEveryoneAndValid() {
        assertEquals(Questions.daily(20_000), Questions.daily(20_000))
        for (d in 20_000L..20_400L) Questions.daily(d).forEach { q -> assertEquals(1, q.options.count { it == q.answer }) }
    }

    @Test fun stars() {
        assertEquals(3, Questions.stars(0)); assertEquals(3, Questions.stars(1)); assertEquals(2, Questions.stars(3)); assertEquals(1, Questions.stars(4))
        assertEquals(3, Questions.memoryStars(6, 6)); assertEquals(2, Questions.memoryStars(12, 6)); assertEquals(1, Questions.memoryStars(13, 6))
    }
}
