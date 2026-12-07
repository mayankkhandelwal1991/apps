package com.mayank.kittybook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.kittybook.data.KittyRepository
import com.mayank.kittybook.data.prefs.PreferenceStore
import com.mayank.kittybook.domain.Contribution
import com.mayank.kittybook.domain.Group
import com.mayank.kittybook.domain.GroupCard
import com.mayank.kittybook.domain.Kitty
import com.mayank.kittybook.domain.Member
import com.mayank.kittybook.domain.MemberRound
import com.mayank.kittybook.domain.Money
import com.mayank.kittybook.domain.PayMode
import com.mayank.kittybook.domain.Payout
import com.mayank.kittybook.domain.RoundView
import com.mayank.kittybook.domain.Validation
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

// ---------------------------------------------------------------- groups (home)

data class GroupsState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val open: List<GroupCard> = emptyList(), val done: List<GroupCard> = emptyList(),
                       val dues: Long = 0, val remindersOn: Boolean = true)

class GroupsViewModel(repo: KittyRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    val state: StateFlow<GroupsState> = combine(repo.groups, repo.members, repo.contributions, repo.payouts, prefs.prefs) { g, m, c, p, pr ->
        val today = LocalDate.now(clock)
        val mm = m.groupBy { it.groupId }; val cc = c.groupBy { it.groupId }; val pp = p.groupBy { it.groupId }
        val cards = g.map { Kitty.card(it, mm[it.id].orEmpty(), cc[it.id].orEmpty(), pp[it.id].orEmpty(), today) }
        GroupsState(false, today, cards.filter { !it.finished }, cards.filter { it.finished }, cards.filter { !it.finished }.sumOf { it.dues }, pr.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, GroupsState())
}

// ---------------------------------------------------------------- one group

data class MemberSummary(val member: Member, val paid: Long, val wonRound: Int?, val got: Long)

data class GroupState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val card: GroupCard? = null, val round: RoundView? = null,
    val summary: List<MemberSummary> = emptyList(), val pot: Long = 0, val eligible: List<Member> = emptyList(),
)

class GroupViewModel(private val repo: KittyRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val selected = MutableStateFlow<Int?>(null)

    val state: StateFlow<GroupState> = combine(repo.groups, repo.members, repo.contributions, repo.payouts, selected) { g, m, c, p, sel ->
        val today = LocalDate.now(clock)
        val group = g.firstOrNull { it.id == id } ?: return@combine GroupState(false, today)
        val mem = m.filter { it.groupId == id }; val con = c.filter { it.groupId == id }; val pay = p.filter { it.groupId == id }
        val card = Kitty.card(group, mem, con, pay, today)
        val r = (sel ?: card.current).coerceIn(0, (mem.size - 1).coerceAtLeast(0))
        val view = if (mem.isNotEmpty()) Kitty.round(group, mem, con, pay, r) else null
        val won = pay.associateBy { it.memberId }
        GroupState(false, today, card, view,
            mem.map { x -> MemberSummary(x, con.filter { it.memberId == x.id }.sumOf { it.paidPaise }, won[x.id]?.round, won[x.id]?.amountPaise ?: 0) },
            Kitty.pot(group, mem.size), mem.filter { x -> x.id !in won || won[x.id]?.round == r })
    }.stateIn(viewModelScope, WhileSubscribed, GroupState())

    fun setRound(r: Int) { selected.value = r }

    /** Tap on a member: unpaid → paid in full today (cash); paid → unpaid. */
    fun toggle(mr: MemberRound, round: Int, amount: Long) = viewModelScope.launch {
        if (mr.paid > 0) repo.unpay(mr.member.id, round)
        else repo.pay(Contribution(id, mr.member.id, round, amount, LocalDate.now(clock)))
    }

    /** False if the amount is not valid. */
    fun pay(mr: MemberRound, round: Int, amount: String, mode: PayMode, date: LocalDate): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        viewModelScope.launch { repo.pay(Contribution(id, mr.member.id, round, a, date, mode)) }
        return true
    }

    fun unpay(mr: MemberRound, round: Int) = viewModelScope.launch { repo.unpay(mr.member.id, round) }

    /** False if the amount is not valid. */
    fun setPayout(round: Int, member: Member, amount: String, date: LocalDate): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        viewModelScope.launch { repo.setPayout(Payout(id, round, member.id, a, date)) }
        return true
    }

    fun clearPayout(round: Int) = viewModelScope.launch { repo.clearPayout(id, round) }
    fun setClosed(v: Boolean) = viewModelScope.launch { repo.group(id)?.let { repo.setClosed(it, v) } }
    fun delete() = viewModelScope.launch { repo.deleteGroup(id) }
}

// ---------------------------------------------------------------- add / edit group

data class MemberDraft(val key: Long, val id: Long = 0, val name: String = "", val phone: String = "")

