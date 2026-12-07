package com.mayank.gymdesk.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.gymdesk.data.GymRepository
import com.mayank.gymdesk.data.prefs.PreferenceStore
import com.mayank.gymdesk.domain.CheckIn
import com.mayank.gymdesk.domain.Member
import com.mayank.gymdesk.domain.MemberCard
import com.mayank.gymdesk.domain.Members
import com.mayank.gymdesk.domain.Membership
import com.mayank.gymdesk.domain.Money
import com.mayank.gymdesk.domain.PayMode
import com.mayank.gymdesk.domain.Payment
import com.mayank.gymdesk.domain.Plan
import com.mayank.gymdesk.domain.Status
import com.mayank.gymdesk.domain.Validation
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
import java.time.YearMonth

// ---------------------------------------------------------------- members (home)

enum class MemberFilter { ALL, ENDING, EXPIRED, DUES }

data class MembersState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val query: String = "", val filter: MemberFilter = MemberFilter.ALL,
    val cards: List<MemberCard> = emptyList(), val active: Int = 0, val ending: Int = 0, val expired: Int = 0, val withDues: Int = 0, val dues: Long = 0,
    val checkedIn: Int = 0, val hasMembers: Boolean = false, val hasPlans: Boolean = false, val remindersOn: Boolean = true,
)

class MembersViewModel(private val repo: GymRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(MemberFilter.ALL)
    private val today = LocalDate.now(clock)

    private val base = combine(repo.members, repo.memberships, repo.payments, repo.checkInsSince(today), repo.plans) { m, s, p, c, pl ->
        Members.cards(m, s, p, c, LocalDate.now(clock)) to pl.any { !it.archived }
    }

    val state: StateFlow<MembersState> = combine(base, prefs.prefs, query, filter) { (all, hasPlans), pr, q, f ->
        val needle = q.trim().lowercase()
        val shown = all.filter {
            needle.isEmpty() || it.member.name.lowercase().contains(needle) || it.member.batch.lowercase().contains(needle) ||
                (needle.count(Char::isDigit) >= 3 && it.member.phone.contains(needle.filter(Char::isDigit)))
        }.filter {
            when (f) {
                MemberFilter.ALL -> true
                MemberFilter.ENDING -> it.status == Status.ENDING
                MemberFilter.EXPIRED -> it.status == Status.EXPIRED || it.status == Status.NONE
                MemberFilter.DUES -> it.due > 0
            }
        }.sortedWith(compareBy<MemberCard>({ order(it.status) }, { it.daysLeft ?: Int.MAX_VALUE }, { it.member.name.lowercase() }))
        MembersState(
            false, LocalDate.now(clock), q, f, shown,
            all.count { it.status == Status.ACTIVE || it.status == Status.ENDING }, all.count { it.status == Status.ENDING },
            all.count { it.status == Status.EXPIRED }, all.count { it.due > 0 }, all.sumOf { it.due }, all.count { it.checkedInToday },
            all.isNotEmpty(), hasPlans, pr.remindersOn,
        )
    }.stateIn(viewModelScope, WhileSubscribed, MembersState())

    private fun order(s: Status) = when (s) { Status.ENDING -> 0; Status.ACTIVE -> 1; Status.EXPIRED -> 2; Status.NONE -> 3 }

    fun setQuery(v: String) { query.value = v.take(40) }
    fun setFilter(f: MemberFilter) { filter.value = f }
    fun toggleCheckIn(c: MemberCard) = viewModelScope.launch { repo.setCheckIn(c.member.id, LocalDate.now(clock), !c.checkedInToday) }
}

// ---------------------------------------------------------------- one member

data class MemberState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val card: MemberCard? = null,
    val ships: List<Membership> = emptyList(), val payments: List<Payment> = emptyList(), val checkIns: List<CheckIn> = emptyList(),
    val plans: List<Plan> = emptyList(),
) {
    val visitsThisMonth: Int get() = checkIns.count { YearMonth.from(it.date) == YearMonth.from(today) }
}

