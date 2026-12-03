package com.mayank.orderbook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.orderbook.data.OrderRepository
import com.mayank.orderbook.data.prefs.PreferenceStore
import com.mayank.orderbook.domain.Money
import com.mayank.orderbook.domain.Order
import com.mayank.orderbook.domain.OrderCard
import com.mayank.orderbook.domain.Orders
import com.mayank.orderbook.domain.PayMode
import com.mayank.orderbook.domain.Payment
import com.mayank.orderbook.domain.Status
import com.mayank.orderbook.domain.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

// ---------------------------------------------------------------- orders (home)

enum class OrderFilter { ACTIVE, DONE, CANCELLED }

data class OrdersState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val query: String = "", val filter: OrderFilter = OrderFilter.ACTIVE,
    val late: List<OrderCard> = emptyList(), val todays: List<OrderCard> = emptyList(), val tomorrows: List<OrderCard> = emptyList(),
    val later: List<OrderCard> = emptyList(), val closed: List<OrderCard> = emptyList(),
    val openCount: Int = 0, val doneCount: Int = 0, val cancelledCount: Int = 0, val hasOrders: Boolean = false, val remindersOn: Boolean = true,
)

class OrdersViewModel(repo: OrderRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(OrderFilter.ACTIVE)

    val state: StateFlow<OrdersState> = combine(repo.orders, repo.payments, prefs.prefs, query, filter) { o, p, pr, q, f ->
        val today = LocalDate.now(clock)
        val needle = q.trim().lowercase()
        val all = Orders.cards(o, p)
        val cards = all.filter {
            needle.isEmpty() || it.order.customer.lowercase().contains(needle) || it.order.title.lowercase().contains(needle) ||
                (needle.count(Char::isDigit) >= 3 && it.order.phone.contains(needle.filter(Char::isDigit)))
        }
        val closed = when (f) {
            OrderFilter.ACTIVE -> emptyList()
            OrderFilter.DONE -> cards.filter { it.order.status == Status.DELIVERED }.sortedByDescending { it.order.due }
            OrderFilter.CANCELLED -> cards.filter { it.order.status == Status.CANCELLED }.sortedByDescending { it.order.due }
        }
        OrdersState(
            false, today, q, f, Orders.late(cards, today), Orders.on(cards, today), Orders.on(cards, today.plusDays(1)), Orders.after(cards, today.plusDays(1)), closed,
            all.count { it.order.status.open }, all.count { it.order.status == Status.DELIVERED }, all.count { it.order.status == Status.CANCELLED },
            o.isNotEmpty(), pr.remindersOn,
        )
    }.stateIn(viewModelScope, WhileSubscribed, OrdersState())

    fun setQuery(v: String) { query.value = v.take(40) }
    fun setFilter(f: OrderFilter) { filter.value = f }
}

// ---------------------------------------------------------------- one order

data class OrderState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val card: OrderCard? = null, val payments: List<Payment> = emptyList())

