package com.mayank.billbuddy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.billbuddy.data.BillRepository
import com.mayank.billbuddy.data.prefs.PreferenceStore
import com.mayank.billbuddy.data.prefs.Prefs
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillGroups
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.Csv
import com.mayank.billbuddy.domain.Money
import com.mayank.billbuddy.domain.Occurrence
import com.mayank.billbuddy.domain.Payment
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.domain.Schedule
import com.mayank.billbuddy.domain.Validation
import com.mayank.billbuddy.reminders.ReminderControl
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

private val WhileSubscribed = SharingStarted.WhileSubscribed(5_000)

/**
 * Records a payment for [bill] and moves it to its next due date.
 * Returns false (and changes nothing) when the amount is not valid or the date is in the future.
 */
suspend fun payBill(repo: BillRepository, bill: Bill, amountInput: String, paidOn: LocalDate, today: LocalDate, note: String = ""): Boolean {
    val amount = Money.parseToPaise(amountInput) ?: return false
    if (paidOn > today || !bill.active) return false
    val (updated, payment) = Schedule.pay(bill, amount, paidOn, note)
    repo.settle(updated, payment)
    return true
}

// ---------------------------------------------------------------- root

class RootViewModel(private val prefs: PreferenceStore) : ViewModel() {
    /** null while loading. */
    val prefsState: StateFlow<Prefs?> = prefs.prefs.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    fun finishOnboarding() = viewModelScope.launch { prefs.setOnboarded() }
}

// ---------------------------------------------------------------- home

data class HomeState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val groups: BillGroups = BillGroups(emptyList(), emptyList(), emptyList(), emptyList()),
    val dueThisMonth: Long = 0,
    val paidThisMonth: Long = 0,
    val remindersOn: Boolean = true,
    val hasBills: Boolean = false,
)

class HomeViewModel(private val repo: BillRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val today get() = LocalDate.now(clock)

    val state: StateFlow<HomeState> = run {
        val t = today
        val month = YearMonth.from(t)
        combine(repo.observeBills(), repo.observePayments(month.atDay(1), month.atEndOfMonth()), prefs.prefs) { bills, pays, p ->
            HomeState(
                loading = false, today = t,
                groups = Schedule.group(bills, t),
                dueThisMonth = Schedule.dueInMonth(bills, month, t),
                paidThisMonth = pays.sumOf { it.amountPaise },
                remindersOn = p.remindersOn,
                hasBills = bills.isNotEmpty(),
            )
        }.stateIn(viewModelScope, WhileSubscribed, HomeState())
    }

    /** Quick "Paid" from the list. */
    suspend fun pay(bill: Bill, amountInput: String, paidOn: LocalDate): Boolean = payBill(repo, bill, amountInput, paidOn, today)
}

// ---------------------------------------------------------------- calendar

data class CalendarState(
    val month: YearMonth = YearMonth.of(2000, 1),
    val today: LocalDate = LocalDate.MIN,
    val selected: LocalDate? = null,
    val occurrences: List<Occurrence> = emptyList(),
    val total: Long = 0,
) {
    val byDay: Map<LocalDate, List<Occurrence>> get() = occurrences.groupBy { it.date }
    /** Bills on the selected day, or the whole month when no day is selected. */
    val shown: List<Occurrence> get() = selected?.let { d -> occurrences.filter { it.date == d } } ?: occurrences
}

class CalendarViewModel(repo: BillRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))
    private val selected = MutableStateFlow<LocalDate?>(null)

    val state: StateFlow<CalendarState> = combine(repo.observeBills(), month, selected) { bills, m, sel ->
        val occ = Schedule.occurrences(bills, m)
        CalendarState(m, LocalDate.now(clock), sel?.takeIf { YearMonth.from(it) == m }, occ, occ.sumOf { it.bill.amountPaise ?: 0 })
    }.stateIn(viewModelScope, WhileSubscribed, CalendarState(month.value, LocalDate.now(clock)))

    fun setMonth(m: YearMonth) { month.value = m; selected.value = null }
    fun select(day: LocalDate) { selected.update { if (it == day) null else day } }
}

// ---------------------------------------------------------------- history

