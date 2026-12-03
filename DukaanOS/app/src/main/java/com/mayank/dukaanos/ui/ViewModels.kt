package com.mayank.dukaanos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.dukaanos.data.ShopDetails
import com.mayank.dukaanos.data.ShopInfo
import com.mayank.dukaanos.data.ShopRepository
import com.mayank.dukaanos.domain.Bill
import com.mayank.dukaanos.domain.BillItem
import com.mayank.dukaanos.domain.BillWithItems
import com.mayank.dukaanos.domain.Expense
import com.mayank.dukaanos.domain.ExpenseKind
import com.mayank.dukaanos.domain.Money
import com.mayank.dukaanos.domain.MoveKind
import com.mayank.dukaanos.domain.PayMode
import com.mayank.dukaanos.domain.Period
import com.mayank.dukaanos.domain.Product
import com.mayank.dukaanos.domain.Qty
import com.mayank.dukaanos.domain.QtyUnit
import com.mayank.dukaanos.domain.Reports
import com.mayank.dukaanos.domain.StockMove
import com.mayank.dukaanos.domain.Validation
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

// ---------------------------------------------------------------- new bill (home)

data class CartLine(val key: Long, val productId: Long?, val name: String, val unit: QtyUnit, val qtyMilli: Long, val pricePaise: Long, val costPaise: Long) {
    val amount: Long get() = Qty.amount(qtyMilli, pricePaise)
}

data class CheckoutForm(val customer: String = "", val phone: String = "", val discount: String = "", val mode: PayMode = PayMode.CASH,
                        val phoneError: Boolean = false, val discountError: Boolean = false)

data class SellState(
    val loading: Boolean = true,
    val query: String = "",
    val picks: List<Product> = emptyList(),
    val hasProducts: Boolean = false,
    val cart: List<CartLine> = emptyList(),
    val form: CheckoutForm = CheckoutForm(),
    val stock: Map<Long, Product> = emptyMap(),
    val today: Period? = null,
    val remindersOn: Boolean = true,
) {
    val subtotal: Long get() = cart.sumOf { it.amount }
    val discountPaise: Long get() = form.discount.takeIf { it.isNotBlank() }?.let(Money::parseToPaise) ?: 0
    val total: Long get() = (subtotal - discountPaise).coerceAtLeast(0)
    /** Lines asking for more than is in stock (selling is still allowed; stock goes negative). */
    fun short(l: CartLine): Boolean = l.productId?.let { stock[it] }?.let { it.trackStock && l.qtyMilli > it.stockMilli } ?: false
}

class SellViewModel(private val repo: ShopRepository, prefs: com.mayank.dukaanos.data.prefs.PreferenceStore, private val clock: Clock) : ViewModel() {
    private val query = MutableStateFlow("")
    private val cart = MutableStateFlow<List<CartLine>>(emptyList())
    private val form = MutableStateFlow(CheckoutForm())
    private var nextKey = 1L
    /** Id of the bill just saved, for opening it; reset by [consumeSaved]. */
    val saved = MutableStateFlow<Long?>(null)

    private val base = combine(repo.products, repo.bills, repo.expenses, prefs.prefs) { p, b, e, pr -> Quad(p, b, e, pr.remindersOn) }

    val state: StateFlow<SellState> = combine(base, query, cart, form) { (p, b, e, rem), q, c, f ->
        val today = LocalDate.now(clock)
        val active = p.filter { it.active }
        // popular first: how often each product was sold in the last 30 days
        val since = today.minusDays(30)
        val pop = b.filter { it.bill.date >= since }.flatMap { it.items }.mapNotNull { it.productId }.groupingBy { it }.eachCount()
        val needle = q.trim().lowercase()
        val picks = if (needle.isEmpty()) active.sortedWith(compareByDescending<Product> { pop[it.id] ?: 0 }.thenBy { it.name.lowercase() }).take(12)
            else active.filter { it.name.lowercase().contains(needle) }.sortedWith(compareBy({ !it.name.lowercase().startsWith(needle) }, { it.name.lowercase() })).take(20)
        SellState(false, q, picks, active.isNotEmpty(), c, f, p.associateBy { it.id }, Reports.day(b, e, today), rem)
    }.stateIn(viewModelScope, WhileSubscribed, SellState())

