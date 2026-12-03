package com.mayank.billbuddy.ui

import com.mayank.billbuddy.data.prefs.Prefs
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.Payment
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.fakes.FakePreferences
import com.mayank.billbuddy.fakes.FakeReminders
import com.mayank.billbuddy.fakes.FakeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {
    @get:Rule val main = MainDispatcherRule()

    private val zone = ZoneId.of("Asia/Kolkata")
    private val today = LocalDate.of(2026, 12, 3)
    private val clock = Clock.fixed(today.atTime(10, 0).atZone(zone).toInstant(), zone)
    private val repo = FakeRepository()
    private val prefs = FakePreferences()

    private fun bill(id: Long, due: LocalDate, amount: Long? = 500_00, repeat: Repeat = Repeat.MONTHLY, kind: BillKind = BillKind.ELECTRICITY) =
        Bill(id, "B$id", kind, amount, due, repeat)

    /** Keeps a WhileSubscribed state flowing during the test. */
    private fun <T> TestScope.collect(flow: StateFlow<T>) { backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect {} } }

    @Test fun home_groups_totals_and_quick_pay() = runTest {
        repo.bills.value = listOf(bill(1, today.minusDays(2)), bill(2, today.plusDays(3), amount = null), bill(3, today.plusDays(20)))
        repo.payments.value = listOf(Payment(1, 9, "Old", BillKind.WATER, 200_00, today.minusDays(5), today.minusDays(1)))
        val vm = HomeViewModel(repo, prefs, clock)
        collect(vm.state)
        val s = vm.state.value
        assertEquals(listOf(1L), s.groups.overdue.map { it.id })
        assertEquals(listOf(2L), s.groups.thisWeek.map { it.id })
        assertEquals(1000_00, s.dueThisMonth) // bill 1 (1 Dec) + bill 3 (23 Dec); bill 2 varies
        assertEquals(200_00, s.paidThisMonth)

        assertFalse(vm.pay(repo.bills.value.first { it.id == 1L }, "abc", today))
        assertFalse(vm.pay(repo.bills.value.first { it.id == 1L }, "500", today.plusDays(1)))
        assertTrue(vm.pay(repo.bills.value.first { it.id == 1L }, "510", today))
        assertEquals(LocalDate.of(2027, 1, 1), repo.bills.value.first { it.id == 1L }.dueDate)
        assertEquals(510_00, repo.payments.value.last().amountPaise)
        assertEquals(710_00, vm.state.value.paidThisMonth)
        assertTrue(vm.state.value.groups.overdue.isEmpty())
    }

    @Test fun add_bill_uses_kind_label_and_validates() = runTest {
        val vm = BillEditViewModel(repo, clock, 0, BillKind.INSURANCE) { "Label ${it.code}" }
        advanceUntilIdle()
        assertEquals(Repeat.YEARLY, vm.state.value.repeat)
        assertEquals(today, vm.state.value.dueDate)
        vm.setAmount("12x34") // filtered to digits
        assertEquals("1234", vm.state.value.amount)
        vm.setAmount("1.2.3")
        vm.save(); advanceUntilIdle()
        assertEquals(EditError.AMOUNT, vm.state.value.error)
        vm.setAmount("")
        vm.setDueDate(LocalDate.of(2027, 1, 31))
        vm.setRemindDays(7)
        vm.save(); advanceUntilIdle()
        assertTrue(vm.state.value.saved)
        val b = repo.bills.value.single()
        assertEquals("Label insurance", b.name)
        assertNull(b.amountPaise)
        assertEquals(31, b.anchorDay)
        assertEquals(7, b.remindDaysBefore)
    }

    @Test fun emi_installments_validated_and_ignored_for_one_time() = runTest {
        val vm = BillEditViewModel(repo, clock, 0, BillKind.LOAN_EMI) { it.code }
        advanceUntilIdle()
        vm.setName("  Car   loan ")
        vm.setAmount("12500")
        vm.setInstallments("0")
        vm.save(); advanceUntilIdle()
        assertEquals(EditError.INSTALLMENTS, vm.state.value.error)
        vm.setInstallments("24")
        vm.save(); advanceUntilIdle()
        val b = repo.bills.value.single()
        assertEquals("Car loan", b.name)
        assertEquals(24, b.installmentsLeft)
        assertEquals(12_500_00L, b.amountPaise)

        val once = BillEditViewModel(repo, clock, 0, BillKind.LOAN_EMI) { it.code }
        advanceUntilIdle()
        once.setRepeat(Repeat.ONCE); once.setInstallments("5"); once.save(); advanceUntilIdle()
        assertNull(repo.bills.value.last().installmentsLeft)
    }

    @Test fun edit_keeps_anchor_unless_date_changes_and_reactivates() = runTest {
        repo.bills.value = listOf(bill(4, LocalDate.of(2027, 2, 28)).copy(anchorDay = 31, active = false))
        val vm = BillEditViewModel(repo, clock, 4, null) { it.code }
        advanceUntilIdle()
        assertTrue(vm.state.value.isEdit)
        assertEquals("500", vm.state.value.amount.substringBefore('.'))
        vm.setNote("note"); vm.save(); advanceUntilIdle()
        assertEquals(31, repo.bills.value.single().anchorDay)
        assertTrue(repo.bills.value.single().active)

        val vm2 = BillEditViewModel(repo, clock, 4, null) { it.code }
        advanceUntilIdle()
        vm2.setDueDate(LocalDate.of(2027, 3, 15)); vm2.save(); advanceUntilIdle()
        assertEquals(15, repo.bills.value.single().anchorDay)

        val vm3 = BillEditViewModel(repo, clock, 4, null) { it.code }
        advanceUntilIdle()
        vm3.delete(); advanceUntilIdle()
        assertTrue(vm3.state.value.deleted)
        assertTrue(repo.bills.value.isEmpty())
    }

    @Test fun detail_pay_and_skip() = runTest {
        repo.bills.value = listOf(bill(1, today))
        val vm = BillDetailViewModel(repo, clock, 1)
        collect(vm.state)
        assertEquals(1L, vm.state.value.bill?.id)
        assertTrue(vm.pay("500", today, "UPI"))
        assertEquals(LocalDate.of(2027, 1, 3), vm.state.value.bill?.dueDate)
        assertEquals("UPI", vm.state.value.payments.single().note)
        vm.skip(); advanceUntilIdle()
        assertEquals(LocalDate.of(2027, 2, 3), vm.state.value.bill?.dueDate)
        assertEquals(1, vm.state.value.payments.size)
        vm.deletePayment(vm.state.value.payments.single().id); advanceUntilIdle()
        assertTrue(vm.state.value.payments.isEmpty())
    }

    @Test fun calendar_month_and_selection() = runTest {
        repo.bills.value = listOf(bill(1, LocalDate.of(2026, 12, 10)), bill(2, LocalDate.of(2026, 12, 10), amount = 50_00), bill(3, LocalDate.of(2026, 12, 25), amount = null))
        val vm = CalendarViewModel(repo, clock)
        collect(vm.state)
        assertEquals(YearMonth.of(2026, 12), vm.state.value.month)
        assertEquals(550_00, vm.state.value.total)
        assertEquals(3, vm.state.value.shown.size)
        vm.select(LocalDate.of(2026, 12, 10))
        assertEquals(listOf(1L, 2L), vm.state.value.shown.map { it.bill.id })
        vm.select(LocalDate.of(2026, 12, 10)) // tap again clears
        assertNull(vm.state.value.selected)
        vm.select(LocalDate.of(2026, 12, 25))
        vm.setMonth(YearMonth.of(2027, 1))
        assertNull(vm.state.value.selected)
        assertEquals(3, vm.state.value.occurrences.size)
    }

    @Test fun history_month_totals_and_no_future() = runTest {
        repo.payments.value = listOf(
            Payment(1, 1, "A", BillKind.RENT, 15000_00, today, today),
            Payment(2, 2, "B", BillKind.MOBILE, 299_00, today, today.minusDays(1)),
            Payment(3, 2, "B", BillKind.MOBILE, 299_00, today, LocalDate.of(2026, 11, 3)),
        )
        val vm = HistoryViewModel(repo, clock)
        collect(vm.state)
        assertEquals(15299_00, vm.state.value.total)
        assertEquals(listOf(BillKind.RENT, BillKind.MOBILE), vm.state.value.byKind.map { it.first })
        assertFalse(vm.state.value.canGoNext)
        vm.setMonth(YearMonth.of(2027, 1))
        assertEquals(YearMonth.of(2026, 12), vm.state.value.month)
        vm.setMonth(YearMonth.of(2026, 11))
        assertEquals(299_00, vm.state.value.total)
        assertTrue(vm.state.value.canGoNext)
    }

    @Test fun settings_reminders_backup() = runTest {
        val reminders = FakeReminders(allowed = false)
        val vm = SettingsViewModel(repo, prefs, reminders)
        collect(vm.state)
        vm.setReminders(true, 21); advanceUntilIdle()
        assertEquals(Triple(true, 21, true), reminders.scheduled.last())
        assertEquals(21, vm.state.value.prefs.reminderHour)

        vm.remindNow(); advanceUntilIdle()
        assertEquals(SettingsEvent.NotificationsBlocked, vm.state.value.event)
        reminders.allowed = true
        vm.remindNow(); advanceUntilIdle()
        assertEquals(SettingsEvent.Reminded(2), vm.state.value.event)
        vm.consumeEvent()

        repo.bills.value = listOf(bill(1, today), bill(2, today.plusDays(1)))
        repo.payments.value = listOf(Payment(1, 1, "B1", BillKind.ELECTRICITY, 1_00, today, today))
        val csv = vm.exportCsv()
        assertEquals(SettingsEvent.Exported(2), vm.state.value.event)
        repo.bills.value = emptyList(); repo.payments.value = emptyList()
        vm.importCsv(csv); advanceUntilIdle()
        assertEquals(SettingsEvent.Imported(2, 1, 0), vm.state.value.event)
        assertEquals(listOf(1L, 2L), repo.bills.value.map { it.id })
        vm.importCsv("hello"); advanceUntilIdle()
        assertEquals(SettingsEvent.ImportFailed, vm.state.value.event)
        assertEquals(2, repo.bills.value.size)
    }

    @Test fun root_onboarding() = runTest {
        val p = FakePreferences(Prefs())
        val vm = RootViewModel(p)
        advanceUntilIdle()
        assertEquals(false, vm.prefsState.value?.onboarded)
        vm.finishOnboarding(); advanceUntilIdle()
        assertEquals(true, vm.prefsState.value?.onboarded)
    }
}
