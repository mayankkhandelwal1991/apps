package com.mayank.billbuddy.domain

import com.mayank.billbuddy.reminders.WorkReminders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class ScheduleTest {
    private val today = LocalDate.of(2026, 12, 3)
    private fun bill(id: Long, due: LocalDate, repeat: Repeat = Repeat.MONTHLY, amount: Long? = 100_00, remind: Int = 3, autopay: Boolean = false, emis: Int? = null, name: String = "B$id") =
        Bill(id, name, BillKind.ELECTRICITY, amount, due, repeat, remindDaysBefore = remind, autopay = autopay, installmentsLeft = emis)

    @Test fun monthly_on_31st_clamps_and_comes_back() {
        val jan31 = LocalDate.of(2027, 1, 31)
        assertEquals(LocalDate.of(2027, 2, 28), Schedule.advance(jan31, Repeat.MONTHLY, 31))
        // From the clamped date the anchor brings it back to the 31st.
        assertEquals(LocalDate.of(2027, 3, 31), Schedule.advance(LocalDate.of(2027, 2, 28), Repeat.MONTHLY, 31))
        assertEquals(LocalDate.of(2028, 2, 29), Schedule.advance(LocalDate.of(2027, 2, 28), Repeat.YEARLY, 31))
    }

    @Test fun advance_steps_for_each_repeat() {
        val d = LocalDate.of(2026, 12, 10)
        assertEquals(LocalDate.of(2027, 2, 10), Schedule.advance(d, Repeat.BIMONTHLY, 10))
        assertEquals(LocalDate.of(2027, 3, 10), Schedule.advance(d, Repeat.QUARTERLY, 10))
        assertEquals(LocalDate.of(2027, 6, 10), Schedule.advance(d, Repeat.HALF_YEARLY, 10))
        assertEquals(LocalDate.of(2027, 12, 10), Schedule.advance(d, Repeat.YEARLY, 10))
        assertEquals(d, Schedule.advance(d, Repeat.ONCE, 10))
        assertEquals(LocalDate.of(2027, 3, 10), Schedule.advance(d, Repeat.MONTHLY, 10, steps = 3))
    }

    @Test fun status_boundaries() {
        assertEquals(DueStatus.OVERDUE, Schedule.status(bill(1, today.minusDays(1)), today))
        assertEquals(DueStatus.TODAY, Schedule.status(bill(1, today), today))
        assertEquals(DueStatus.SOON, Schedule.status(bill(1, today.plusDays(7)), today))
        assertEquals(DueStatus.LATER, Schedule.status(bill(1, today.plusDays(8)), today))
        assertEquals(DueStatus.DONE, Schedule.status(bill(1, today).copy(active = false), today))
    }

    @Test fun pay_moves_to_next_due_and_records_payment() {
        val b = bill(5, LocalDate.of(2026, 12, 5), amount = 1240_00)
        val (next, p) = Schedule.pay(b, 1250_00, today, "  paid  via UPI ")
        assertEquals(LocalDate.of(2027, 1, 5), next.dueDate)
        assertTrue(next.active)
        assertEquals(Payment(0, 5, "B5", BillKind.ELECTRICITY, 1250_00, LocalDate.of(2026, 12, 5), today, "paid via UPI"), p)
    }

    @Test fun one_time_bill_finishes_after_payment() {
        val (next, _) = Schedule.pay(bill(1, today, Repeat.ONCE), 1, today)
        assertFalse(next.active)
        assertEquals(today, next.dueDate)
    }

    @Test fun emi_counts_down_and_finishes() {
        val b = bill(1, today, emis = 2)
        val once = Schedule.settle(b)
        assertEquals(1, once.installmentsLeft)
        assertTrue(once.active)
        val twice = Schedule.settle(once)
        assertEquals(0, twice.installmentsLeft)
        assertFalse(twice.active)
    }

    @Test fun groups_sorted_and_split() {
        val bills = listOf(
            bill(1, today.plusDays(20), name = "Later"),
            bill(2, today.minusDays(2), name = "Late"),
            bill(3, today.plusDays(2), name = "Soon"),
            bill(4, today, name = "Now"),
            bill(5, today, name = "Done").copy(active = false),
        )
        val g = Schedule.group(bills, today)
        assertEquals(listOf("Late"), g.overdue.map { it.name })
        assertEquals(listOf("Now", "Soon"), g.thisWeek.map { it.name })
        assertEquals(listOf("Later"), g.later.map { it.name })
        assertEquals(listOf("Done"), g.finished.map { it.name })
    }

    @Test fun occurrences_in_month_include_repeats_and_respect_emis() {
        val month = YearMonth.of(2027, 3)
        val bills = listOf(
            bill(1, LocalDate.of(2026, 12, 15)),                       // monthly → 15 Mar
            bill(2, LocalDate.of(2026, 12, 20), Repeat.QUARTERLY),      // → 20 Mar
            bill(3, LocalDate.of(2026, 12, 25), emis = 2),             // Dec, Jan only → none in Mar
            bill(4, LocalDate.of(2027, 3, 1), Repeat.ONCE),             // 1 Mar
            bill(5, LocalDate.of(2026, 12, 10), Repeat.YEARLY),         // Dec only → none
        )
        val occ = Schedule.occurrences(bills, month)
        assertEquals(listOf(4L to 1, 1L to 15, 2L to 20), occ.map { it.bill.id to it.date.dayOfMonth })
    }

    @Test fun due_in_month_adds_overdue_from_earlier_months_for_current_month() {
        val month = YearMonth.from(today)
        val bills = listOf(
            bill(1, LocalDate.of(2026, 11, 28), amount = 500_00),              // overdue since Nov, next 28 Dec
            bill(2, LocalDate.of(2026, 12, 20), amount = null),                // varies: counts 0
            bill(3, LocalDate.of(2026, 12, 1), amount = 200_00),               // overdue this month
        )
        // Nov overdue 500 + its Dec repeat 500 + 200
        assertEquals(1200_00, Schedule.dueInMonth(bills, month, today))
        assertEquals(700_00, Schedule.dueInMonth(bills, month.plusMonths(1), today))
    }

    @Test fun reminders_window_and_autopay() {
        val bills = listOf(
            bill(1, today.plusDays(3), remind = 3),               // in window
            bill(2, today.plusDays(4), remind = 3),               // not yet
            bill(3, today.minusDays(1)),                          // overdue
            bill(4, today.minusDays(1), autopay = true),          // overdue autopay: assume debited
            bill(5, today, autopay = true),                       // autopay due today: heads-up
            bill(6, today.plusDays(1), autopay = true, remind = 7), // autopay: only on the day
            bill(7, today, remind = 0).copy(active = false),
        )
        assertEquals(listOf(3L, 5L, 1L), Schedule.toRemind(bills, today).map { it.id })
    }

    @Test fun reminder_delay_until_next_hour() {
        val now = LocalDateTime.of(2026, 12, 3, 8, 30)
        assertEquals(Duration.ofMinutes(30), WorkReminders.delayUntil(9, now))
        assertEquals(Duration.ofHours(23).plusMinutes(30), WorkReminders.delayUntil(8, now))
        assertEquals(Duration.ofHours(24), WorkReminders.delayUntil(8, LocalDateTime.of(2026, 12, 3, 8, 0)))
    }

    @Test fun clean_text() {
        assertEquals("a b", Validation.cleanText("  a \n b ", 10))
        assertEquals("abc", Validation.cleanText("abcdef", 3))
        assertNull(null)
    }
}
