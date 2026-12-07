package com.mayank.doodhhisaab.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.doodhhisaab.data.HisaabRepository
import com.mayank.doodhhisaab.data.prefs.PreferenceStore
import com.mayank.doodhhisaab.domain.Bills
import com.mayank.doodhhisaab.domain.Kind
import com.mayank.doodhhisaab.domain.Measure
import com.mayank.doodhhisaab.domain.Mode
import com.mayank.doodhhisaab.domain.Money
import com.mayank.doodhhisaab.domain.MonthBill
import com.mayank.doodhhisaab.domain.Payment
import com.mayank.doodhhisaab.domain.Qty
import com.mayank.doodhhisaab.domain.Rate
import com.mayank.doodhhisaab.domain.Service
import com.mayank.doodhhisaab.domain.ServiceCard
import com.mayank.doodhhisaab.domain.Validation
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

// ---------------------------------------------------------------- today (home)

data class DayRow(val service: Service, val qty: Int, val usual: Int, val changed: Boolean, val ratePaise: Long)

data class TodayState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val date: LocalDate = LocalDate.MIN,
    val rows: List<DayRow> = emptyList(), val monthSoFar: Long = 0, val balance: Long = 0, val hasServices: Boolean = false, val remindersOn: Boolean = true,
)

class TodayViewModel(private val repo: HisaabRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val date = MutableStateFlow(LocalDate.now(clock))

    val state: StateFlow<TodayState> = combine(combine(repo.services, repo.rates, repo.days, repo.payments) { s, r, d, p -> Quad(s, r, d, p) }, prefs.prefs, date) { q, pr, day ->
        val s = q.s; val r = q.r; val d = q.d; val p = q.p
        val today = LocalDate.now(clock)
        val changes = d.filter { it.date == day }.associate { it.serviceId to it.qtyMilli }
        val rows = s.filter { it.activeOn(day) }.map { sv ->
            val usual = if (sv.comesOn(day.dayOfWeek)) sv.usualMilli else 0
            val q = changes[sv.id] ?: usual
            DayRow(sv, q, usual, sv.id in changes, Bills.rateOn(r.filter { it.serviceId == sv.id }, day))
        }
        val month = YearMonth.from(today)
        val running = s.filter { it.start <= today }
        TodayState(
            false, today, day, rows,
            running.sumOf { Bills.month(it, r.filter { x -> x.serviceId == it.id }, d, month, today).amountPaise },
            Bills.cards(s, r, d, p, today).sumOf { it.balance.coerceAtLeast(0) }, s.isNotEmpty(), pr.remindersOn,
        )
    }.stateIn(viewModelScope, WhileSubscribed, TodayState())

    fun setDate(d: LocalDate) { if (d <= LocalDate.now(clock)) date.value = d }

    /** Sets the quantity for the shown day; the usual amount removes the change. */
    fun setQty(row: DayRow, qty: Int) = viewModelScope.launch {
        val q = qty.coerceIn(0, Validation.QTY_MAX)
        repo.setDay(row.service.id, date.value, if (q == row.usual) null else q)
    }
}

// ---------------------------------------------------------------- bills

data class BillRow(val card: ServiceCard, val bill: MonthBill)

data class BillsState(
    val loading: Boolean = true, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val rows: List<BillRow> = emptyList(), val balance: Long = 0,
) {
    val total: Long get() = rows.sumOf { it.bill.amountPaise }
}

class BillsViewModel(repo: HisaabRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<BillsState> = combine(combine(repo.services, repo.rates, repo.days, repo.payments) { s, r, d, p -> Quad(s, r, d, p) }, month) { q, m ->
        val today = LocalDate.now(clock)
        val cards = Bills.cards(q.s, q.r, q.d, q.p, today)
        // Services running at some point in the month (up to today).
        val rows = cards.filter { it.service.start <= minOf(m.atEndOfMonth(), today) && (it.service.end ?: today) >= m.atDay(1) }
            .map { BillRow(it, Bills.month(it.service, q.r.filter { r -> r.serviceId == it.service.id }, q.d, m, today)) }
        BillsState(false, m, m < YearMonth.now(clock), rows, cards.sumOf { it.balance.coerceAtLeast(0) })
    }.stateIn(viewModelScope, WhileSubscribed, BillsState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
}

data class Quad(val s: List<Service>, val r: List<Rate>, val d: List<com.mayank.doodhhisaab.domain.DayEntry>, val p: List<Payment>)

// ---------------------------------------------------------------- one service

data class ServiceState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val card: ServiceCard? = null, val bill: MonthBill? = null, val rates: List<Rate> = emptyList(),
    val qty: Map<LocalDate, Int> = emptyMap(), val changed: Set<LocalDate> = emptySet(), val payments: List<Payment> = emptyList(), val paidInMonth: Long = 0,
)

