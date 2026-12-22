package com.mayank.udhaaros.ui

import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.CustomerSort
import com.mayank.udhaaros.domain.LedgerMath
import com.mayank.udhaaros.domain.TxnType
import com.mayank.udhaaros.fakes.FakeLedgerRepository
import com.mayank.udhaaros.ui.screens.customers.CustomerDetailUiState
import com.mayank.udhaaros.ui.screens.customers.CustomerDetailViewModel
import com.mayank.udhaaros.ui.screens.customers.CustomerEditViewModel
import com.mayank.udhaaros.ui.screens.customers.CustomersViewModel
import com.mayank.udhaaros.ui.screens.dashboard.DashboardUiState
import com.mayank.udhaaros.ui.screens.dashboard.DashboardViewModel
import com.mayank.udhaaros.ui.screens.ledger.EntryViewModel
import com.mayank.udhaaros.ui.screens.reports.RangePreset
import com.mayank.udhaaros.ui.screens.reports.ReportsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class LedgerViewModelsTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = FakeLedgerRepository()

    @Test fun addCustomerValidatesAndSaves() = runTest {
        val vm = CustomerEditViewModel(repo, null)
        vm.save()
        assertEquals(R.string.val_required, vm.state.value.nameErrorRes)
        vm.onName("Sita Devi"); vm.onPhone("12345"); vm.save()
        assertEquals(R.string.val_phone, vm.state.value.phoneErrorRes)
        vm.onPhone("98765 43210"); vm.save()
        assertNotNull(vm.state.value.savedId)
        assertEquals("Sita Devi", repo.customers.value.values.single().name)
    }

    @Test fun creditEntryValidationAndBalance() = runTest {
        val cid = repo.addCustomer("Sita", "", "")
        val vm = EntryViewModel(repo, TxnType.CREDIT, cid) { 10_000L }
        assertEquals(cid, vm.state.value.selected?.id)
        listOf("", "0", "0.00", "abc", "1.234", "99999999").forEach { bad ->
            vm.onAmount(bad); vm.save()
            assertEquals("amount '$bad'", R.string.val_amount, vm.state.value.amountErrorRes)
        }
        assertTrue(repo.txns.value.isEmpty())
        vm.onAmount("-5") // minus sign cannot be typed: input is sanitised to "5"
        assertEquals("5", vm.state.value.amount)
        vm.onAmount("1,250.50"); vm.onNote("rice")
        assertEquals(125050L, vm.state.value.balanceAfterPaise)
        vm.save()
        assertTrue(vm.state.value.saved)
        val c = repo.customers.value.getValue(cid)
        assertEquals(125050L, c.balancePaise)
        assertEquals(125050L, c.totalCreditPaise)
        assertTrue(LedgerMath.isConsistent(c, repo.txns.value))
    }

    @Test fun paymentReducesBalanceAndFutureDateRejected() = runTest {
        val cid = repo.addCustomer("Sita", "", "")
        repo.addEntry(repo.customers.value.getValue(cid), TxnType.CREDIT, 100_000, "", 1)
        val vm = EntryViewModel(repo, TxnType.PAYMENT, cid) { 10_000_000L }
        vm.onAmount("400")
        vm.onDateTime(10_000_000L + 3_600_000L); vm.save()
        assertEquals(R.string.val_future_date, vm.state.value.dateErrorRes)
        vm.onDateTime(9_000_000L); vm.save()
        assertTrue(vm.state.value.saved)
        assertEquals(60_000L, repo.customers.value.getValue(cid).balancePaise)
        assertEquals(40_000L, repo.customers.value.getValue(cid).totalPaymentPaise)
    }

    @Test fun entryWithoutCustomerIsRejected() = runTest {
        repo.addCustomer("Sita", "", "")
        val vm = EntryViewModel(repo, TxnType.CREDIT, null) { 10L }
        vm.onAmount("10"); vm.save()
        assertEquals(R.string.val_customer, vm.state.value.customerErrorRes)
        assertTrue(repo.txns.value.isEmpty())
    }

    @Test fun saveErrorIsSurfaced() = runTest {
        val cid = repo.addCustomer("Sita", "", "")
        val vm = EntryViewModel(repo, TxnType.CREDIT, cid) { 10L }
        repo.failWith = RuntimeException("boom")
        vm.onAmount("10"); vm.save()
        assertEquals(R.string.error_generic, vm.state.value.errorRes)
        assertTrue(!vm.state.value.saved && !vm.state.value.saving)
    }

    @Test fun editingAnEntryCancelsTheOldOneAndSavesTheNewAmount() = runTest {
        val cid = repo.addCustomer("Sita", "", "")
        val oldId = repo.addEntry(repo.customers.value.getValue(cid), TxnType.CREDIT, 50_000, "rice", 1_000)
        val vm = EntryViewModel(repo, TxnType.CREDIT, cid, editTxnId = oldId) { 10_000_000L }
        assertTrue(vm.state.value.isEdit)
        assertEquals("rice", vm.state.value.note)
        assertEquals(50_000L, repo.customers.value.getValue(cid).balancePaise)
        vm.onAmount("300")
        assertEquals(30_000L, vm.state.value.balanceAfterPaise) // old amount is taken out first
        vm.save()
        assertTrue(vm.state.value.saved)
        val c = repo.customers.value.getValue(cid)
        assertEquals(30_000L, c.balancePaise)
        val l = repo.txns.value
        assertEquals(3, l.size)
        assertEquals(EntryViewModel.EDITED_NOTE, l.single { it.reversalOf == oldId }.note)
        assertTrue(l.single { it.id == oldId }.isReversed)
        assertTrue(LedgerMath.isConsistent(c, l))
    }

    @Test fun reversalViaDetailViewModel() = runTest {
        val cid = repo.addCustomer("Sita", "", "")
        repo.addEntry(repo.customers.value.getValue(cid), TxnType.CREDIT, 5000, "", 1)
        val vm = CustomerDetailViewModel(repo, cid)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        val content = vm.state.value as CustomerDetailUiState.Content
        assertEquals(5000L, content.customer.balancePaise)
        vm.reverse(content.txns.single(), "wrong customer")
        val after = vm.state.value as CustomerDetailUiState.Content
        assertEquals(0L, after.customer.balancePaise)
        assertEquals(2, after.txns.size)
        assertTrue(after.txns.any { it.isReversed } && after.txns.any { it.isReversal })
        assertTrue(LedgerMath.isConsistent(after.customer, repo.txns.value))
        // A reversed entry cannot be reversed again; balance is unchanged.
        vm.reverse(after.txns.first { it.isReversed }, "")
        assertEquals(0L, (vm.state.value as CustomerDetailUiState.Content).customer.balancePaise)
    }

    @Test fun archivedCustomerShowsNotFound() = runTest {
        val cid = repo.addCustomer("Sita", "", "")
        val vm = CustomerDetailViewModel(repo, cid)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        CustomerEditViewModel(repo, cid).delete()
        assertEquals(CustomerDetailUiState.NotFound, vm.state.value)
    }

    @Test fun dashboardTotals() = runTest {
        val a = repo.addCustomer("A", "", ""); val b = repo.addCustomer("B", "", "")
        repo.addEntry(repo.customers.value.getValue(a), TxnType.CREDIT, 10_000, "", 1)
        repo.addEntry(repo.customers.value.getValue(a), TxnType.PAYMENT, 2_500, "", 2)
        repo.addEntry(repo.customers.value.getValue(b), TxnType.CREDIT, 700, "", 3)
        val vm = DashboardViewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        val s = vm.state.value as DashboardUiState.Content
        assertEquals(8_200L, s.totals.outstandingPaise)
        assertEquals(2_500L, s.totals.collectedPaise)
        assertEquals(2, s.totals.customerCount)
        assertEquals(2, s.totals.customersWithDues)
        assertEquals(3, s.recent.size)
    }

    @Test fun dashboardErrorState() = runTest {
        repo.failReads = RuntimeException("offline")
        val vm = DashboardViewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        assertTrue(vm.state.value is DashboardUiState.Error)
    }

    @Test fun customersSearchAndSort() = runTest {
        val a = repo.addCustomer("Zara", "9000000001", "")
        repo.addCustomer("amit", "9876500002", "")
        repo.addEntry(repo.customers.value.getValue(a), TxnType.CREDIT, 100, "", 1)
        val vm = CustomersViewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.onSort(CustomerSort.NAME)
        assertEquals(listOf("amit", "Zara"), vm.state.value.visible.map { it.name })
        vm.onSort(CustomerSort.BALANCE)
        assertEquals("Zara", vm.state.value.visible.first().name)
        vm.onQuery("98765")
        assertEquals(listOf("amit"), vm.state.value.visible.map { it.name })
    }

    @Test fun reportsForPresetRanges() = runTest {
        val zone = ZoneId.of("Asia/Kolkata")
        val today = LocalDate.of(2026, 12, 2)
        val cid = repo.addCustomer("A", "", "")
        val c = { repo.customers.value.getValue(cid) }
        fun ms(d: LocalDate) = d.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        repo.addEntry(c(), TxnType.CREDIT, 1000, "", ms(today))
        repo.addEntry(c(), TxnType.PAYMENT, 300, "", ms(today.minusDays(1)))
        repo.addEntry(c(), TxnType.CREDIT, 5000, "", ms(LocalDate.of(2026, 11, 15)))
        val vm = ReportsViewModel(repo, zone) { today }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        assertEquals(1000L, vm.state.value.summary.creditPaise) // this month
        assertEquals(300L, vm.state.value.summary.paymentPaise)
        vm.selectPreset(RangePreset.TODAY)
        assertEquals(1, vm.state.value.summary.entryCount)
        vm.selectPreset(RangePreset.LAST_MONTH)
        assertEquals(5000L, vm.state.value.summary.creditPaise)
        vm.selectCustom(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 11, 1)) // swapped order is normalised
        assertEquals(3, vm.state.value.summary.entryCount)
        assertEquals(5700L, vm.state.value.outstandingNowPaise)
        assertNull(vm.state.value.errorRes)
    }
}
