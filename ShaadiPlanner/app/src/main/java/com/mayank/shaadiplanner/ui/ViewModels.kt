package com.mayank.shaadiplanner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.shaadiplanner.data.PlannerRepository
import com.mayank.shaadiplanner.data.prefs.PreferenceStore
import com.mayank.shaadiplanner.domain.Event
import com.mayank.shaadiplanner.domain.Guest
import com.mayank.shaadiplanner.domain.GuestStats
import com.mayank.shaadiplanner.domain.Money
import com.mayank.shaadiplanner.domain.Plan
import com.mayank.shaadiplanner.domain.Rsvp
import com.mayank.shaadiplanner.domain.Side
import com.mayank.shaadiplanner.domain.Task
import com.mayank.shaadiplanner.domain.Validation
import com.mayank.shaadiplanner.domain.Vendor
import com.mayank.shaadiplanner.domain.VendorCard
import com.mayank.shaadiplanner.domain.VendorCat
import com.mayank.shaadiplanner.domain.VendorPayment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

/** Saves the event; shared by the home screen's setup and edit. False if not valid. */
private fun saveEventIn(vm: ViewModel, repo: PlannerRepository, title: String, date: LocalDate?, venue: String, budget: String): Boolean {
    val t = Validation.cleanText(title, Validation.TITLE_MAX)
    val b = if (budget.isBlank()) 0L else Money.parseToPaise(budget)
    if (t.isEmpty() || b == null) return false
    vm.viewModelScope.launch { repo.saveEvent(Event(t, date, Validation.cleanText(venue, Validation.NAME_MAX), b)) }
    return true
}

data class Budget(val budget: Long = 0, val committed: Long = 0, val paid: Long = 0) {
    val balance: Long get() = (committed - paid).coerceAtLeast(0)
    val left: Long get() = budget - committed
}

private fun budgetOf(e: Event?, cards: List<VendorCard>) = Budget(e?.budgetPaise ?: 0, cards.sumOf { maxOf(it.vendor.agreedPaise, it.paid) }, cards.sumOf { it.paid })

// ---------------------------------------------------------------- home

data class HomeState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val event: Event? = null, val daysLeft: Int? = null,
    val stats: GuestStats = Plan.stats(emptyList()), val budget: Budget = Budget(), val tasksLeft: Int = 0, val tasksDone: Int = 0,
    val nextTasks: List<Task> = emptyList(), val vendorDues: List<VendorCard> = emptyList(), val remindersOn: Boolean = true,
)