class OrderViewModel(private val repo: OrderRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<OrderState> = combine(repo.orders, repo.payments) { o, p ->
        val mine = p.filter { it.orderId == id }
        OrderState(false, LocalDate.now(clock), o.firstOrNull { it.id == id }?.let { OrderCard(it, mine.sumOf { x -> x.amountPaise }) }, mine)
    }.stateIn(viewModelScope, WhileSubscribed, OrderState())

    fun setStatus(s: Status) = viewModelScope.launch { repo.setStatus(id, s) }

    /** False if the amount is not valid. */
    fun savePayment(existing: Payment?, amount: String, date: LocalDate, mode: PayMode, note: String): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.savePayment(Payment(existing?.id ?: 0, id, date, a, mode, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deletePayment(p: Payment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun deleteOrder() = viewModelScope.launch { repo.deleteOrder(id) }
}

// ---------------------------------------------------------------- order edit (also "repeat order")

data class Customer(val name: String, val phone: String)

data class OrderEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val customer: String = "", val phone: String = "", val title: String = "", val details: String = "", val amount: String = "",
    val advance: String = "", val advanceMode: PayMode = PayMode.CASH,
    val due: LocalDate = LocalDate.MIN, val time: LocalTime? = null, val status: Status = Status.NEW, val created: LocalDate = LocalDate.MIN,
    val customers: List<Customer> = emptyList(),
    val customerError: Boolean = false, val titleError: Boolean = false, val phoneError: Boolean = false, val amountError: Boolean = false, val advanceError: Boolean = false,
    val savedId: Long? = null,
) {
    /** Earlier customers whose name starts with what is typed (for one-tap fill). */
    val matches: List<Customer> get() = customer.trim().lowercase().let { q ->
        if (q.isEmpty()) emptyList() else customers.filter { it.name.lowercase().startsWith(q) && !(it.name.equals(customer.trim(), true) && it.phone == phone) }.take(4)
    }
}

/** [id] > 0 edits; [copyOf] > 0 starts a new order from an old one (same customer and item, due tomorrow). */
class OrderEditViewModel(private val repo: OrderRepository, private val clock: Clock, private val id: Long, private val copyOf: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(OrderEditState(due = today.plusDays(1), created = today))
    val state: StateFlow<OrderEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val customers = repo.snapshot().first.sortedByDescending { it.created }.map { Customer(it.customer, it.phone) }.distinctBy { it.name.lowercase() + it.phone }
            val o = (if (id > 0) id else copyOf).takeIf { it > 0 }?.let { repo.order(it) }
            _s.update {
                if (o == null) it.copy(loading = false, customers = customers)
                else it.copy(loading = false, isEdit = id > 0, customer = o.customer, phone = o.phone, title = o.title, details = o.details,
                    amount = if (o.amountPaise > 0) Money.toEditable(o.amountPaise) else "", due = if (id > 0) o.due else today.plusDays(1), time = o.time,
                    status = if (id > 0) o.status else Status.NEW, created = if (id > 0) o.created else today, customers = customers)
            }
        }
    }

    fun setCustomer(v: String) = _s.update { it.copy(customer = v.take(Validation.NAME_MAX), customerError = false) }
    fun pick(c: Customer) = _s.update { it.copy(customer = c.name, phone = c.phone, customerError = false, phoneError = false) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setTitle(v: String) = _s.update { it.copy(title = v.take(Validation.TITLE_MAX), titleError = false) }
    fun setDetails(v: String) = _s.update { it.copy(details = v.take(Validation.DETAILS_MAX)) }
    fun setAmount(v: String) = _s.update { it.copy(amount = v, amountError = false) }
    fun setAdvance(v: String) = _s.update { it.copy(advance = v, advanceError = false) }
    fun setAdvanceMode(m: PayMode) = _s.update { it.copy(advanceMode = m) }
    fun setDue(d: LocalDate) = _s.update { it.copy(due = d) }
    fun setTime(t: LocalTime?) = _s.update { it.copy(time = t) }
    fun setStatus(st: Status) = _s.update { it.copy(status = st) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val customer = Validation.cleanText(s.customer, Validation.NAME_MAX)
        val title = Validation.cleanText(s.title, Validation.TITLE_MAX)
        val phone = Validation.cleanPhone(s.phone)
        val amount = if (s.amount.isBlank()) 0L else Money.parseToPaise(s.amount)
        val advance = if (s.isEdit || s.advance.isBlank()) 0L else Money.parseToPaise(s.advance)
        if (customer.isEmpty() || title.isEmpty() || !Validation.phoneOk(phone) || amount == null || advance == null) {
            _s.update { it.copy(customerError = customer.isEmpty(), titleError = title.isEmpty(), phoneError = !Validation.phoneOk(phone),
                amountError = amount == null, advanceError = advance == null) }
            return@launch
        }
        val o = Order(if (id > 0) id else 0, customer, phone, title, Validation.cleanMultiline(s.details, Validation.DETAILS_MAX), amount, s.due, s.time, s.status, s.created)
        val saved = if (id > 0) repo.saveOrder(o)
            else repo.addOrder(o, if (advance > 0) Payment(0, 0, LocalDate.now(clock), advance, s.advanceMode, "") else null)
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- money

data class MoneyState(
    val loading: Boolean = true, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val dues: List<OrderCard> = emptyList(), val received: Long = 0, val receivedByMode: Map<PayMode, Long> = emptyMap(),
    val delivered: Int = 0, val deliveredValue: Long = 0, val booked: Int = 0, val bookedValue: Long = 0,
) {
    val pending: Long get() = dues.sumOf { it.balance }
}

class MoneyViewModel(repo: OrderRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<MoneyState> = combine(repo.orders, repo.payments, month) { o, p, m ->
        val cards = Orders.cards(o, p)
        val mp = p.filter { YearMonth.from(it.date) == m }
        val delivered = o.filter { it.status == Status.DELIVERED && YearMonth.from(it.due) == m }
        val booked = o.filter { it.status != Status.CANCELLED && YearMonth.from(it.created) == m }
        MoneyState(false, m, m < YearMonth.now(clock), Orders.dues(cards), mp.sumOf { it.amountPaise },
            mp.groupBy { it.mode }.mapValues { (_, l) -> l.sumOf { it.amountPaise } },
            delivered.size, delivered.sumOf { it.amountPaise }, booked.size, booked.sumOf { it.amountPaise })
    }.stateIn(viewModelScope, WhileSubscribed, MoneyState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
}