    fun setQuery(v: String) { query.value = v.take(40) }

    fun add(p: Product) {
        cart.update { l ->
            val i = l.indexOfFirst { it.productId == p.id }
            if (i >= 0) l.toMutableList().also { it[i] = it[i].copy(qtyMilli = (it[i].qtyMilli + Qty.ONE).coerceAtMost(Qty.MAX)) }
            else l + CartLine(nextKey++, p.id, p.name, p.unit, Qty.ONE, p.pricePaise, p.costPaise)
        }
        query.value = ""
    }

    /** An item that is not in the product list. False if the name, price or quantity is not valid. */
    fun addCustom(name: String, price: String, qty: String): Boolean {
        val n = Validation.cleanText(name, Validation.NAME_MAX); val pr = Money.parseToPaise(price); val q = Qty.parse(qty)
        if (n.isEmpty() || pr == null || q == null) return false
        cart.update { it + CartLine(nextKey++, null, n, QtyUnit.PCS, q, pr, 0) }
        return true
    }

    fun step(key: Long, up: Boolean) = cart.update { l ->
        l.mapNotNull { if (it.key != key) it else { val q = it.qtyMilli + if (up) Qty.ONE else -Qty.ONE; if (q <= 0) null else it.copy(qtyMilli = q.coerceAtMost(Qty.MAX)) } }
    }

    /** False if the quantity or price is not valid. */
    fun editLine(key: Long, qty: String, price: String): Boolean {
        val q = Qty.parse(qty); val p = Money.parseToPaise(price) ?: (if (price.trim() == "0") 0L else null)
        if (q == null || p == null) return false
        cart.update { l -> l.map { if (it.key == key) it.copy(qtyMilli = q, pricePaise = p) else it } }
        return true
    }

    fun remove(key: Long) = cart.update { l -> l.filter { it.key != key } }
    fun clear() { cart.value = emptyList(); form.value = CheckoutForm() }

    fun setCustomer(v: String) = form.update { it.copy(customer = v.take(Validation.NAME_MAX)) }
    fun setPhone(v: String) = form.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setDiscount(v: String) = form.update { it.copy(discount = v, discountError = false) }
    fun setMode(m: PayMode) = form.update { it.copy(mode = m) }

    fun save() = viewModelScope.launch {
        val s = state.value
        if (s.cart.isEmpty()) return@launch
        val f = form.value
        val phone = Validation.cleanPhone(f.phone)
        val discount = if (f.discount.isBlank()) 0L else Money.parseToPaise(f.discount)
        val discountBad = discount == null || discount > s.subtotal
        val customer = Validation.cleanText(f.customer, Validation.NAME_MAX)
        // credit (udhaar) needs to know who owes it
        val needsName = f.mode == PayMode.CREDIT && customer.isEmpty()
        if (!Validation.phoneOk(phone) || discountBad || needsName) {
            form.update { it.copy(phoneError = !Validation.phoneOk(phone), discountError = discountBad) }
            if (needsName) creditNeedsName.value = true
            return@launch
        }
        val now = clock.millis()
        val id = repo.saveBill(
            Bill(0, 0, LocalDate.now(clock), now, customer, phone, discount!!, f.mode),
            s.cart.map { BillItem(0, 0, it.productId, it.name, it.unit, it.qtyMilli, it.pricePaise, it.costPaise) },
        )
        clear()
        saved.value = id
    }

    val creditNeedsName = MutableStateFlow(false)
    fun consumeSaved() { saved.value = null }

    private data class Quad(val p: List<Product>, val b: List<BillWithItems>, val e: List<Expense>, val rem: Boolean)
}

// ---------------------------------------------------------------- one bill

data class BillState(val loading: Boolean = true, val bill: BillWithItems? = null, val shop: ShopDetails = ShopDetails())

