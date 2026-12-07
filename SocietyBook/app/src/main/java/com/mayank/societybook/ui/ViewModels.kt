package com.mayank.societybook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.societybook.data.SocietyRepository
import com.mayank.societybook.data.prefs.PreferenceStore
import com.mayank.societybook.domain.BillStatus
import com.mayank.societybook.domain.Bills
import com.mayank.societybook.domain.Category
import com.mayank.societybook.domain.Expense
import com.mayank.societybook.domain.Flat
import com.mayank.societybook.domain.FlatCard
import com.mayank.societybook.domain.Levy
import com.mayank.societybook.domain.MonthBill
import com.mayank.societybook.domain.Money
import com.mayank.societybook.domain.PayMode
import com.mayank.societybook.domain.Payment
import com.mayank.societybook.domain.Rate
import com.mayank.societybook.domain.Society
import com.mayank.societybook.domain.Validation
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

/** Saves the society's name and opening balance; shared by the setup and accounts screens. False if not valid. */
fun saveSocietyIn(vm: ViewModel, repo: SocietyRepository, name: String, opening: String, since: YearMonth): Boolean {
    val n = Validation.cleanText(name, Validation.NAME_MAX)
    val o = if (opening.isBlank()) 0L else Money.parseToPaise(opening)
    if (n.isEmpty() || o == null) return false
    vm.viewModelScope.launch { repo.saveSociety(Society(n, o, since)) }
    return true
}

// ---------------------------------------------------------------- collection (home)

enum class BillFilter { DUE, PAID, ALL }

data class BillRow(val card: FlatCard, val bill: MonthBill)

data class CollectionState(
    val loading: Boolean = true, val society: Society? = null, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val filter: BillFilter = BillFilter.DUE, val rows: List<BillRow> = emptyList(), val expected: Long = 0, val collected: Long = 0,
    val dueCount: Int = 0, val paidCount: Int = 0, val levies: List<Levy> = emptyList(), val hasFlats: Boolean = false, val remindersOn: Boolean = true,
) {
    val pending: Long get() = (expected - collected).coerceAtLeast(0)
}

class CollectionViewModel(private val repo: SocietyRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))
    private val filter = MutableStateFlow(BillFilter.DUE)

    val state: StateFlow<CollectionState> = combine(
        combine(repo.society, repo.flats, repo.rates) { s, f, r -> Triple(s, f, r) }, repo.levies, repo.payments, prefs.prefs, combine(month, filter) { m, f -> m to f },
    ) { (soc, f, r), l, p, pr, (m, fl) ->
        val now = YearMonth.now(clock)
        val cards = Bills.cards(f.sortedWith(Bills.flatOrder), r, l, p, maxOf(now, m))
        val inM = cards.filter { it.flat.billedIn(m) }.mapNotNull { c -> c.inMonth(m)?.let { BillRow(c, it) } }
        val rows = inM.filter { when (fl) { BillFilter.DUE -> it.bill.due > 0; BillFilter.PAID -> it.bill.status == BillStatus.PAID; BillFilter.ALL -> true } }
        CollectionState(false, soc, m, m < now.plusMonths(1), fl, rows, inM.sumOf { it.bill.charge }, inM.sumOf { minOf(it.bill.paid, it.bill.charge) },
            inM.count { it.bill.due > 0 }, inM.count { it.bill.status == BillStatus.PAID }, l.filter { it.month == m }, f.isNotEmpty(), pr.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, CollectionState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock).plusMonths(1)) month.value = m }
    fun setFilter(f: BillFilter) { filter.value = f }
    fun saveSociety(name: String, opening: String, since: YearMonth) = saveSocietyIn(this, repo, name, opening, since)
}

// ---------------------------------------------------------------- one flat

data class FlatState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val society: Society? = null, val card: FlatCard? = null, val payments: List<Payment> = emptyList())

