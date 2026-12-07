package com.mayank.tiffinbook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.tiffinbook.data.TiffinRepository
import com.mayank.tiffinbook.data.prefs.PreferenceStore
import com.mayank.tiffinbook.domain.Bills
import com.mayank.tiffinbook.domain.Customer
import com.mayank.tiffinbook.domain.CustomerCard
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.domain.MealEntry
import com.mayank.tiffinbook.domain.Money
import com.mayank.tiffinbook.domain.MonthBill
import com.mayank.tiffinbook.domain.PayMode
import com.mayank.tiffinbook.domain.Payment
import com.mayank.tiffinbook.domain.Plan
import com.mayank.tiffinbook.domain.Rate
import com.mayank.tiffinbook.domain.Validation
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

data class All(val c: List<Customer>, val r: List<Rate>, val m: List<MealEntry>, val p: List<Payment>)

private fun TiffinRepository.all() = combine(customers, rates, meals, payments) { c, r, m, p -> All(c, r, m, p) }

// ---------------------------------------------------------------- kitchen (home)

data class KitchenRow(val customer: Customer, val counts: Map<Meal, Int>, val usual: Map<Meal, Int>, val changed: Set<Meal>)

data class KitchenState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val date: LocalDate = LocalDate.MIN, val query: String = "",
    val rows: List<KitchenRow> = emptyList(), val kitchen: Map<Meal, Int> = emptyMap(), val skippedToday: Int = 0,
    val hasCustomers: Boolean = false, val remindersOn: Boolean = true,
)