class MemberViewModel(private val repo: GymRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<MemberState> = combine(repo.members, repo.memberships, repo.payments, repo.checkInsOf(id), repo.plans) { m, s, p, c, pl ->
        val today = LocalDate.now(clock)
        val me = m.firstOrNull { it.id == id } ?: return@combine MemberState(false, today)
        val ships = s.filter { it.memberId == id }; val pays = p.filter { it.memberId == id }
        MemberState(false, today, Members.cards(listOf(me), ships, pays, c, today).first(), ships, pays, c, pl.filter { !it.archived })
    }.stateIn(viewModelScope, WhileSubscribed, MemberState())

    /** Adds a period from [start] for [price]; [paid] (may be empty) is recorded with it. False if an amount or date is not valid. */
    fun renew(planName: String, start: LocalDate, end: LocalDate, price: String, paid: String, mode: PayMode): Boolean {
        val pr = if (price.isBlank()) 0L else Money.parseToPaise(price) ?: return false
        val pd = if (paid.isBlank()) 0L else Money.parseToPaise(paid) ?: return false
        if (end < start) return false
        viewModelScope.launch {
            repo.renew(Membership(0, id, Validation.cleanText(planName, Validation.PLAN_MAX), start, end, pr),
                if (pd > 0) Payment(0, id, LocalDate.now(clock), pd, mode, "") else null)
        }
        return true
    }

    fun savePayment(existing: Payment?, amount: String, date: LocalDate, mode: PayMode, note: String): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.savePayment(Payment(existing?.id ?: 0, id, date, a, mode, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deletePayment(p: Payment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun deleteMembership(s: Membership) = viewModelScope.launch { repo.deleteMembership(s.id) }
    fun toggleCheckIn(on: Boolean) = viewModelScope.launch { repo.setCheckIn(id, LocalDate.now(clock), on) }
    fun deleteMember() = viewModelScope.launch { repo.deleteMember(id) }
}

// ---------------------------------------------------------------- add / edit member

data class MemberEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val phone: String = "", val batch: String = "", val note: String = "", val joined: LocalDate = LocalDate.MIN,
    val plans: List<Plan> = emptyList(), val plan: Plan? = null, val start: LocalDate = LocalDate.MIN, val price: String = "", val paid: String = "", val mode: PayMode = PayMode.CASH,
    val batches: List<String> = emptyList(),
    val nameError: Boolean = false, val phoneError: Boolean = false, val priceError: Boolean = false, val paidError: Boolean = false,
    val savedId: Long? = null,
)

class MemberEditViewModel(private val repo: GymRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(MemberEditState(joined = today, start = today))
    val state: StateFlow<MemberEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val plans = repo.plans.first().filter { !it.archived }
            val batches = repo.members.first().map { it.batch }.filter { it.isNotBlank() }.distinct().take(8)
            val m = if (id > 0) repo.member(id) else null
            _s.update {
                if (m == null) it.copy(loading = false, plans = plans, batches = batches, plan = plans.firstOrNull(), price = plans.firstOrNull()?.let { p -> Money.toEditable(p.pricePaise) }.orEmpty())
                else it.copy(loading = false, isEdit = true, name = m.name, phone = m.phone, batch = m.batch, note = m.note, joined = m.joined, plans = plans, batches = batches)
            }
            // Plans added from this screen (via "Set up plans") show up when coming back.
            repo.plans.collect { all ->
                val active = all.filter { !it.archived }
                _s.update {
                    val pick = it.plan?.let { p -> active.firstOrNull { x -> x.id == p.id } } ?: if (it.plans.isEmpty() && !it.isEdit) active.firstOrNull() else null
                    it.copy(plans = active, plan = pick, price = if (pick != null && it.plan == null && pick.pricePaise > 0) Money.toEditable(pick.pricePaise) else it.price)
                }
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setBatch(v: String) = _s.update { it.copy(batch = v.take(Validation.BATCH_MAX)) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }
    fun setJoined(d: LocalDate) = _s.update { it.copy(joined = d, start = if (it.start == it.joined) d else it.start) }
    fun setPlan(p: Plan?) = _s.update { it.copy(plan = p, price = p?.let { x -> if (x.pricePaise > 0) Money.toEditable(x.pricePaise) else "" }.orEmpty(), priceError = false) }
    fun setStart(d: LocalDate) = _s.update { it.copy(start = d) }
    fun setPrice(v: String) = _s.update { it.copy(price = v, priceError = false) }
    fun setPaid(v: String) = _s.update { it.copy(paid = v, paidError = false) }
    fun payFull() = _s.update { it.copy(paid = it.price, paidError = false) }
    fun setMode(m: PayMode) = _s.update { it.copy(mode = m) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val phone = Validation.cleanPhone(s.phone)
        val price = if (s.isEdit || s.plan == null || s.price.isBlank()) 0L else Money.parseToPaise(s.price)
        val paid = if (s.isEdit || s.paid.isBlank()) 0L else Money.parseToPaise(s.paid)
        if (name.isEmpty() || !Validation.phoneOk(phone) || price == null || paid == null) {
            _s.update { it.copy(nameError = name.isEmpty(), phoneError = !Validation.phoneOk(phone), priceError = price == null, paidError = paid == null) }
            return@launch
        }
        val m = Member(if (id > 0) id else 0, name, phone, Validation.cleanText(s.batch, Validation.BATCH_MAX), Validation.cleanText(s.note, Validation.NOTE_MAX), s.joined)
        val saved = if (id > 0) { repo.saveMember(m); id } else {
            val ship = s.plan?.let { Membership(0, 0, it.name, s.start, it.endFor(s.start), price) }
            repo.addMember(m, ship, if (paid > 0) Payment(0, 0, today, paid, s.mode, "") else null)
        }
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- money

data class MoneyState(
    val loading: Boolean = true, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false,
    val received: Long = 0, val byMode: Map<PayMode, Long> = emptyMap(), val joined: Int = 0, val renewals: Int = 0, val sold: Long = 0,
    val dues: List<MemberCard> = emptyList(),
)

class MoneyViewModel(repo: GymRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<MoneyState> = combine(repo.members, repo.memberships, repo.payments, month) { m, s, p, mo ->
        val today = LocalDate.now(clock)
        val mp = p.filter { YearMonth.from(it.date) == mo }
        val started = s.filter { YearMonth.from(it.start) == mo }
        val firstShip = s.groupBy { it.memberId }.mapValues { (_, l) -> l.minByOrNull { it.start }?.id }
        MoneyState(
            false, mo, mo < YearMonth.now(clock), mp.sumOf { it.amountPaise }, mp.groupBy { it.mode }.mapValues { (_, l) -> l.sumOf { it.amountPaise } },
            m.count { YearMonth.from(it.joined) == mo }, started.count { firstShip[it.memberId] != it.id }, started.sumOf { it.pricePaise },
            Members.cards(m, s, p, emptyList(), today).filter { it.due > 0 }.sortedByDescending { it.due },
        )
    }.stateIn(viewModelScope, WhileSubscribed, MoneyState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
}

// ---------------------------------------------------------------- plans

class PlansViewModel(private val repo: GymRepository) : ViewModel() {
    val plans: StateFlow<List<Plan>?> = repo.plans.stateIn(viewModelScope, WhileSubscribed, null)

    /** False if the name, length or price is not valid. */
    fun save(existing: Plan?, name: String, months: Int, days: Int, price: String): Boolean {
        val n = Validation.cleanText(name, Validation.PLAN_MAX)
        val p = Money.parseToPaise(price)
        if (n.isEmpty() || p == null || (months !in 1..60 && days !in 1..3660)) return false
        viewModelScope.launch { repo.savePlan(Plan(existing?.id ?: 0, n, if (months in 1..60) months else 0, if (months in 1..60) 0 else days, p, existing?.archived ?: false)) }
        return true
    }

    fun setArchived(p: Plan, archived: Boolean) = viewModelScope.launch { repo.savePlan(p.copy(archived = archived)) }
    fun delete(p: Plan) = viewModelScope.launch { repo.deletePlan(p.id) }
}