class FlatViewModel(private val repo: SocietyRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<FlatState> = combine(combine(repo.society, repo.flats, repo.rates) { s, f, r -> Triple(s, f, r) }, repo.levies, repo.payments) { (s, f, r), l, p ->
        val today = LocalDate.now(clock)
        val me = f.firstOrNull { it.id == id } ?: return@combine FlatState(false, today)
        val pays = p.filter { it.flatId == id }
        FlatState(false, today, s, Bills.cards(listOf(me), r.filter { it.flatId == id }, l, pays, YearMonth.from(today)).first(), pays)
    }.stateIn(viewModelScope, WhileSubscribed, FlatState())

    /** False if the amount or date is not valid. */
    fun savePayment(existing: Payment?, month: YearMonth, amount: String, date: LocalDate, mode: PayMode, note: String): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.savePayment(Payment(existing?.id ?: 0, id, month, date, a, mode, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deletePayment(p: Payment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun delete() = viewModelScope.launch { repo.deleteFlat(id) }

    /** Stops billing after this month (flat merged, removed from the list…), or starts again. */
    fun setUntil(stop: Boolean) = viewModelScope.launch {
        val f = repo.flat(id) ?: return@launch
        repo.updateFlat(f.copy(until = if (stop) YearMonth.now(clock) else null), null)
    }
}

// ---------------------------------------------------------------- add / edit flat

data class FlatEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val number: String = "", val owner: String = "", val phone: String = "", val occupant: String = "", val note: String = "",
    val amount: String = "", val oldAmount: Long = 0, val since: YearMonth = YearMonth.of(2000, 1), val rateFrom: YearMonth = YearMonth.of(2000, 1),
    val numberError: Boolean = false, val amountError: Boolean = false, val phoneError: Boolean = false, val duplicate: Boolean = false,
    val savedId: Long? = null, val savedMany: Int = 0,
) {
    /** Several numbers ("A-101, A-102") add one flat each. */
    val many: List<String> get() = if (isEdit) listOf(number) else number.split(',', '\n').map { Validation.cleanText(it, Validation.NUMBER_MAX) }.filter(String::isNotEmpty).distinct()
    val rateChanged: Boolean get() = isEdit && (if (amount.isBlank()) 0L else Money.parseToPaise(amount))?.let { it != oldAmount } == true
}

class FlatEditViewModel(private val repo: SocietyRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val _s = MutableStateFlow(FlatEditState(since = YearMonth.now(clock), rateFrom = YearMonth.now(clock)))
    val state: StateFlow<FlatEditState> = _s.asStateFlow()
    private var existing: List<String> = emptyList()

    init {
        viewModelScope.launch {
            val all = repo.snapshot().flats
            existing = all.filter { it.id != id }.map { it.number.lowercase() }
            val f = if (id > 0) repo.flat(id) else null
            if (f == null) {
                // New flats usually pay what most flats pay.
                val common = repo.snapshot().rates.groupingBy { it.paise }.eachCount().maxByOrNull { it.value }?.key
                _s.update { it.copy(loading = false, amount = common?.takeIf { a -> a > 0 }?.let(Money::toEditable).orEmpty()) }
                return@launch
            }
            val r = Bills.rateFor(repo.ratesOf(id), YearMonth.now(clock))
            _s.update { it.copy(loading = false, isEdit = true, number = f.number, owner = f.owner, phone = f.phone, occupant = f.occupant, note = f.note,
                amount = if (r > 0) Money.toEditable(r) else "", oldAmount = r, since = f.since) }
        }
    }

    fun setNumber(v: String) = _s.update { it.copy(number = v.take(if (it.isEdit) Validation.NUMBER_MAX else 2000), numberError = false, duplicate = false) }
    fun setOwner(v: String) = _s.update { it.copy(owner = v.take(Validation.NAME_MAX)) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setOccupant(v: String) = _s.update { it.copy(occupant = v.take(Validation.NAME_MAX)) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }
    fun setAmount(v: String) = _s.update { it.copy(amount = v, amountError = false) }
    fun setSince(m: YearMonth) = _s.update { it.copy(since = m) }
    fun setRateFrom(m: YearMonth) = _s.update { it.copy(rateFrom = m) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val nums = s.many
        val amount = if (s.amount.isBlank()) 0L else Money.parseToPaise(s.amount)
        val phone = Validation.cleanPhone(s.phone)
        val dup = nums.any { it.lowercase() in existing }
        if (nums.isEmpty() || amount == null || !Validation.phoneOk(phone) || dup) {
            _s.update { it.copy(numberError = nums.isEmpty(), amountError = amount == null, phoneError = !Validation.phoneOk(phone), duplicate = dup) }
            return@launch
        }
        val owner = Validation.cleanText(s.owner, Validation.NAME_MAX); val occ = Validation.cleanText(s.occupant, Validation.NAME_MAX)
        val note = Validation.cleanText(s.note, Validation.NOTE_MAX)
        if (id > 0) {
            val old = repo.flat(id)
            repo.updateFlat(Flat(id, nums.first(), owner, phone, occ, s.since, old?.until, note),
                if (amount != s.oldAmount) Rate(0, id, maxOf(s.rateFrom, s.since), amount) else null)
            _s.update { it.copy(savedId = id) }
        } else if (nums.size == 1) {
            _s.update { it.copy(savedId = repo.addFlat(Flat(0, nums.first(), owner, phone, occ, s.since, null, note), amount)) }
        } else {
            nums.forEach { repo.addFlat(Flat(0, it, "", "", "", s.since), amount) }
            _s.update { it.copy(savedMany = nums.size) }
        }
    }
}

// ---------------------------------------------------------------- special charges

class LeviesViewModel(private val repo: SocietyRepository, private val clock: Clock) : ViewModel() {
    val levies: StateFlow<List<Levy>?> = repo.levies.stateIn(viewModelScope, WhileSubscribed, null)
    val thisMonth: YearMonth get() = YearMonth.now(clock)

    /** False if the name or amount is not valid. */
    fun save(existing: Levy?, name: String, month: YearMonth, amount: String): Boolean {
        val n = Validation.cleanText(name, Validation.NAME_MAX)
        val a = Money.parseToPaise(amount)?.takeIf { it > 0 }
        if (n.isEmpty() || a == null) return false
        viewModelScope.launch { repo.saveLevy(Levy(existing?.id ?: 0, n, month, a)) }
        return true
    }

    fun delete(l: Levy) = viewModelScope.launch { repo.deleteLevy(l.id) }
}

// ---------------------------------------------------------------- expenses

data class ExpensesState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val list: List<Expense> = emptyList(), val total: Long = 0, val byCategory: List<Pair<Category, Long>> = emptyList(), val payees: List<String> = emptyList(),
)

class ExpensesViewModel(private val repo: SocietyRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))
    val state: StateFlow<ExpensesState> = combine(repo.expenses, month) { e, m ->
        val inM = e.filter { YearMonth.from(it.date) == m }
        ExpensesState(false, LocalDate.now(clock), m, m < YearMonth.now(clock), inM, inM.sumOf { it.amountPaise },
            inM.groupBy { it.category }.map { (c, l) -> c to l.sumOf { it.amountPaise } }.sortedByDescending { it.second },
            e.map { it.paidTo }.filter(String::isNotBlank).groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }.take(6))
    }.stateIn(viewModelScope, WhileSubscribed, ExpensesState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }

    /** False if the amount or date is not valid. */
    fun save(existing: Expense?, date: LocalDate, cat: Category, amount: String, paidTo: String, mode: PayMode, note: String): Boolean {
        val a = Money.parseToPaise(amount)?.takeIf { it > 0 } ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch {
            repo.saveExpense(Expense(existing?.id ?: 0, date, cat, a, Validation.cleanText(paidTo, Validation.NAME_MAX), mode, Validation.cleanText(note, Validation.NOTE_MAX)))
        }
        return true
    }

    fun delete(e: Expense) = viewModelScope.launch { repo.deleteExpense(e.id) }
}

