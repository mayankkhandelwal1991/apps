package com.mayank.kiraayabook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.kiraayabook.data.RentRepository
import com.mayank.kiraayabook.data.prefs.PreferenceStore
import com.mayank.kiraayabook.domain.Account
import com.mayank.kiraayabook.domain.Charge
import com.mayank.kiraayabook.domain.ChargeKind
import com.mayank.kiraayabook.domain.Money
import com.mayank.kiraayabook.domain.PayMode
import com.mayank.kiraayabook.domain.Payment
import com.mayank.kiraayabook.domain.Rent
import com.mayank.kiraayabook.domain.RentStatus
import com.mayank.kiraayabook.domain.Tenant
import com.mayank.kiraayabook.domain.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

// ---------------------------------------------------------------- home: tenants

data class HomeState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val late: List<Account> = emptyList(),
    val due: List<Account> = emptyList(),
    val clear: List<Account> = emptyList(),
    val movedOut: List<Account> = emptyList(),
    val collectedThisMonth: Long = 0,
    val remindersOn: Boolean = true,
) {
    val toCollect: Long get() = (late + due + movedOut).sumOf { it.balance.coerceAtLeast(0) }
    val empty: Boolean get() = late.isEmpty() && due.isEmpty() && clear.isEmpty() && movedOut.isEmpty()
}

class HomeViewModel(private val repo: RentRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    init { viewModelScope.launch { repo.accrueRent(LocalDate.now(clock)) } }

    val state: StateFlow<HomeState> = combine(repo.tenants, repo.charges, repo.payments, prefs.prefs) { t, c, p, pr ->
        val today = LocalDate.now(clock)
        val acc = t.map { Rent.account(it, c, p, today) }
        val active = acc.filter { it.tenant.active }
        HomeState(
            loading = false, today = today,
            late = active.filter { it.status == RentStatus.LATE }.sortedBy { it.unpaidSince },
            due = active.filter { it.status == RentStatus.DUE }.sortedBy { it.unpaidSince },
            clear = active.filter { it.status == RentStatus.CLEAR },
            movedOut = acc.filter { !it.tenant.active },
            collectedThisMonth = p.filter { YearMonth.from(it.date) == YearMonth.from(today) }.sumOf { it.amountPaise },
            remindersOn = pr.remindersOn,
        )
    }.stateIn(viewModelScope, WhileSubscribed, HomeState())
}

// ---------------------------------------------------------------- one tenant

/** A ledger line: a charge (+) or a payment (−). */
sealed interface Entry {
    val date: LocalDate
    data class Due(val charge: Charge) : Entry { override val date get() = charge.date }
    data class Paid(val payment: Payment) : Entry { override val date get() = payment.date }
}

data class TenantState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val account: Account? = null,
    val entries: List<Entry> = emptyList(),
)

class TenantViewModel(private val repo: RentRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    init { viewModelScope.launch { repo.accrueRent(LocalDate.now(clock)) } }

    val state: StateFlow<TenantState> = combine(repo.tenants, repo.charges, repo.payments) { t, c, p ->
        val today = LocalDate.now(clock)
        val tenant = t.firstOrNull { it.id == id }
        val entries = (c.filter { it.tenantId == id }.map { Entry.Due(it) } + p.filter { it.tenantId == id }.map { Entry.Paid(it) })
            .sortedWith(compareByDescending<Entry> { it.date }.thenBy { if (it is Entry.Paid) 0 else 1 })
        TenantState(false, today, tenant?.let { Rent.account(it, c, p, today) }, entries)
    }.stateIn(viewModelScope, WhileSubscribed, TenantState())

    /** Returns false when the amount is invalid or the date is in the future. */
    suspend fun savePayment(existing: Payment?, amountInput: String, date: LocalDate, mode: PayMode, note: String): Boolean {
        val amount = Money.parseToPaise(amountInput) ?: return false
        if (date > LocalDate.now(clock)) return false
        repo.savePayment(Payment(existing?.id ?: 0, id, date, amount, mode, Validation.cleanText(note, Validation.NOTE_MAX)))
        return true
    }

    suspend fun saveCharge(existing: Charge?, kind: ChargeKind, amountInput: String, date: LocalDate, note: String): Boolean {
        val amount = if (existing?.rentMonth != null && amountInput.trim().let { it == "0" || it.isEmpty() }) 0L
        else Money.parseToPaise(amountInput) ?: return false
        val k = if (existing?.rentMonth != null) ChargeKind.RENT else kind
        repo.saveCharge(Charge(existing?.id ?: 0, id, k, date, amount, Validation.cleanText(note, Validation.NOTE_MAX), existing?.rentMonth))
        return true
    }

    fun deletePayment(p: Payment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun deleteCharge(c: Charge) = viewModelScope.launch { repo.deleteCharge(c) }
    fun deleteTenant() = viewModelScope.launch { repo.deleteTenant(id) }
}

// ---------------------------------------------------------------- tenant edit

data class TenantEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val phone: String = "", val unit: String = "", val rent: String = "", val deposit: String = "",
    val dueDay: Int = 5, val start: LocalDate = LocalDate.MIN, val movedOut: Boolean = false, val end: LocalDate = LocalDate.MIN,
    val note: String = "",
    val nameError: Boolean = false, val phoneError: Boolean = false, val rentError: Boolean = false, val depositError: Boolean = false,
    val savedId: Long? = null,
)

