package com.mayank.salonbook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.salonbook.data.SalonRepository
import com.mayank.salonbook.data.prefs.PreferenceStore
import com.mayank.salonbook.domain.Customer
import com.mayank.salonbook.domain.CustomerCard
import com.mayank.salonbook.domain.Item
import com.mayank.salonbook.domain.Money
import com.mayank.salonbook.domain.PayMode
import com.mayank.salonbook.domain.Salon
import com.mayank.salonbook.domain.Service
import com.mayank.salonbook.domain.Validation
import com.mayank.salonbook.domain.Visit
import com.mayank.salonbook.domain.VisitStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

// ---------------------------------------------------------------- schedule (home)

data class ScheduleState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val date: LocalDate = LocalDate.MIN,
    val visits: List<Visit> = emptyList(), val booked: Int = 0, val done: Int = 0, val earned: Long = 0, val due: Long = 0,
    val hasServices: Boolean = false, val hasAny: Boolean = false, val remindersOn: Boolean = true,
)

class ScheduleViewModel(repo: SalonRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val date = MutableStateFlow(LocalDate.now(clock))

    val state: StateFlow<ScheduleState> = combine(repo.visits, repo.services, prefs.prefs, date) { v, s, p, d ->
        val day = v.filter { it.date == d }.sortedWith(compareBy<Visit> { it.minute }.thenBy { it.id })
        val done = day.filter { it.status == VisitStatus.DONE }
        ScheduleState(false, LocalDate.now(clock), d, day, day.count { it.status == VisitStatus.BOOKED }, done.size, done.sumOf { it.paidPaise }, done.sumOf { it.due },
            s.any { !it.archived }, v.isNotEmpty(), p.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, ScheduleState())

    fun setDate(d: LocalDate) { date.value = d }
}

// ---------------------------------------------------------------- one visit

data class VisitState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val visit: Visit? = null, val customer: Customer? = null)

class VisitViewModel(private val repo: SalonRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<VisitState> = combine(repo.visits, repo.customers) { v, c ->
        val me = v.firstOrNull { it.id == id }
        VisitState(false, LocalDate.now(clock), me, me?.customerId?.let { cid -> c.firstOrNull { it.id == cid } })
    }.stateIn(viewModelScope, WhileSubscribed, VisitState())

    /** Marks the visit done with what was received. False if an amount is not valid. */
    fun complete(paid: String, mode: PayMode, discount: String): Boolean {
        val p = if (paid.isBlank()) 0L else Money.parseToPaise(paid) ?: return false
        val d = if (discount.isBlank()) 0L else Money.parseToPaise(discount) ?: return false
        viewModelScope.launch { repo.setStatus(id, VisitStatus.DONE, p, mode, d) }
        return true
    }

    fun setStatus(s: VisitStatus) = viewModelScope.launch {
        val v = repo.visit(id) ?: return@launch
        repo.setStatus(id, s, if (s == VisitStatus.DONE) v.paidPaise else 0, v.mode, v.discountPaise)
    }

    fun delete() = viewModelScope.launch { repo.deleteVisit(id) }
}

// ---------------------------------------------------------------- add / edit visit

data class VisitEditState(
    val loading: Boolean = true, val isEdit: Boolean = false, val walkIn: Boolean = false,
    val customers: List<Customer> = emptyList(), val services: List<Service> = emptyList(), val staffNames: List<String> = emptyList(),
    val customerId: Long? = null, val query: String = "", val phone: String = "", val saveCustomer: Boolean = true,
    val date: LocalDate = LocalDate.MIN, val minute: Int = 10 * 60, val picked: List<String> = emptyList(), val oldItems: List<Item> = emptyList(),
    val staff: String = "", val note: String = "",
    val nameError: Boolean = false, val phoneError: Boolean = false, val servicesError: Boolean = false,
    val savedId: Long? = null,
) {
    val customer: Customer? get() = customers.firstOrNull { it.id == customerId }
    val matches: List<Customer> get() = query.trim().lowercase().let { q ->
        if (q.isEmpty() || customerId != null) emptyList()
        else customers.filter { it.name.lowercase().contains(q) || (q.count(Char::isDigit) >= 3 && it.phone.contains(q.filter(Char::isDigit))) }.take(6)
    }
    /** Items for [picked]: the price kept from the visit for services already on it, else today's price. */
    val items: List<Item> get() = picked.map { n -> oldItems.firstOrNull { it.name == n } ?: Item(n, services.firstOrNull { it.name == n }?.pricePaise ?: 0) }
    val minutes: Int get() = picked.sumOf { n -> services.firstOrNull { it.name == n }?.minutes ?: 30 }.coerceAtLeast(15)
}