class ServiceViewModel(private val repo: HisaabRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<ServiceState> = combine(combine(repo.services, repo.rates, repo.days, repo.payments) { s, r, d, p -> Quad(s, r, d, p) }, month) { q, m ->
        val today = LocalDate.now(clock)
        val sv = q.s.firstOrNull { it.id == id } ?: return@combine ServiceState(false, today, m)
        val rates = q.r.filter { it.serviceId == id }
        val mine = q.d.filter { it.serviceId == id }
        val changes = mine.associate { it.date to it.qtyMilli }
        val qty = (1..m.lengthOfMonth()).map { m.atDay(it) }.filter { it <= today }.associateWith { Bills.qtyOn(sv, it, changes) }
        val pays = q.p.filter { it.serviceId == id }
        ServiceState(
            false, today, m, m < YearMonth.now(clock), Bills.cards(listOf(sv), rates, mine, pays, today).first(),
            Bills.month(sv, rates, mine, m, today), rates.sortedByDescending { it.from }, qty, changes.keys.filter { YearMonth.from(it) == m }.toSet(),
            pays, pays.filter { YearMonth.from(it.date) == m }.sumOf { it.amountPaise },
        )
    }.stateIn(viewModelScope, WhileSubscribed, ServiceState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }

    /** [qty] null = usual quantity. */
    fun setDay(date: LocalDate, qty: Int?) = viewModelScope.launch {
        if (date <= LocalDate.now(clock)) repo.setDay(id, date, qty?.coerceIn(0, Validation.QTY_MAX))
    }

    /** False if the amount or date is not valid. */
    fun savePayment(existing: Payment?, amount: String, date: LocalDate, note: String): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.savePayment(Payment(existing?.id ?: 0, id, date, a, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deletePayment(p: Payment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun deleteService() = viewModelScope.launch { repo.deleteService(id) }

    /** Stops the service from today (it stays in the bills), or starts it again. */
    fun setStopped(stop: Boolean) = viewModelScope.launch {
        val s = repo.service(id) ?: return@launch
        repo.updateService(s.copy(end = if (stop) LocalDate.now(clock) else null), null)
    }
}

// ---------------------------------------------------------------- add / edit service

data class ServiceEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val kind: Kind = Kind.MILK, val name: String = "", val mode: Mode = Kind.MILK.mode, val unit: Measure = Kind.MILK.unit,
    val usual: String = Qty.format(Kind.MILK.usual), val rate: String = "", val oldRate: Long = 0, val rateFrom: LocalDate = LocalDate.MIN,
    val days: Int = Service.ALL_DAYS, val deductAbsence: Boolean = false, val phone: String = "", val start: LocalDate = LocalDate.MIN, val end: LocalDate? = null,
    val nameError: Boolean = false, val usualError: Boolean = false, val rateError: Boolean = false, val phoneError: Boolean = false, val daysError: Boolean = false,
    val savedId: Long? = null,
) {
    /** True when the price was changed while editing: ask from which date. */
    val rateChanged: Boolean get() = isEdit && Money.parseToPaise(rate)?.let { it != oldRate } == true
}

class ServiceEditViewModel(private val repo: HisaabRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(ServiceEditState(start = today, rateFrom = YearMonth.from(today).atDay(1)))
    val state: StateFlow<ServiceEditState> = _s.asStateFlow()
    private var nameTouched = false

    init {
        viewModelScope.launch {
            val s = if (id > 0) repo.service(id) else null
            if (s == null) { _s.update { it.copy(loading = false) }; return@launch }
            val rate = Bills.rateOn(repo.ratesOf(id), today)
            nameTouched = true
            _s.update {
                it.copy(loading = false, isEdit = true, kind = s.kind, name = s.name, mode = s.mode, unit = s.unit, usual = Qty.format(s.usualMilli),
                    rate = Money.toEditable(rate), oldRate = rate, days = s.days, deductAbsence = s.deductAbsence, phone = s.phone, start = s.start, end = s.end)
            }
        }
    }

    /** Picking a kind fills in its usual mode, unit and quantity (and its name, until the user types one). */
    fun setKind(k: Kind, defaultName: String) = _s.update {
        it.copy(kind = k, mode = if (it.isEdit) it.mode else k.mode, unit = if (it.isEdit) it.unit else k.unit,
            usual = if (it.isEdit) it.usual else Qty.format(k.usual), name = if (nameTouched) it.name else defaultName, nameError = false,
            deductAbsence = if (it.isEdit) it.deductAbsence else false)
    }
    fun setName(v: String) { nameTouched = true; _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) } }
    fun setMode(m: Mode) = _s.update { it.copy(mode = m, unit = if (m == Mode.MONTHLY) Measure.VISIT else if (it.unit == Measure.VISIT) it.kind.unit.takeIf { u -> u != Measure.VISIT } ?: Measure.PIECE else it.unit) }
    fun setUnit(u: Measure) = _s.update { it.copy(unit = u) }
    fun setUsual(v: String) = _s.update { it.copy(usual = v.filter { c -> c.isDigit() || c == '.' }.take(7), usualError = false) }
    fun setRate(v: String) = _s.update { it.copy(rate = v, rateError = false) }
    fun setRateFrom(d: LocalDate) = _s.update { it.copy(rateFrom = d) }
    fun toggleDay(bit: Int) = _s.update { it.copy(days = it.days xor (1 shl bit), daysError = false) }
    fun setDeduct(v: Boolean) = _s.update { it.copy(deductAbsence = v) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setStart(d: LocalDate) = _s.update { it.copy(start = d) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val usual = if (s.mode == Mode.MONTHLY) 1000 else Qty.parse(s.usual)?.takeIf { it in 1..Validation.QTY_MAX }
        val rate = Money.parseToPaise(s.rate)
        val phone = Validation.cleanPhone(s.phone)
        if (name.isEmpty() || usual == null || rate == null || !Validation.phoneOk(phone) || s.days == 0) {
            _s.update { it.copy(nameError = name.isEmpty(), usualError = usual == null, rateError = rate == null, phoneError = !Validation.phoneOk(phone), daysError = s.days == 0) }
            return@launch
        }
        val sv = Service(if (id > 0) id else 0, name, s.kind, s.mode, if (s.mode == Mode.MONTHLY) Measure.VISIT else s.unit, usual, s.days,
            s.mode == Mode.MONTHLY && s.deductAbsence, phone, s.start, s.end)
        val saved = if (id > 0) {
            val from = maxOf(s.rateFrom, s.start)
            repo.updateService(sv, if (rate != s.oldRate) Rate(0, id, from, rate) else null)
            id
        } else repo.addService(sv, rate)
        _s.update { it.copy(savedId = saved) }
    }
}