class HomeViewModel(private val repo: PlannerRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    val state: StateFlow<HomeState> = combine(repo.event, repo.guests, combine(repo.vendors, repo.payments, Plan::cards), repo.tasks, prefs.prefs) { e, g, cards, t, p ->
        val today = LocalDate.now(clock)
        HomeState(false, today, e, Plan.daysLeft(e, today), Plan.stats(g), budgetOf(e, cards), t.count { !it.done }, t.count { it.done },
            t.filter { !it.done }.sortedWith(Plan.taskOrder).take(5),
            cards.filter { it.balance > 0 && it.vendor.dueDate != null }.sortedBy { it.vendor.dueDate }.take(5), p.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, HomeState())

    fun saveEvent(title: String, date: LocalDate?, venue: String, budget: String) = saveEventIn(this, repo, title, date, venue, budget)
    fun toggle(t: Task) = viewModelScope.launch { repo.setDone(t.id, !t.done) }
}

// ---------------------------------------------------------------- guests

enum class GuestFilter { ALL, YES, PENDING, MAYBE, NO, NOT_INVITED }

data class GuestsState(
    val loading: Boolean = true, val event: Event? = null, val all: Int = 0, val list: List<Guest> = emptyList(), val stats: GuestStats = Plan.stats(emptyList()),
    val query: String = "", val side: Side? = null, val filter: GuestFilter = GuestFilter.ALL, val groups: List<String> = emptyList(),
)

class GuestsViewModel(private val repo: PlannerRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val side = MutableStateFlow<Side?>(null)
    private val filter = MutableStateFlow(GuestFilter.ALL)

    val state: StateFlow<GuestsState> = combine(repo.event, repo.guests, query, side, filter) { e, g, q, s, f ->
        val needle = q.trim().lowercase()
        val bySide = g.filter { s == null || it.side == s }
        val list = bySide.filter { needle.isEmpty() || it.name.lowercase().contains(needle) || it.group.lowercase().contains(needle) || it.phone.contains(needle) }
            .filter {
                when (f) {
                    GuestFilter.ALL -> true; GuestFilter.YES -> it.rsvp == Rsvp.YES; GuestFilter.PENDING -> it.rsvp == Rsvp.PENDING
                    GuestFilter.MAYBE -> it.rsvp == Rsvp.MAYBE; GuestFilter.NO -> it.rsvp == Rsvp.NO; GuestFilter.NOT_INVITED -> !it.invited
                }
            }
        GuestsState(false, e, g.size, list, Plan.stats(bySide), q, s, f,
            g.map { it.group }.filter(String::isNotBlank).groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }.take(8))
    }.stateIn(viewModelScope, WhileSubscribed, GuestsState())

    fun setQuery(v: String) { query.value = v.take(40) }
    fun setSide(v: Side?) { side.value = v }
    fun setFilter(v: GuestFilter) { filter.value = v }

    /** False if the name, count or phone is not valid. */
    fun save(existing: Guest?, name: String, s: Side, group: String, phone: String, persons: String, rsvp: Rsvp, invited: Boolean, note: String): Boolean {
        val n = Validation.cleanText(name, Validation.NAME_MAX)
        val p = persons.trim().toIntOrNull()?.takeIf { it in 1..Validation.PERSONS_MAX }
        val ph = Validation.cleanPhone(phone)
        if (n.isEmpty() || p == null || !Validation.phoneOk(ph)) return false
        viewModelScope.launch {
            repo.saveGuest(Guest(existing?.id ?: 0, n, s, Validation.cleanText(group, Validation.GROUP_MAX), ph, p, rsvp, invited, Validation.cleanText(note, Validation.NOTE_MAX)))
        }
        return true
    }

    fun setRsvp(g: Guest, r: Rsvp) = viewModelScope.launch { repo.setRsvp(g.id, r) }
    fun markInvited(g: Guest) = viewModelScope.launch { repo.setInvited(g.id, true) }
    fun delete(g: Guest) = viewModelScope.launch { repo.deleteGuest(g.id) }
}

// ---------------------------------------------------------------- budget and vendors

data class BudgetState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val event: Event? = null, val budget: Budget = Budget(),
    val cards: List<VendorCard> = emptyList(), val byCategory: List<Pair<VendorCat, Long>> = emptyList(),
)

class BudgetViewModel(private val repo: PlannerRepository, private val clock: Clock) : ViewModel() {
    val state: StateFlow<BudgetState> = combine(repo.event, repo.vendors, repo.payments) { e, v, p ->
        val cards = Plan.cards(v, p)
        BudgetState(false, LocalDate.now(clock), e, budgetOf(e, cards),
            cards.sortedWith(compareBy<VendorCard>({ it.balance == 0L }, { it.vendor.dueDate ?: LocalDate.MAX }, { it.vendor.category.ordinal })),
            cards.groupBy { it.vendor.category }.map { (c, l) -> c to l.sumOf { maxOf(it.vendor.agreedPaise, it.paid) } }.filter { it.second > 0 }.sortedByDescending { it.second })
    }.stateIn(viewModelScope, WhileSubscribed, BudgetState())

    /** Calls [onSaved] with the new vendor's id; false if not valid. */
    fun add(name: String, cat: VendorCat, phone: String, agreed: String, due: LocalDate?, note: String, onSaved: (Long) -> Unit): Boolean =
        saveVendorIn(this, repo, null, name, cat, phone, agreed, due, note, onSaved)
}