class VisitEditViewModel(private val repo: SalonRepository, private val clock: Clock, private val id: Long, private val customerHint: Long, walkIn: Boolean) : ViewModel() {
    private val _s = MutableStateFlow(VisitEditState(walkIn = walkIn))
    val state: StateFlow<VisitEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val now = java.time.LocalDateTime.now(clock)
            val customers = repo.customers.first()
            val all = repo.visits.first()
            val staff = all.map { it.staff }.filter(String::isNotBlank).groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }.take(6)
            launch { repo.services.collect { l -> _s.update { it.copy(services = l) } } }
            val v = if (id > 0) repo.visit(id) else null
            if (v == null) {
                val next = ((now.hour * 60 + now.minute + 14) / 15) * 15
                val c = customers.firstOrNull { it.id == customerHint }
                _s.update {
                    it.copy(loading = false, customers = customers, staffNames = staff, date = now.toLocalDate(),
                        minute = if (walkIn) now.hour * 60 + now.minute else next.coerceAtMost(23 * 60 + 45), customerId = c?.id, query = c?.name.orEmpty())
                }
                return@launch
            }
            _s.update {
                it.copy(loading = false, isEdit = true, customers = customers, staffNames = staff, customerId = v.customerId, query = v.name, date = v.date, minute = v.minute,
                    picked = v.items.map { i -> i.name }, oldItems = v.items, staff = v.staff, note = v.note)
            }
        }
    }

    fun setQuery(v: String) = _s.update { it.copy(query = v.take(Validation.NAME_MAX), customerId = null, nameError = false) }
    fun pickCustomer(c: Customer) = _s.update { it.copy(customerId = c.id, query = c.name, nameError = false) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setSaveCustomer(v: Boolean) = _s.update { it.copy(saveCustomer = v) }
    fun setDate(d: LocalDate) = _s.update { it.copy(date = d) }
    fun setTime(t: LocalTime) = _s.update { it.copy(minute = t.hour * 60 + t.minute) }
    fun toggle(s: Service) = _s.update { it.copy(picked = if (s.name in it.picked) it.picked - s.name else it.picked + s.name, servicesError = false) }
    fun setStaff(v: String) = _s.update { it.copy(staff = v.take(Validation.STAFF_MAX)) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.query, Validation.NAME_MAX)
        val phone = Validation.cleanPhone(s.phone)
        val newCustomer = s.customerId == null && s.saveCustomer && !s.isEdit
        if (name.isEmpty() || s.picked.isEmpty() || (newCustomer && !Validation.phoneOk(phone))) {
            _s.update { it.copy(nameError = name.isEmpty(), servicesError = s.picked.isEmpty(), phoneError = newCustomer && !Validation.phoneOk(phone)) }
            return@launch
        }
        val cid = s.customerId ?: if (newCustomer) repo.saveCustomer(Customer(0, name, phone, "", s.date)) else null
        val old = if (id > 0) repo.visit(id) else null
        val v = Visit(if (id > 0) id else 0, cid, name, s.date, s.minute, s.minutes, s.items, Validation.cleanText(s.staff, Validation.STAFF_MAX),
            old?.status ?: VisitStatus.BOOKED, old?.discountPaise ?: 0, old?.paidPaise ?: 0, old?.mode ?: PayMode.CASH, Validation.cleanText(s.note, Validation.NOTE_MAX))
        _s.update { it.copy(savedId = repo.saveVisit(v)) }
    }
}

// ---------------------------------------------------------------- customers

data class CustomersState(val loading: Boolean = true, val query: String = "", val cards: List<CustomerCard> = emptyList(), val hasAny: Boolean = false, val totalDue: Long = 0)