data class HistoryState(
    val month: YearMonth = YearMonth.of(2000, 1),
    val payments: List<Payment> = emptyList(),
    val byKind: List<Pair<BillKind, Long>> = emptyList(),
    val canGoNext: Boolean = false,
) {
    val total: Long get() = payments.sumOf { it.amountPaise }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(private val repo: BillRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<HistoryState> = month.flatMapLatest { m ->
        repo.observePayments(m.atDay(1), m.atEndOfMonth()).map { pays ->
            HistoryState(
                m, pays,
                pays.groupBy { it.kind }.map { (k, l) -> k to l.sumOf { it.amountPaise } }.sortedByDescending { it.second },
                canGoNext = m < YearMonth.now(clock),
            )
        }
    }.stateIn(viewModelScope, WhileSubscribed, HistoryState(month.value))

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
    fun deletePayment(id: Long) = viewModelScope.launch { repo.deletePayment(id) }
}

// ---------------------------------------------------------------- bill detail

data class DetailState(val loading: Boolean = true, val bill: Bill? = null, val payments: List<Payment> = emptyList(), val today: LocalDate = LocalDate.MIN)

class BillDetailViewModel(private val repo: BillRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<DetailState> = combine(repo.observeBill(id), repo.observePaymentsFor(id)) { b, p ->
        DetailState(false, b, p, LocalDate.now(clock))
    }.stateIn(viewModelScope, WhileSubscribed, DetailState())

    suspend fun pay(amountInput: String, paidOn: LocalDate, note: String): Boolean {
        val bill = repo.get(id) ?: return false
        return payBill(repo, bill, amountInput, paidOn, LocalDate.now(clock), note)
    }

    /** Moves to the next due date without a payment (e.g. bill waived or paid elsewhere). */
    fun skip() = viewModelScope.launch {
        val bill = repo.get(id)?.takeIf { it.active } ?: return@launch
        repo.settle(Schedule.settle(bill), null)
    }

    fun deletePayment(paymentId: Long) = viewModelScope.launch { repo.deletePayment(paymentId) }
}

// ---------------------------------------------------------------- add / edit

enum class EditError { AMOUNT, INSTALLMENTS }

data class EditState(
    val loading: Boolean = true,
    val isEdit: Boolean = false,
    val name: String = "",
    val kind: BillKind = BillKind.ELECTRICITY,
    val amount: String = "",
    val dueDate: LocalDate = LocalDate.MIN,
    val repeat: Repeat = Repeat.MONTHLY,
    val remindDays: Int = 3,
    val autopay: Boolean = false,
    val installments: String = "",
    val note: String = "",
    val error: EditError? = null,
    val saved: Boolean = false,
    val deleted: Boolean = false,
)

/** [labelOf] gives the default name for a kind ("Electricity") when the user leaves the name empty. */
class BillEditViewModel(
    private val repo: BillRepository,
    private val clock: Clock,
    private val id: Long,
    initialKind: BillKind?,
    private val labelOf: (BillKind) -> String,
) : ViewModel() {
    private val _state = MutableStateFlow(EditState(dueDate = LocalDate.now(clock), kind = initialKind ?: BillKind.ELECTRICITY, repeat = defaultRepeat(initialKind ?: BillKind.ELECTRICITY)))
    val state: StateFlow<EditState> = _state.asStateFlow()
    private var original: Bill? = null

    init {
        viewModelScope.launch {
            val b = if (id > 0) repo.get(id) else null
            original = b
            _state.update {
                if (b == null) it.copy(loading = false)
                else it.copy(
                    loading = false, isEdit = true, name = b.name, kind = b.kind,
                    amount = b.amountPaise?.let(Money::toEditable).orEmpty(), dueDate = b.dueDate, repeat = b.repeat,
                    remindDays = b.remindDaysBefore, autopay = b.autopay, installments = b.installmentsLeft?.toString().orEmpty(), note = b.note,
                )
            }
        }
    }

    fun setName(v: String) = _state.update { it.copy(name = v.take(Validation.NAME_MAX)) }
    fun setKind(k: BillKind) = _state.update { it.copy(kind = k, repeat = if (it.isEdit) it.repeat else defaultRepeat(k)) }
    fun setAmount(v: String) = _state.update { it.copy(amount = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(13), error = null) }
    fun setDueDate(d: LocalDate) = _state.update { it.copy(dueDate = d) }
    fun setRepeat(r: Repeat) = _state.update { it.copy(repeat = r) }
    fun setRemindDays(d: Int) = _state.update { it.copy(remindDays = d) }
    fun setAutopay(v: Boolean) = _state.update { it.copy(autopay = v) }
    fun setInstallments(v: String) = _state.update { it.copy(installments = v.filter { c -> c.isDigit() }.take(3), error = null) }
    fun setNote(v: String) = _state.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _state.value
        val amount = if (s.amount.isBlank()) null else Money.parseToPaise(s.amount) ?: run { _state.update { it.copy(error = EditError.AMOUNT) }; return@launch }
        val installments = if (s.installments.isBlank() || s.repeat == Repeat.ONCE) null
            else s.installments.toIntOrNull()?.takeIf { it in 1..Validation.INSTALLMENTS_MAX } ?: run { _state.update { it.copy(error = EditError.INSTALLMENTS) }; return@launch }
        val o = original
        val bill = Bill(
            id = o?.id ?: 0,
            name = Validation.cleanText(s.name, Validation.NAME_MAX).ifEmpty { labelOf(s.kind) },
            kind = s.kind, amountPaise = amount, dueDate = s.dueDate, repeat = s.repeat,
            anchorDay = if (o != null && o.dueDate == s.dueDate) o.anchorDay else s.dueDate.dayOfMonth,
            remindDaysBefore = s.remindDays, autopay = s.autopay, installmentsLeft = installments,
            note = Validation.cleanText(s.note, Validation.NOTE_MAX), active = true,
        )
        repo.save(bill)
        _state.update { it.copy(saved = true) }
    }

    fun delete() = viewModelScope.launch {
        if (id > 0) repo.delete(id)
        _state.update { it.copy(deleted = true) }
    }

    companion object {
        fun defaultRepeat(k: BillKind): Repeat = when (k) {
            BillKind.INSURANCE -> Repeat.YEARLY
            BillKind.FEES -> Repeat.QUARTERLY
            BillKind.OTHER -> Repeat.ONCE
            else -> Repeat.MONTHLY
        }
    }
}