data class GroupEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val amount: String = "", val start: YearMonth = YearMonth.of(2000, 1), val dueDay: Int = 5, val note: String = "",
    val members: List<MemberDraft> = emptyList(), val removedWithData: Boolean = false,
    val nameError: Boolean = false, val amountError: Boolean = false, val membersError: Boolean = false, val phoneError: Boolean = false,
    val savedId: Long? = null,
)

class GroupEditViewModel(private val repo: KittyRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val _s = MutableStateFlow(GroupEditState(start = YearMonth.now(clock)))
    val state: StateFlow<GroupEditState> = _s.asStateFlow()
    private var nextKey = 1L

    init {
        viewModelScope.launch {
            val g = if (id > 0) repo.group(id) else null
            if (g == null) {
                _s.update { it.copy(loading = false, members = listOf(MemberDraft(nextKey++), MemberDraft(nextKey++))) }
                return@launch
            }
            val m = repo.membersOf(id).map { MemberDraft(nextKey++, it.id, it.name, it.phone) }
            _s.update { it.copy(loading = false, isEdit = true, name = g.name, amount = Money.toEditable(g.amountPaise), start = g.start, dueDay = g.dueDay, note = g.note, members = m) }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setAmount(v: String) = _s.update { it.copy(amount = v, amountError = false) }
    fun setStart(m: YearMonth) = _s.update { it.copy(start = m) }
    fun setDueDay(d: Int) = _s.update { it.copy(dueDay = d.coerceIn(1, 28)) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }
    fun addMember() = _s.update { if (it.members.size >= Validation.MEMBERS_MAX) it else it.copy(members = it.members + MemberDraft(nextKey++), membersError = false) }
    fun removeMember(k: Long) = _s.update { s -> s.copy(members = s.members.filter { it.key != k }, removedWithData = s.removedWithData || s.members.any { it.key == k && it.id > 0 }) }
    fun setMemberName(k: Long, v: String) = _s.update { s -> s.copy(members = s.members.map { if (it.key == k) it.copy(name = v.take(Validation.NAME_MAX)) else it }, membersError = false) }
    fun setMemberPhone(k: Long, v: String) = _s.update { s -> s.copy(members = s.members.map { if (it.key == k) it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18)) else it }, phoneError = false) }
    fun moveUp(k: Long) = _s.update { s ->
        val i = s.members.indexOfFirst { it.key == k }
        if (i <= 0) s else s.copy(members = s.members.toMutableList().also { l -> l.add(i - 1, l.removeAt(i)) })
    }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val amount = Money.parseToPaise(s.amount)?.takeIf { it > 0 }
        val members = s.members.map { it.copy(name = Validation.cleanText(it.name, Validation.NAME_MAX), phone = Validation.cleanPhone(it.phone)) }.filter { it.name.isNotEmpty() }
        val phonesOk = members.all { Validation.phoneOk(it.phone) }
        if (name.isEmpty() || amount == null || members.size < 2 || !phonesOk) {
            _s.update { it.copy(nameError = name.isEmpty(), amountError = amount == null, membersError = members.size < 2, phoneError = !phonesOk) }
            return@launch
        }
        val old = if (id > 0) repo.group(id) else null
        val g = Group(if (id > 0) id else 0, name, amount, s.start, s.dueDay, Validation.cleanText(s.note, Validation.NOTE_MAX), old?.closed ?: false)
        val saved = repo.saveGroup(g, members.map { Member(it.id, id, it.name, it.phone) })
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- dues across groups

data class DueRow(val group: Group, val round: RoundView, val member: MemberRound)

data class DuesState(val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val rows: List<DueRow> = emptyList(), val total: Long = 0, val payouts: List<Pair<GroupCard, RoundView>> = emptyList())

class DuesViewModel(repo: KittyRepository, private val clock: Clock) : ViewModel() {
    val state: StateFlow<DuesState> = combine(repo.groups, repo.members, repo.contributions, repo.payouts) { g, m, c, p ->
        val today = LocalDate.now(clock)
        val rows = ArrayList<DueRow>(); val pending = ArrayList<Pair<GroupCard, RoundView>>()
        for (gr in g.filter { !it.closed }) {
            val mem = m.filter { it.groupId == gr.id }; val con = c.filter { it.groupId == gr.id }; val pay = p.filter { it.groupId == gr.id }
            if (mem.isEmpty()) continue
            val last = (0 until mem.size).lastOrNull { Kitty.dueDate(gr, it) <= today.plusDays(3) } ?: continue
            Kitty.duesUpTo(gr, mem, con, last).forEach { (r, mr) -> rows += DueRow(gr, r, mr) }
            val card = Kitty.card(gr, mem, con, pay, today)
            (0..last).filter { r -> pay.none { it.round == r } && Kitty.dueDate(gr, r) <= today }.forEach { r -> pending += card to Kitty.round(gr, mem, con, pay, r) }
        }
        DuesState(false, today, rows.sortedWith(compareBy<DueRow> { it.round.dueDate }.thenBy { it.member.member.name.lowercase() }), rows.sumOf { it.member.due }, pending)
    }.stateIn(viewModelScope, WhileSubscribed, DuesState())
}