class CustomersViewModel(repo: SalonRepository, private val clock: Clock) : ViewModel() {
    private val query = MutableStateFlow("")
    val state: StateFlow<CustomersState> = combine(repo.customers, repo.visits, query) { c, v, q ->
        val cards = Salon.cards(c, v, LocalDate.now(clock))
        val n = q.trim().lowercase()
        val shown = cards.filter { n.isEmpty() || it.customer.name.lowercase().contains(n) || (n.count(Char::isDigit) >= 3 && it.customer.phone.contains(n.filter(Char::isDigit))) }
            .sortedWith(compareByDescending<CustomerCard> { it.due }.thenByDescending { it.last ?: it.customer.since })
        CustomersState(false, q, shown, c.isNotEmpty(), cards.sumOf { it.due })
    }.stateIn(viewModelScope, WhileSubscribed, CustomersState())

    fun setQuery(v: String) { query.value = v.take(40) }
}

data class CustomerState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val card: CustomerCard? = null, val visits: List<Visit> = emptyList())

class CustomerViewModel(private val repo: SalonRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<CustomerState> = combine(repo.customers, repo.visits) { c, v ->
        val today = LocalDate.now(clock)
        val me = c.firstOrNull { it.id == id } ?: return@combine CustomerState(false, today)
        val mine = v.filter { it.customerId == id }
        CustomerState(false, today, Salon.cards(listOf(me), mine, today).first(), mine)
    }.stateIn(viewModelScope, WhileSubscribed, CustomerState())

    /** False if the name or phone is not valid. */
    fun update(name: String, phone: String, note: String): Boolean {
        val n = Validation.cleanText(name, Validation.NAME_MAX); val p = Validation.cleanPhone(phone)
        if (n.isEmpty() || !Validation.phoneOk(p)) return false
        viewModelScope.launch { repo.customer(id)?.let { repo.saveCustomer(it.copy(name = n, phone = p, note = Validation.cleanText(note, Validation.NOTE_MAX))) } }
        return true
    }

    fun delete() = viewModelScope.launch { repo.deleteCustomer(id) }
}

// ---------------------------------------------------------------- earnings

data class EarningsState(
    val loading: Boolean = true, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val received: Long = 0, val visits: Int = 0, val average: Long = 0, val discounts: Long = 0, val missed: Int = 0,
    val byMode: Map<PayMode, Long> = emptyMap(), val byService: List<Triple<String, Int, Long>> = emptyList(), val byStaff: List<Pair<String, Long>> = emptyList(),
    val days: List<Triple<LocalDate, Int, Long>> = emptyList(), val dues: List<Visit> = emptyList(),
)

class EarningsViewModel(repo: SalonRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))
    val state: StateFlow<EarningsState> = combine(repo.visits, month) { v, m ->
        val inM = v.filter { YearMonth.from(it.date) == m }
        val done = inM.filter { it.status == VisitStatus.DONE }
        val received = done.sumOf { it.paidPaise }
        EarningsState(
            false, m, m < YearMonth.now(clock), received, done.size, if (done.isNotEmpty()) done.sumOf { it.total } / done.size else 0, done.sumOf { it.discountPaise },
            inM.count { it.status == VisitStatus.NO_SHOW || it.status == VisitStatus.CANCELLED }, Salon.byMode(done), Salon.byService(done).take(8), Salon.byStaff(done),
            done.groupBy { it.date }.map { (d, l) -> Triple(d, l.size, l.sumOf { it.paidPaise }) }.sortedByDescending { it.first },
            v.filter { it.due > 0 }.sortedByDescending { it.date },
        )
    }.stateIn(viewModelScope, WhileSubscribed, EarningsState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
}

// ---------------------------------------------------------------- services

class ServicesViewModel(private val repo: SalonRepository) : ViewModel() {
    val services: StateFlow<List<Service>?> = repo.services.stateIn(viewModelScope, WhileSubscribed, null)

    /** False if the name, price or minutes are not valid. */
    fun save(existing: Service?, name: String, price: String, minutes: Int): Boolean {
        val n = Validation.cleanText(name, Validation.SERVICE_MAX)
        val p = if (price.isBlank()) 0L else Money.parseToPaise(price)
        if (n.isEmpty() || p == null || minutes !in 5..720) return false
        viewModelScope.launch { repo.saveService(Service(existing?.id ?: 0, n, p, minutes, existing?.archived ?: false)) }
        return true
    }

    fun setArchived(s: Service, v: Boolean) = viewModelScope.launch { repo.saveService(s.copy(archived = v)) }
    fun delete(s: Service) = viewModelScope.launch { repo.deleteService(s.id) }
    fun addStarter(list: List<Service>) = viewModelScope.launch { list.forEach { repo.saveService(it) } }
}