// ---------------------------------------------------------------- accounts

data class MonthLine(val month: YearMonth, val collected: Long, val spent: Long)

data class AccountsState(
    val loading: Boolean = true, val society: Society? = null, val balance: Long = 0, val collectedAll: Long = 0, val spentAll: Long = 0,
    val months: List<MonthLine> = emptyList(), val dues: Long = 0, val dueFlats: List<FlatCard> = emptyList(),
)

class AccountsViewModel(private val repo: SocietyRepository, private val clock: Clock) : ViewModel() {
    val state: StateFlow<AccountsState> = combine(combine(repo.society, repo.flats, repo.rates) { s, f, r -> Triple(s, f, r) }, repo.levies, repo.payments, repo.expenses) { (s, f, r), l, p, e ->
        val now = YearMonth.now(clock)
        val inn = p.sumOf { it.amountPaise }; val out = e.sumOf { it.amountPaise }
        val months = (0L..11L).map { now.minusMonths(it) }.map { m ->
            MonthLine(m, p.filter { YearMonth.from(it.date) == m }.sumOf { it.amountPaise }, e.filter { YearMonth.from(it.date) == m }.sumOf { it.amountPaise })
        }.filter { it.collected > 0 || it.spent > 0 || it.month == now }
        val cards = Bills.cards(f.sortedWith(Bills.flatOrder), r, l, p, now).filter { it.due > 0 }
        AccountsState(false, s, (s?.opening ?: 0) + inn - out, inn, out, months, cards.sumOf { it.due }, cards.sortedByDescending { it.due })
    }.stateIn(viewModelScope, WhileSubscribed, AccountsState())

    fun saveSociety(name: String, opening: String, since: YearMonth) = saveSocietyIn(this, repo, name, opening, since)
}
