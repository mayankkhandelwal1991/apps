package com.mayank.billbuddy.fakes

import com.mayank.billbuddy.data.BillRepository
import com.mayank.billbuddy.data.prefs.PreferenceStore
import com.mayank.billbuddy.data.prefs.Prefs
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.Payment
import com.mayank.billbuddy.reminders.ReminderControl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate

class FakeRepository : BillRepository {
    val bills = MutableStateFlow<List<Bill>>(emptyList())
    val payments = MutableStateFlow<List<Payment>>(emptyList())
    private var nextId = 1L

    override fun observeBills(): Flow<List<Bill>> = bills
    override fun observeBill(id: Long) = bills.map { l -> l.firstOrNull { it.id == id } }
    override fun observePayments(from: LocalDate, to: LocalDate) = payments.map { l -> l.filter { it.paidOn in from..to }.sortedByDescending { it.paidOn } }
    override fun observePaymentsFor(billId: Long) = payments.map { l -> l.filter { it.billId == billId } }
    override fun observeBillCount() = bills.map { it.size }
    override suspend fun bills() = bills.value
    override suspend fun get(id: Long) = bills.value.firstOrNull { it.id == id }
    override suspend fun save(b: Bill): Long {
        val id = if (b.id == 0L) nextId++ else b.id
        bills.update { l -> l.filter { it.id != id } + b.copy(id = id) }
        return id
    }
    override suspend fun delete(id: Long) = bills.update { l -> l.filter { it.id != id } }
    override suspend fun settle(updated: Bill, payment: Payment?) {
        save(updated)
        if (payment != null) payments.update { it + payment.copy(id = nextId++) }
    }
    override suspend fun deletePayment(id: Long) = payments.update { l -> l.filter { it.id != id } }
    override suspend fun snapshot() = bills.value to payments.value
    override suspend fun replaceAll(bills: List<Bill>, payments: List<Payment>) {
        this.bills.value = bills
        this.payments.value = payments.mapIndexed { i, p -> p.copy(id = 1000L + i) }
    }
}

class FakePreferences(initial: Prefs = Prefs(onboarded = true)) : PreferenceStore {
    val state = MutableStateFlow(initial)
    override val prefs: Flow<Prefs> = state
    override suspend fun setOnboarded() = state.update { it.copy(onboarded = true) }
    override suspend fun setReminders(on: Boolean, hour: Int) = state.update { it.copy(remindersOn = on, reminderHour = hour) }
    override suspend fun setLastReminded(epochDay: Long) = state.update { it.copy(lastRemindedDay = epochDay) }
}

class FakeReminders(var allowed: Boolean = true, var dueCount: Int = 2) : ReminderControl {
    val scheduled = mutableListOf<Triple<Boolean, Int, Boolean>>()
    var forcedRuns = 0
    override fun schedule(on: Boolean, hour: Int, replace: Boolean) { scheduled += Triple(on, hour, replace) }
    override suspend fun remindNow(force: Boolean): Int { if (force) forcedRuns++; return dueCount }
    override fun canNotify() = allowed
}