class BillViewModel(private val repo: ShopRepository, shop: ShopInfo, private val id: Long) : ViewModel() {
    val state: StateFlow<BillState> = combine(repo.bills, shop.details) { b, s -> BillState(false, b.firstOrNull { it.bill.id == id }, s) }
        .stateIn(viewModelScope, WhileSubscribed, BillState())

    fun delete() = viewModelScope.launch { repo.deleteBill(id) }
}

// ---------------------------------------------------------------- stock list

enum class StockFilter { ALL, LOW, HIDDEN }

data class StockState(val loading: Boolean = true, val query: String = "", val filter: StockFilter = StockFilter.ALL, val shown: List<Product> = emptyList(),
                      val total: Int = 0, val lowCount: Int = 0, val hiddenCount: Int = 0, val stockValue: Long = 0, val remindersOn: Boolean = true)

class StockViewModel(repo: ShopRepository, prefs: com.mayank.dukaanos.data.prefs.PreferenceStore) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(StockFilter.ALL)

    val state: StateFlow<StockState> = combine(repo.products, prefs.prefs, query, filter) { p, pr, q, f ->
        val needle = q.trim().lowercase()
        val shown = p.filter {
            when (f) { StockFilter.ALL -> it.active; StockFilter.LOW -> it.isLow; StockFilter.HIDDEN -> !it.active }
        }.filter { needle.isEmpty() || it.name.lowercase().contains(needle) }
        StockState(false, q, f, shown, p.size, p.count { it.isLow }, p.count { !it.active }, Reports.stockValue(p), pr.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, StockState())

    fun setQuery(v: String) { query.value = v.take(40) }
    fun setFilter(f: StockFilter) { filter.value = f }
}

// ---------------------------------------------------------------- one product

data class Sale(val date: LocalDate, val billId: Long, val number: Int, val qtyMilli: Long, val amount: Long)

data class ProductState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val product: Product? = null, val moves: List<StockMove> = emptyList(),
                        val sales: List<Sale> = emptyList(), val soldThisMonth: Long = 0, val salesThisMonth: Long = 0)

