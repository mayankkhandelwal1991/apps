package com.mayank.padhaiplan.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Subject colours (index stored in the database). */
val SUBJECT_COLORS = listOf(0xFF1E88E5, 0xFFE53935, 0xFF43A047, 0xFF8E24AA, 0xFFFB8C00, 0xFF00897B, 0xFF6D4C41, 0xFF3949AB, 0xFFD81B60, 0xFF546E7A)
val SUBJECT_EMOJIS = listOf("📘", "📕", "📗", "📙", "🧪", "➗", "🌍", "💻", "✍️", "🎨")

data class Subject(
    val id: Long = 0,
    val name: String,
    val colorIndex: Int = 0,
    val emojiIndex: Int = 0,
    val examDate: LocalDate? = null,
    val weeklyGoalMinutes: Int = 0,
) {
    val color: Long get() = SUBJECT_COLORS[colorIndex.mod(SUBJECT_COLORS.size)]
    val emoji: String get() = SUBJECT_EMOJIS[emojiIndex.mod(SUBJECT_EMOJIS.size)]
}

/** A chapter / topic / assignment to finish, optionally by [dueDate]. */
data class Topic(
    val id: Long = 0,
    val subjectId: Long,
    val title: String,
    val dueDate: LocalDate? = null,
    val doneOn: LocalDate? = null,
    val revisions: Int = 0,
) {
    val done: Boolean get() = doneOn != null
}

data class Session(val id: Long = 0, val subjectId: Long, val date: LocalDate, val minutes: Int, val note: String = "")

object Validation {
    const val NAME_MAX = 30
    const val TOPIC_MAX = 80
    const val NOTE_MAX = 120
    const val MINUTES_MAX = 16 * 60
    val GOAL_CHOICES = listOf(0, 60, 120, 180, 300, 420, 600)   // minutes per week

    fun cleanText(s: String, max: Int): String = s.replace(Regex("\\s+"), " ").trim().take(max)
    fun parseMinutes(h: String, m: String): Int? {
        val hh = if (h.isBlank()) 0 else h.trim().toIntOrNull() ?: return null
        val mm = if (m.isBlank()) 0 else m.trim().toIntOrNull() ?: return null
        val total = hh * 60 + mm
        return total.takeIf { hh >= 0 && mm in 0..59 && it in 1..MINUTES_MAX }
    }
}

data class SubjectProgress(val subject: Subject, val topics: Int, val done: Int, val weekMinutes: Int, val examInDays: Int?) {
    val fraction: Float get() = if (topics == 0) 0f else done.toFloat() / topics
}

object Study {
    fun daysUntil(d: LocalDate, today: LocalDate) = ChronoUnit.DAYS.between(today, d).toInt()

    /** Monday of [d]'s week. */
    fun weekStart(d: LocalDate): LocalDate = d.minusDays((d.dayOfWeek.value - 1).toLong())

    fun minutesOn(sessions: List<Session>, day: LocalDate) = sessions.filter { it.date == day }.sumOf { it.minutes }

    /** Consecutive days with study up to today (today counts only if studied; yesterday keeps the streak alive). */
    fun streak(sessions: List<Session>, today: LocalDate): Int {
        val days = sessions.filter { it.minutes > 0 }.map { it.date }.toSet()
        var d = if (today in days) today else today.minusDays(1)
        var n = 0
        while (d in days) { n++; d = d.minusDays(1) }
        return n
    }

    /** Minutes per day for the 7 days ending today (oldest first). */
    fun lastWeek(sessions: List<Session>, today: LocalDate): List<Pair<LocalDate, Int>> =
        (6 downTo 0).map { today.minusDays(it.toLong()) }.map { it to minutesOn(sessions, it) }

    fun progress(subjects: List<Subject>, topics: List<Topic>, sessions: List<Session>, today: LocalDate): List<SubjectProgress> {
        val ws = weekStart(today)
        return subjects.map { s ->
            val t = topics.filter { it.subjectId == s.id }
            SubjectProgress(
                s, t.size, t.count { it.done },
                sessions.filter { it.subjectId == s.id && it.date >= ws && it.date <= today }.sumOf { it.minutes },
                s.examDate?.let { daysUntil(it, today) }?.takeIf { it >= 0 },
            )
        }
    }

    /** Open topics due by [today] (overdue first), then the rest due within a week. */
    fun dueTopics(topics: List<Topic>, today: LocalDate, withinDays: Int = 0): List<Topic> =
        topics.filter { !it.done && it.dueDate != null && daysUntil(it.dueDate, today) <= withinDays }.sortedBy { it.dueDate }

    /** Daily goal: the subjects' weekly goals spread over 7 days. */
    fun dailyGoal(subjects: List<Subject>): Int = subjects.sumOf { it.weeklyGoalMinutes } / 7

    fun formatMinutes(m: Int): String = if (m < 60) "${m}m" else if (m % 60 == 0) "${m / 60}h" else "${m / 60}h ${m % 60}m"
}