// ---------------------------------------------------------------- settings

sealed interface SettingsEvent {
    data class Exported(val count: Int) : SettingsEvent
    data class Imported(val bills: Int, val payments: Int, val skipped: Int) : SettingsEvent
    data object ImportFailed : SettingsEvent
    data class Reminded(val count: Int) : SettingsEvent
    data object NotificationsBlocked : SettingsEvent
}

data class SettingsState(val prefs: Prefs = Prefs(), val billCount: Int = 0, val event: SettingsEvent? = null)

class SettingsViewModel(
    private val repo: BillRepository,
    private val prefs: PreferenceStore,
    private val reminders: ReminderControl,
) : ViewModel() {
    private val event = MutableStateFlow<SettingsEvent?>(null)

    val state: StateFlow<SettingsState> = combine(prefs.prefs, repo.observeBillCount(), event) { p, c, e ->
        SettingsState(p, c, e)
    }.stateIn(viewModelScope, WhileSubscribed, SettingsState())

    fun consumeEvent() { event.value = null }

    fun setReminders(on: Boolean, hour: Int) = viewModelScope.launch {
        prefs.setReminders(on, hour)
        reminders.schedule(on, hour, replace = true)
    }

    /** Shows the reminder notification right away, so the user can see what it looks like. */
    fun remindNow() = viewModelScope.launch {
        if (!reminders.canNotify()) { event.value = SettingsEvent.NotificationsBlocked; return@launch }
        event.value = SettingsEvent.Reminded(reminders.remindNow(force = true))
    }

    suspend fun exportCsv(): String {
        val (bills, payments) = repo.snapshot()
        event.value = SettingsEvent.Exported(bills.size)
        return Csv.write(bills, payments)
    }

    /** Replaces everything with the backup. */
    fun importCsv(text: String) = viewModelScope.launch {
        val parsed = runCatching { Csv.parse(text) }.getOrNull()
        if (parsed == null) { event.value = SettingsEvent.ImportFailed; return@launch }
        repo.replaceAll(parsed.bills, parsed.payments)
        event.value = SettingsEvent.Imported(parsed.bills.size, parsed.payments.size, parsed.skippedLines)
    }
}