class ProductViewModel(private val repo: ShopRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<ProductState> = combine(repo.products, repo.moves, repo.bills) { p, m, b ->
        val today = LocalDate.now(clock); val month = YearMonth.from(today)
        val sales = b.flatMap { bw -> bw.items.filter { it.productId == id }.map { Sale(bw.bill.date, bw.bill.id, bw.bill.number, it.qtyMilli, it.amount) } }
        val mine = sales.filter { YearMonth.from(it.date) == month }
        ProductState(false, today, p.firstOrNull { it.id == id }, m.filter { it.productId == id }, sales.take(20), mine.sumOf { it.qtyMilli }, mine.sumOf { it.amount })
    }.stateIn(viewModelScope, WhileSubscribed, ProductState())

    /** Purchase: qty bought (and optional cost per unit). Count: the quantity actually on the shelf now. False if invalid. */
    fun stockIn(qty: String, cost: String, date: LocalDate, note: String): Boolean {
        val q = Qty.parse(qty) ?: return false
        val c = if (cost.isBlank()) 0L else Money.parseToPaise(cost) ?: return false
        viewModelScope.launch { repo.saveMove(StockMove(0, id, MoveKind.PURCHASE, minOf(date, LocalDate.now(clock)), q, c, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun count(counted: String, note: String): Boolean {
        val q = Qty.parseCount(counted) ?: return false
        val p = state.value.product ?: return false
        val delta = q - p.stockMilli
        if (delta != 0L) viewModelScope.launch { repo.saveMove(StockMove(0, id, MoveKind.CORRECTION, LocalDate.now(clock), delta, 0, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deleteMove(m: StockMove) = viewModelScope.launch { repo.deleteMove(m.id) }
    fun deleteProduct() = viewModelScope.launch { repo.deleteProduct(id) }
}

// ---------------------------------------------------------------- product edit

data class ProductEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val unit: QtyUnit = QtyUnit.PCS, val price: String = "", val cost: String = "",
    val trackStock: Boolean = true, val stock: String = "", val low: String = "", val active: Boolean = true,
    val nameError: Boolean = false, val priceError: Boolean = false, val costError: Boolean = false, val stockError: Boolean = false, val lowError: Boolean = false,
    val savedId: Long? = null,
)

class ProductEditViewModel(private val repo: ShopRepository, private val id: Long) : ViewModel() {
    private val _s = MutableStateFlow(ProductEditState())
    val state: StateFlow<ProductEditState> = _s.asStateFlow()
    private var existing: Product? = null

    init {
        viewModelScope.launch {
            val p = if (id > 0) repo.product(id) else null
            existing = p
            _s.update {
                if (p == null) it.copy(loading = false)
                else it.copy(loading = false, isEdit = true, name = p.name, unit = p.unit, price = Money.toEditable(p.pricePaise),
                    cost = if (p.costPaise > 0) Money.toEditable(p.costPaise) else "", trackStock = p.trackStock,
                    low = if (p.lowMilli > 0) Qty.toEditable(p.lowMilli) else "", active = p.active)
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setUnit(u: QtyUnit) = _s.update { it.copy(unit = u) }
    fun setPrice(v: String) = _s.update { it.copy(price = v, priceError = false) }
    fun setCost(v: String) = _s.update { it.copy(cost = v, costError = false) }
    fun setTrack(v: Boolean) = _s.update { it.copy(trackStock = v) }
    fun setStock(v: String) = _s.update { it.copy(stock = v.filter { c -> c.isDigit() || c == '.' }.take(12), stockError = false) }
    fun setLow(v: String) = _s.update { it.copy(low = v.filter { c -> c.isDigit() || c == '.' }.take(12), lowError = false) }
    fun setActive(v: Boolean) = _s.update { it.copy(active = v) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val price = Money.parseToPaise(s.price)
        val cost = if (s.cost.isBlank()) 0L else Money.parseToPaise(s.cost)
        val stock = if (s.stock.isBlank()) 0L else Qty.parseCount(s.stock)
        val low = if (s.low.isBlank()) 0L else Qty.parse(s.low)
        if (name.isEmpty() || price == null || cost == null || stock == null || low == null) {
            _s.update { it.copy(nameError = name.isEmpty(), priceError = price == null, costError = cost == null, stockError = stock == null, lowError = low == null) }
            return@launch
        }
        val e = existing
        val saved = repo.saveProduct(Product(e?.id ?: 0, name, s.unit, price, cost, s.trackStock, e?.stockMilli ?: 0, low, s.active))
        // opening stock is recorded as a correction so it shows in the stock history
        if (e == null && s.trackStock && stock > 0) repo.saveMove(StockMove(0, saved, MoveKind.CORRECTION, LocalDate.now(), stock, 0, ""))
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- reports

data class ReportsState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val month: YearMonth = YearMonth.of(2000, 1),
    val period: Period? = null, val todayPeriod: Period? = null, val bills: List<BillWithItems> = emptyList(), val expenses: List<Expense> = emptyList(),
    val credit: List<BillWithItems> = emptyList(), val canGoNext: Boolean = false,
)

class ReportsViewModel(private val repo: ShopRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<ReportsState> = combine(repo.bills, repo.expenses, month) { b, e, m ->
        val today = LocalDate.now(clock)
        val mb = b.filter { YearMonth.from(it.bill.date) == m }
        ReportsState(false, today, m, Reports.month(b, e, m), Reports.day(b, e, today), mb, e.filter { YearMonth.from(it.date) == m },
            mb.filter { it.bill.mode == PayMode.CREDIT }, m < YearMonth.now(clock))
    }.stateIn(viewModelScope, WhileSubscribed, ReportsState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }

    fun saveExpense(existing: Expense?, kind: ExpenseKind, amount: String, date: LocalDate, note: String): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.saveExpense(Expense(existing?.id ?: 0, kind, date, a, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deleteExpense(e: Expense) = viewModelScope.launch { repo.deleteExpense(e.id) }
}
