package com.mayank.staffbook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.staffbook.data.StaffRepository
import com.mayank.staffbook.data.prefs.PreferenceStore
import com.mayank.staffbook.domain.Entry
import com.mayank.staffbook.domain.EntryKind
import com.mayank.staffbook.domain.Mark
import com.mayank.staffbook.domain.Money
import com.mayank.staffbook.domain.MonthSummary
import com.mayank.staffbook.domain.PayType
import com.mayank.staffbook.domain.Payroll
import com.mayank.staffbook.domain.Staff
import com.mayank.staffbook.domain.Validation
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

// ---------------------------------------------------------------- attendance (home)

data class MarkRow(val staff: Staff, val mark: Mark?)

data class AttendanceState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val day: LocalDate = LocalDate.MIN,
    val rows: List<MarkRow> = emptyList(),
    val remindersOn: Boolean = true,
    val hasStaff: Boolean = false,
) {
    fun count(m: Mark) = rows.count { it.mark == m }
}

class AttendanceViewModel(private val repo: StaffRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val day = MutableStateFlow(LocalDate.now(clock))

    val state: StateFlow<AttendanceState> = combine(repo.staff, repo.attendance, day, prefs.prefs) { s, a, d, p ->
        val marks = a.filter { it.date == d }.associate { it.staffId to it.mark }
        val working = s.filter { it.joinDate <= d && (it.leftDate == null || it.leftDate >= d) }
        AttendanceState(false, LocalDate.now(clock), d, working.map { MarkRow(it, marks[it.id]) }, p.remindersOn, s.isNotEmpty())
    }.stateIn(viewModelScope, WhileSubscribed, AttendanceState())

    fun setDay(d: LocalDate) { if (d <= LocalDate.now(clock)) day.value = d }
    /** Tapping the current mark again clears it. */
    fun mark(r: MarkRow, m: Mark) = viewModelScope.launch { repo.mark(r.staff.id, day.value, if (r.mark == m) null else m) }
    fun markAllPresent() = viewModelScope.launch { state.value.rows.filter { it.mark == null }.forEach { repo.mark(it.staff.id, day.value, Mark.PRESENT) } }
}

// ---------------------------------------------------------------- staff list

data class StaffCard(val staff: Staff, val month: MonthSummary, val balance: Long)

data class StaffListState(val loading: Boolean = true, val month: YearMonth = YearMonth.of(2000, 1), val active: List<StaffCard> = emptyList(), val left: List<StaffCard> = emptyList()) {
    val totalOwed: Long get() = (active + left).sumOf { it.balance.coerceAtLeast(0) }
    val monthEarned: Long get() = active.sumOf { it.month.earnedPaise + it.month.addedPaise }
}

class StaffListViewModel(repo: StaffRepository, private val clock: Clock) : ViewModel() {
    val state: StateFlow<StaffListState> = combine(repo.staff, repo.attendance, repo.entries) { s, a, e ->
        val today = LocalDate.now(clock); val m = YearMonth.from(today)
        val cards = s.map { StaffCard(it, Payroll.month(it, m, a, e, today), Payroll.balance(it, a, e, today)) }
        StaffListState(false, m, cards.filter { it.staff.active }, cards.filter { !it.staff.active && it.balance != 0L })
    }.stateIn(viewModelScope, WhileSubscribed, StaffListState())
}

// ---------------------------------------------------------------- one staff member

data class StaffState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val staff: Staff? = null,
    val month: YearMonth = YearMonth.of(2000, 1),
    val summary: MonthSummary? = null,
    val marks: Map<LocalDate, Mark> = emptyMap(),
    val entries: List<Entry> = emptyList(),
    val balance: Long = 0,
    val canGoNext: Boolean = false,
)

class StaffViewModel(private val repo: StaffRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<StaffState> = combine(repo.staff, repo.attendance, repo.entries, month) { s, a, e, m ->
        val today = LocalDate.now(clock)
        val st = s.firstOrNull { it.id == id }
        StaffState(
            false, today, st, m, st?.let { Payroll.month(it, m, a, e, today) },
            a.filter { it.staffId == id && YearMonth.from(it.date) == m }.associate { it.date to it.mark },
            e.filter { it.staffId == id && YearMonth.from(it.date) == m },
            st?.let { Payroll.balance(it, a, e, today) } ?: 0, m < YearMonth.now(clock),
        )
    }.stateIn(viewModelScope, WhileSubscribed, StaffState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
    fun mark(day: LocalDate, m: Mark?) = viewModelScope.launch { if (day <= LocalDate.now(clock)) repo.mark(id, day, m) }

    suspend fun saveEntry(existing: Entry?, kind: EntryKind, amountInput: String, date: LocalDate, note: String): Boolean {
        val amount = Money.parseToPaise(amountInput) ?: return false
        if (date > LocalDate.now(clock)) return false
        repo.saveEntry(Entry(existing?.id ?: 0, id, kind, date, amount, Validation.cleanText(note, Validation.NOTE_MAX)))
        return true
    }

    fun deleteEntry(e: Entry) = viewModelScope.launch { repo.deleteEntry(e.id) }
    fun deleteStaff() = viewModelScope.launch { repo.deleteStaff(id) }
}

// ---------------------------------------------------------------- staff edit

data class StaffEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val phone: String = "", val role: String = "", val payType: PayType = PayType.MONTHLY, val rate: String = "",
    val joined: LocalDate = LocalDate.MIN, val left: Boolean = false, val leftOn: LocalDate = LocalDate.MIN, val note: String = "",
    val nameError: Boolean = false, val phoneError: Boolean = false, val rateError: Boolean = false, val savedId: Long? = null,
)

class StaffEditViewModel(private val repo: StaffRepository, clock: Clock, private val id: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(StaffEditState(joined = today.withDayOfMonth(1), leftOn = today))
    val state: StateFlow<StaffEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val s = if (id > 0) repo.staff(id) else null
            _s.update {
                if (s == null) it.copy(loading = false)
                else it.copy(loading = false, isEdit = true, name = s.name, phone = s.phone, role = s.role, payType = s.payType,
                    rate = Money.toEditable(s.ratePaise), joined = s.joinDate, left = s.leftDate != null, leftOn = s.leftDate ?: today, note = s.note)
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(16), phoneError = false) }
    fun setRole(v: String) = _s.update { it.copy(role = v.take(Validation.ROLE_MAX)) }
    fun setPayType(t: PayType) = _s.update { it.copy(payType = t) }
    fun setRate(v: String) = _s.update { it.copy(rate = v, rateError = false) }
    fun setJoined(d: LocalDate) = _s.update { it.copy(joined = d) }
    fun setLeft(v: Boolean) = _s.update { it.copy(left = v) }
    fun setLeftOn(d: LocalDate) = _s.update { it.copy(leftOn = d) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val phone = Validation.cleanPhone(s.phone)
        val rate = Money.parseToPaise(s.rate)
        if (name.isEmpty() || !Validation.phoneOk(phone) || rate == null) {
            _s.update { it.copy(nameError = name.isEmpty(), phoneError = !Validation.phoneOk(phone), rateError = rate == null) }; return@launch
        }
        val saved = repo.saveStaff(Staff(if (id > 0) id else 0, name, phone, Validation.cleanText(s.role, Validation.ROLE_MAX), s.payType, rate,
            s.joined, if (s.left) maxOf(s.leftOn, s.joined) else null, Validation.cleanText(s.note, Validation.NOTE_MAX)))
        _s.update { it.copy(savedId = saved) }
    }
}