private fun saveVendorIn(
    vm: ViewModel, repo: PlannerRepository, existing: Vendor?, name: String, cat: VendorCat, phone: String, agreed: String, due: LocalDate?, note: String,
    onSaved: (Long) -> Unit = {},
): Boolean {
    val n = Validation.cleanText(name, Validation.NAME_MAX)
    val a = if (agreed.isBlank()) 0L else Money.parseToPaise(agreed)
    val ph = Validation.cleanPhone(phone)
    if (n.isEmpty() || a == null || !Validation.phoneOk(ph)) return false
    vm.viewModelScope.launch { onSaved(repo.saveVendor(Vendor(existing?.id ?: 0, n, cat, ph, a, due, Validation.cleanText(note, Validation.NOTE_MAX)))) }
    return true
}

data class VendorState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val card: VendorCard? = null, val payments: List<VendorPayment> = emptyList())

class VendorViewModel(private val repo: PlannerRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<VendorState> = combine(repo.vendors, repo.payments) { v, p ->
        val me = v.firstOrNull { it.id == id } ?: return@combine VendorState(false, LocalDate.now(clock))
        val pays = p.filter { it.vendorId == id }
        VendorState(false, LocalDate.now(clock), VendorCard(me, pays.sumOf { it.amountPaise }), pays)
    }.stateIn(viewModelScope, WhileSubscribed, VendorState())

    fun save(name: String, cat: VendorCat, phone: String, agreed: String, due: LocalDate?, note: String): Boolean =
        saveVendorIn(this, repo, state.value.card?.vendor, name, cat, phone, agreed, due, note)

    /** False if the amount or date is not valid. */
    fun savePayment(existing: VendorPayment?, amount: String, date: LocalDate, note: String): Boolean {
        val a = Money.parseToPaise(amount)?.takeIf { it > 0 } ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.savePayment(VendorPayment(existing?.id ?: 0, id, date, a, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deletePayment(p: VendorPayment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun delete() = viewModelScope.launch { repo.deleteVendor(id) }
}

// ---------------------------------------------------------------- tasks

data class TasksState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val event: Event? = null, val showDone: Boolean = false,
    val list: List<Task> = emptyList(), val left: Int = 0, val done: Int = 0,
)

class TasksViewModel(private val repo: PlannerRepository, private val clock: Clock) : ViewModel() {
    private val showDone = MutableStateFlow(false)
    val state: StateFlow<TasksState> = combine(repo.event, repo.tasks, showDone) { e, t, d ->
        TasksState(false, LocalDate.now(clock), e, d, t.filter { it.done == d }.sortedWith(if (d) compareByDescending<Task> { it.due }.thenByDescending { it.id } else Plan.taskOrder),
            t.count { !it.done }, t.count { it.done })
    }.stateIn(viewModelScope, WhileSubscribed, TasksState())

    fun setShowDone(v: Boolean) { showDone.value = v }
    fun toggle(t: Task) = viewModelScope.launch { repo.setDone(t.id, !t.done) }

    /** False if the title is empty. */
    fun save(existing: Task?, title: String, due: LocalDate?, note: String): Boolean {
        val t = Validation.cleanText(title, Validation.TITLE_MAX)
        if (t.isEmpty()) return false
        viewModelScope.launch { repo.saveTask(Task(existing?.id ?: 0, t, due, existing?.done ?: false, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun delete(t: Task) = viewModelScope.launch { repo.deleteTask(t.id) }
    /** Adds the common checklist, skipping tasks that already exist. */
    fun addStarter(lines: List<String>) = viewModelScope.launch {
        val have = repo.snapshot().tasks.map { it.title.lowercase() }.toSet()
        repo.addTasks(Plan.starter(lines, repo.snapshot().event?.date, LocalDate.now(clock)).filter { it.title.lowercase() !in have })
    }
}