class KitchenViewModel(private val repo: TiffinRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val date = MutableStateFlow(LocalDate.now(clock))
    private val query = MutableStateFlow("")

    val state: StateFlow<KitchenState> = combine(repo.all(), prefs.prefs, date, query) { a, pr, day, q ->
        val today = LocalDate.now(clock)
        val changes = a.m.filter { it.date == day }.groupBy { it.customerId }
        val active = a.c.filter { it.activeOn(day) }
        val rows = active.map { c ->
            val ch = changes[c.id].orEmpty().associate { it.meal to it.count }
            val usual = Meal.entries.associateWith { Bills.usual(c, day, it) }
            KitchenRow(c, Meal.entries.associateWith { ch[it] ?: usual[it] ?: 0 }, usual, ch.keys)
        }.filter { r -> r.usual.values.any { it > 0 } || r.counts.values.any { it > 0 } }
        val needle = q.trim().lowercase()
        val shown = rows.filter { needle.isEmpty() || it.customer.name.lowercase().contains(needle) || it.customer.note.lowercase().contains(needle) }
        val skipped = rows.sumOf { r -> Meal.entries.sumOf { m -> ((r.usual[m] ?: 0) - (r.counts[m] ?: 0)).coerceAtLeast(0) } }
        KitchenState(false, today, day, q, shown, Bills.kitchen(a.c, a.m, day), skipped, a.c.isNotEmpty(), pr.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, KitchenState())

    fun setDate(d: LocalDate) { date.value = d }
    fun setQuery(v: String) { query.value = v.take(40) }

    /** Sets a meal's count for the shown day; the usual count removes the change. */
    fun setCount(row: KitchenRow, meal: Meal, count: Int) = viewModelScope.launch {
        val n = count.coerceIn(0, Customer.MAX_TIFFINS)
        repo.setMeal(row.customer.id, date.value, meal, if (n == (row.usual[meal] ?: 0)) null else n)
    }
}

// ---------------------------------------------------------------- dues

data class DueRow(val card: CustomerCard, val bill: MonthBill)

data class DuesState(
    val loading: Boolean = true, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val rows: List<DueRow> = emptyList(), val toCollect: Long = 0, val owing: Int = 0, val received: Long = 0, val tiffins: Int = 0,
) {
    val billed: Long get() = rows.sumOf { it.bill.amountPaise }
}

class DuesViewModel(repo: TiffinRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<DuesState> = combine(repo.all(), month) { a, m ->
        val today = LocalDate.now(clock)
        val cards = Bills.cards(a.c, a.r, a.m, a.p, today)
        val rows = cards.filter { it.customer.start <= minOf(m.atEndOfMonth(), today) && (it.customer.end ?: today) >= m.atDay(1) }
            .map { DueRow(it, Bills.month(it.customer, a.r.filter { r -> r.customerId == it.customer.id }, a.m, m, today)) }
            .sortedByDescending { it.card.balance }
        val owing = cards.filter { it.balance > 0 }
        DuesState(false, m, m < YearMonth.now(clock), rows, owing.sumOf { it.balance }, owing.size,
            a.p.filter { YearMonth.from(it.date) == m }.sumOf { it.amountPaise }, rows.sumOf { it.bill.tiffins })
    }.stateIn(viewModelScope, WhileSubscribed, DuesState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
}

// ---------------------------------------------------------------- one customer

data class CustomerState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val card: CustomerCard? = null, val bill: MonthBill? = null,
    val counts: Map<LocalDate, Map<Meal, Int>> = emptyMap(), val changed: Set<LocalDate> = emptySet(), val payments: List<Payment> = emptyList(), val paidInMonth: Long = 0,
)

class CustomerViewModel(private val repo: TiffinRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<CustomerState> = combine(repo.all(), month) { a, m ->
        val today = LocalDate.now(clock)
        val c = a.c.firstOrNull { it.id == id } ?: return@combine CustomerState(false, today, m)
        val rates = a.r.filter { it.customerId == id }
        val mine = a.m.filter { it.customerId == id }
        val changes = Bills.changesOf(mine, id)
        val counts = (1..m.lengthOfMonth()).map { m.atDay(it) }.filter { it <= today }
            .associateWith { d -> Meal.entries.associateWith { Bills.countOn(c, d, it, changes) } }
        val pays = a.p.filter { it.customerId == id }
        CustomerState(
            false, today, m, m < YearMonth.now(clock), Bills.cards(listOf(c), rates, mine, pays, today).first(), Bills.month(c, rates, mine, m, today),
            counts, mine.map { it.date }.filter { YearMonth.from(it) == m }.toSet(), pays, pays.filter { YearMonth.from(it.date) == m }.sumOf { it.amountPaise },
        )
    }.stateIn(viewModelScope, WhileSubscribed, CustomerState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }

    /** Counts for one day; a meal at its usual count drops the change. */
    fun setDay(date: LocalDate, counts: Map<Meal, Int>) = viewModelScope.launch {
        val c = repo.customer(id) ?: return@launch
        counts.forEach { (m, n) -> repo.setMeal(id, date, m, if (n == Bills.usual(c, date, m)) null else n.coerceIn(0, Customer.MAX_TIFFINS)) }
    }

    fun savePayment(existing: Payment?, amount: String, date: LocalDate, mode: PayMode, note: String): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.savePayment(Payment(existing?.id ?: 0, id, date, a, mode, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deletePayment(p: Payment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun deleteCustomer() = viewModelScope.launch { repo.deleteCustomer(id) }

    fun setStopped(stop: Boolean) = viewModelScope.launch {
        val c = repo.customer(id) ?: return@launch
        repo.updateCustomer(c.copy(end = if (stop) LocalDate.now(clock) else null), null)
    }
}

// ---------------------------------------------------------------- add / edit customer

data class CustomerEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val phone: String = "", val note: String = "",
    val meals: Int = 1 shl Meal.LUNCH.bit, val tiffins: Int = 1, val plan: Plan = Plan.PER_TIFFIN,
    val rate: String = "", val oldRate: Long = 0, val rateFrom: LocalDate = LocalDate.MIN,
    val days: Int = Customer.ALL_DAYS, val deductSkips: Boolean = true, val start: LocalDate = LocalDate.MIN, val end: LocalDate? = null,
    val nameError: Boolean = false, val rateError: Boolean = false, val phoneError: Boolean = false, val mealsError: Boolean = false, val daysError: Boolean = false,
    val savedId: Long? = null,
) {
    val rateChanged: Boolean get() = isEdit && Money.parseToPaise(rate)?.let { it != oldRate } == true
}

class CustomerEditViewModel(private val repo: TiffinRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(CustomerEditState(start = today, rateFrom = YearMonth.from(today).atDay(1)))
    val state: StateFlow<CustomerEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val c = if (id > 0) repo.customer(id) else null
            if (c == null) { _s.update { it.copy(loading = false) }; return@launch }
            val rate = Bills.rateOn(repo.ratesOf(id), today)
            _s.update {
                it.copy(loading = false, isEdit = true, name = c.name, phone = c.phone, note = c.note, meals = c.meals, tiffins = c.tiffins, plan = c.plan,
                    rate = Money.toEditable(rate), oldRate = rate, days = c.days, deductSkips = c.deductSkips, start = c.start, end = c.end)
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }
    fun toggleMeal(m: Meal) = _s.update { it.copy(meals = it.meals xor (1 shl m.bit), mealsError = false) }
    fun setTiffins(n: Int) = _s.update { it.copy(tiffins = n.coerceIn(1, Customer.MAX_TIFFINS)) }
    fun setPlan(p: Plan) = _s.update { it.copy(plan = p) }
    fun setRate(v: String) = _s.update { it.copy(rate = v, rateError = false) }
    fun setRateFrom(d: LocalDate) = _s.update { it.copy(rateFrom = d) }
    fun toggleDay(bit: Int) = _s.update { it.copy(days = it.days xor (1 shl bit), daysError = false) }
    fun setDeduct(v: Boolean) = _s.update { it.copy(deductSkips = v) }
    fun setStart(d: LocalDate) = _s.update { it.copy(start = d) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val rate = Money.parseToPaise(s.rate)
        val phone = Validation.cleanPhone(s.phone)
        if (name.isEmpty() || rate == null || !Validation.phoneOk(phone) || s.meals == 0 || s.days == 0) {
            _s.update { it.copy(nameError = name.isEmpty(), rateError = rate == null, phoneError = !Validation.phoneOk(phone), mealsError = s.meals == 0, daysError = s.days == 0) }
            return@launch
        }
        val c = Customer(if (id > 0) id else 0, name, phone, Validation.cleanText(s.note, Validation.NOTE_MAX), s.meals, s.tiffins, s.plan, s.days,
            s.plan == Plan.MONTHLY && s.deductSkips, s.start, s.end)
        val saved = if (id > 0) {
            repo.updateCustomer(c, if (rate != s.oldRate) Rate(0, id, maxOf(s.rateFrom, s.start), rate) else null); id
        } else repo.addCustomer(c, rate)
        _s.update { it.copy(savedId = saved) }
    }
}