class TenantEditViewModel(private val repo: RentRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(TenantEditState(start = today, end = today))
    val state: StateFlow<TenantEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val t = if (id > 0) repo.tenant(id) else null
            _s.update {
                if (t == null) it.copy(loading = false)
                else it.copy(
                    loading = false, isEdit = true, name = t.name, phone = t.phone, unit = t.unit, rent = Money.toEditable(t.rentPaise),
                    deposit = if (t.depositPaise > 0) Money.toEditable(t.depositPaise) else "", dueDay = t.dueDay, start = t.startDate,
                    movedOut = t.endDate != null, end = t.endDate ?: today, note = t.note,
                )
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(16), phoneError = false) }
    fun setUnit(v: String) = _s.update { it.copy(unit = v.take(Validation.UNIT_MAX)) }
    fun setRent(v: String) = _s.update { it.copy(rent = v, rentError = false) }
    fun setDeposit(v: String) = _s.update { it.copy(deposit = v, depositError = false) }
    fun setDueDay(d: Int) = _s.update { it.copy(dueDay = d.coerceIn(1, 28)) }
    fun setStart(d: LocalDate) = _s.update { it.copy(start = d) }
    fun setMovedOut(v: Boolean) = _s.update { it.copy(movedOut = v) }
    fun setEnd(d: LocalDate) = _s.update { it.copy(end = d) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val phone = Validation.cleanPhone(s.phone)
        val rent = Money.parseToPaise(s.rent)
        val deposit = if (s.deposit.isBlank()) 0L else Money.parseToPaise(s.deposit)
        if (name.isEmpty() || !Validation.phoneOk(phone) || rent == null || deposit == null) {
            _s.update { it.copy(nameError = name.isEmpty(), phoneError = !Validation.phoneOk(phone), rentError = rent == null, depositError = deposit == null) }
            return@launch
        }
        val end = if (s.movedOut) maxOf(s.end, s.start) else null
        val saved = repo.saveTenant(Tenant(if (id > 0) id else 0, name, phone, Validation.cleanText(s.unit, Validation.UNIT_MAX), rent, deposit, s.dueDay, s.start, end, Validation.cleanText(s.note, Validation.NOTE_MAX)))
        repo.accrueRent(today)
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- collections tab

data class CollectionsState(
    val month: YearMonth = YearMonth.of(2000, 1),
    val payments: List<Payment> = emptyList(),
    val tenants: Map<Long, Tenant> = emptyMap(),
    val expected: Long = 0,
    val byMode: List<Pair<PayMode, Long>> = emptyList(),
    val canGoNext: Boolean = false,
) {
    val collected: Long get() = payments.sumOf { it.amountPaise }
}

class CollectionsViewModel(repo: RentRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<CollectionsState> = combine(repo.payments, repo.charges, repo.tenants, month) { p, c, t, m ->
        val inMonth = p.filter { YearMonth.from(it.date) == m }
        CollectionsState(
            m, inMonth, t.associateBy { it.id },
            expected = c.filter { YearMonth.from(it.date) == m }.sumOf { it.amountPaise },
            byMode = inMonth.groupBy { it.mode }.map { (k, v) -> k to v.sumOf { it.amountPaise } }.sortedByDescending { it.second },
            canGoNext = m < YearMonth.now(clock),
        )
    }.stateIn(viewModelScope, WhileSubscribed, CollectionsState(month.value))

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
}
