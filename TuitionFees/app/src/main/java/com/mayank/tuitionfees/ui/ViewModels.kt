package com.mayank.tuitionfees.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.tuitionfees.data.TuitionRepository
import com.mayank.tuitionfees.data.prefs.PreferenceStore
import com.mayank.tuitionfees.domain.Attendance
import com.mayank.tuitionfees.domain.Batch
import com.mayank.tuitionfees.domain.Fee
import com.mayank.tuitionfees.domain.FeeStatus
import com.mayank.tuitionfees.domain.Fees
import com.mayank.tuitionfees.domain.Money
import com.mayank.tuitionfees.domain.MonthFee
import com.mayank.tuitionfees.domain.PayMode
import com.mayank.tuitionfees.domain.Payment
import com.mayank.tuitionfees.domain.Student
import com.mayank.tuitionfees.domain.StudentCard
import com.mayank.tuitionfees.domain.Validation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

// ---------------------------------------------------------------- classes (home): attendance

data class Mark(val student: Student, val present: Boolean?)
data class BatchClass(val batch: Batch?, val marks: List<Mark>) {
    val present: Int get() = marks.count { it.present == true }
    val absent: Int get() = marks.count { it.present == false }
}

data class ClassesState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val date: LocalDate = LocalDate.MIN, val showAll: Boolean = false,
    val classes: List<BatchClass> = emptyList(), val hiddenCount: Int = 0, val hasStudents: Boolean = false, val remindersOn: Boolean = true,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ClassesViewModel(private val repo: TuitionRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val date = MutableStateFlow(LocalDate.now(clock))
    private val showAll = MutableStateFlow(false)
    private val marks = date.flatMapLatest { d -> repo.attendance(d, d) }

    val state: StateFlow<ClassesState> = combine(combine(repo.batches, repo.students, marks) { b, s, a -> Triple(b, s, a) }, prefs.prefs, date, showAll) { (b, s, a), pr, d, all ->
        val att = a.associate { it.studentId to it.present }
        val active = s.filter { it.activeOn(d) }
        val groups = b.map { bt -> BatchClass(bt, active.filter { it.batchId == bt.id }.map { Mark(it, att[it.id]) }) }.filter { it.marks.isNotEmpty() } +
            listOfNotNull(active.filter { it.batchId == null || b.none { x -> x.id == it.batchId } }.takeIf { it.isNotEmpty() }?.let { l -> BatchClass(null, l.map { Mark(it, att[it.id]) }) })
        val meeting = groups.filter { it.batch == null || it.batch.meetsOn(d.dayOfWeek) || it.marks.any { m -> m.present != null } }
        ClassesState(false, LocalDate.now(clock), d, all, if (all) groups else meeting, groups.size - meeting.size, s.isNotEmpty(), pr.remindersOn)
    }.stateIn(viewModelScope, WhileSubscribed, ClassesState())

    fun setDate(d: LocalDate) { if (d <= LocalDate.now(clock)) date.value = d }
    fun setShowAll(v: Boolean) { showAll.value = v }
    /** Tap cycles: not marked → present → absent → present. */
    fun mark(m: Mark, present: Boolean?) = viewModelScope.launch { repo.mark(m.student.id, date.value, present) }
    fun markAll(c: BatchClass, present: Boolean) = viewModelScope.launch { repo.markAll(c.marks.filter { it.present == null }.map { it.student.id }, date.value, present) }
}

// ---------------------------------------------------------------- fees

enum class FeeFilter { DUE, PAID, ALL }

data class FeeRow(val card: StudentCard, val month: MonthFee)

data class FeesState(
    val loading: Boolean = true, val month: YearMonth = YearMonth.of(2000, 1), val canGoNext: Boolean = false, val filter: FeeFilter = FeeFilter.DUE,
    val rows: List<FeeRow> = emptyList(), val expected: Long = 0, val collected: Long = 0, val dueCount: Int = 0, val paidCount: Int = 0,
    val oldDues: Long = 0, val receivedOn: Long = 0,
) {
    val pending: Long get() = (expected - collected).coerceAtLeast(0)
}

class FeesViewModel(repo: TuitionRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))
    private val filter = MutableStateFlow(FeeFilter.DUE)

    val state: StateFlow<FeesState> = combine(repo.students, repo.batches, repo.fees, repo.payments, combine(month, filter) { m, f -> m to f }) { s, b, f, p, (m, fl) ->
        val today = LocalDate.now(clock)
        val cards = Fees.cards(s, b, f, p, today)
        val inMonth = cards.filter { it.student.activeIn(m) }.mapNotNull { c -> c.inMonth(m)?.let { FeeRow(c, it) } }
        val rows = inMonth.filter {
            when (fl) { FeeFilter.DUE -> it.month.due > 0; FeeFilter.PAID -> it.month.status == FeeStatus.PAID; FeeFilter.ALL -> true }
        }.sortedWith(compareByDescending<FeeRow> { it.month.due }.thenBy { it.card.student.name.lowercase() })
        FeesState(
            false, m, m < YearMonth.now(clock), fl, rows, inMonth.sumOf { it.month.fee }, inMonth.sumOf { minOf(it.month.paid, it.month.fee) },
            inMonth.count { it.month.due > 0 }, inMonth.count { it.month.status == FeeStatus.PAID },
            cards.sumOf { c -> c.months.filter { it.month < m }.sumOf { it.due } }, p.filter { YearMonth.from(it.date) == m }.sumOf { it.amountPaise },
        )
    }.stateIn(viewModelScope, WhileSubscribed, FeesState())

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock).plusMonths(1)) month.value = m }
    fun setFilter(f: FeeFilter) { filter.value = f }
}

// ---------------------------------------------------------------- students

data class StudentsState(
    val loading: Boolean = true, val query: String = "", val groups: List<Pair<Batch?, List<StudentCard>>> = emptyList(),
    val left: List<StudentCard> = emptyList(), val hasStudents: Boolean = false, val hasBatches: Boolean = false, val totalDue: Long = 0,
)

class StudentsViewModel(repo: TuitionRepository, private val clock: Clock) : ViewModel() {
    private val query = MutableStateFlow("")

    val state: StateFlow<StudentsState> = combine(repo.students, repo.batches, repo.fees, repo.payments, query) { s, b, f, p, q ->
        val cards = Fees.cards(s, b, f, p, LocalDate.now(clock))
        val needle = q.trim().lowercase()
        val shown = cards.filter {
            needle.isEmpty() || it.student.name.lowercase().contains(needle) || it.student.parent.lowercase().contains(needle) ||
                (needle.count(Char::isDigit) >= 3 && it.student.phone.contains(needle.filter(Char::isDigit)))
        }
        val current = shown.filter { it.student.left == null }
        val groups = b.map { bt -> bt as Batch? to current.filter { it.batch?.id == bt.id } }.filter { it.second.isNotEmpty() } +
            listOfNotNull(current.filter { it.batch == null }.takeIf { it.isNotEmpty() }?.let { null as Batch? to it })
        StudentsState(false, q, groups, shown.filter { it.student.left != null }, s.isNotEmpty(), b.isNotEmpty(), cards.sumOf { it.due })
    }.stateIn(viewModelScope, WhileSubscribed, StudentsState())

    fun setQuery(v: String) { query.value = v.take(40) }
}

// ---------------------------------------------------------------- one student

data class StudentState(
    val loading: Boolean = true, val today: LocalDate = LocalDate.MIN, val card: StudentCard? = null,
    val payments: List<Payment> = emptyList(), val attendance: List<Attendance> = emptyList(),
) {
    fun presentIn(m: YearMonth) = attendance.count { it.present && YearMonth.from(it.date) == m }
    fun absentIn(m: YearMonth) = attendance.filter { !it.present && YearMonth.from(it.date) == m }.map { it.date }.sorted()
}

class StudentViewModel(private val repo: TuitionRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<StudentState> = combine(repo.students, repo.batches, repo.fees, repo.payments, repo.attendanceOf(id)) { s, b, f, p, a ->
        val today = LocalDate.now(clock)
        val me = s.firstOrNull { it.id == id } ?: return@combine StudentState(false, today)
        val pays = p.filter { it.studentId == id }
        StudentState(false, today, Fees.cards(listOf(me), b, f.filter { it.studentId == id }, pays, today).first(), pays, a)
    }.stateIn(viewModelScope, WhileSubscribed, StudentState())

    /** False if the amount or date is not valid. */
    fun savePayment(existing: Payment?, month: YearMonth, amount: String, date: LocalDate, mode: PayMode, note: String): Boolean {
        val a = Money.parseToPaise(amount) ?: return false
        if (date > LocalDate.now(clock)) return false
        viewModelScope.launch { repo.savePayment(Payment(existing?.id ?: 0, id, month, date, a, mode, Validation.cleanText(note, Validation.NOTE_MAX))) }
        return true
    }

    fun deletePayment(p: Payment) = viewModelScope.launch { repo.deletePayment(p.id) }
    fun deleteStudent() = viewModelScope.launch { repo.deleteStudent(id) }

    /** Marks the student as left at the end of this month (no more fees after it), or brings them back. */
    fun setLeft(left: Boolean) = viewModelScope.launch {
        val s = repo.student(id) ?: return@launch
        repo.updateStudent(s.copy(left = if (left) LocalDate.now(clock) else null), null)
    }
}

// ---------------------------------------------------------------- add / edit student

data class StudentEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val name: String = "", val parent: String = "", val phone: String = "", val batchId: Long? = null, val note: String = "", val joined: LocalDate = LocalDate.MIN,
    val fee: String = "", val oldFee: Long = 0, val feeFrom: YearMonth = YearMonth.of(2000, 1), val batches: List<Batch> = emptyList(),
    val nameError: Boolean = false, val phoneError: Boolean = false, val feeError: Boolean = false,
    val savedId: Long? = null,
) {
    val feeChanged: Boolean get() = isEdit && (if (fee.isBlank()) 0L else Money.parseToPaise(fee))?.let { it != oldFee } == true
}

class StudentEditViewModel(private val repo: TuitionRepository, private val clock: Clock, private val id: Long, private val batchHint: Long) : ViewModel() {
    private val today = LocalDate.now(clock)
    private val _s = MutableStateFlow(StudentEditState(joined = today, feeFrom = YearMonth.from(today)))
    val state: StateFlow<StudentEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val batches = repo.batches.first()
            val s = if (id > 0) repo.student(id) else null
            launch { repo.batches.collect { l -> _s.update { it.copy(batches = l) } } }
            if (s == null) {
                val b = batches.firstOrNull { it.id == batchHint } ?: batches.singleOrNull()
                _s.update { it.copy(loading = false, batches = batches, batchId = b?.id, fee = b?.feePaise?.takeIf { f -> f > 0 }?.let(Money::toEditable).orEmpty()) }
                return@launch
            }
            val fee = Fees.feeFor(repo.feesOf(id), YearMonth.from(today))
            _s.update {
                it.copy(loading = false, isEdit = true, name = s.name, parent = s.parent, phone = s.phone, batchId = s.batchId, note = s.note, joined = s.joined,
                    fee = if (fee > 0) Money.toEditable(fee) else "", oldFee = fee, batches = batches)
            }
        }
    }

    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setParent(v: String) = _s.update { it.copy(parent = v.take(Validation.NAME_MAX)) }
    fun setPhone(v: String) = _s.update { it.copy(phone = v.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18), phoneError = false) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }
    fun setJoined(d: LocalDate) = _s.update { it.copy(joined = d) }
    fun setFee(v: String) = _s.update { it.copy(fee = v, feeError = false) }
    fun setFeeFrom(m: YearMonth) = _s.update { it.copy(feeFrom = m) }
    fun setBatch(b: Batch?) = _s.update {
        it.copy(batchId = b?.id, fee = if (!it.isEdit && it.fee.isBlank() && b != null && b.feePaise > 0) Money.toEditable(b.feePaise) else it.fee)
    }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val phone = Validation.cleanPhone(s.phone)
        val fee = if (s.fee.isBlank()) 0L else Money.parseToPaise(s.fee)
        if (name.isEmpty() || !Validation.phoneOk(phone) || fee == null) {
            _s.update { it.copy(nameError = name.isEmpty(), phoneError = !Validation.phoneOk(phone), feeError = fee == null) }
            return@launch
        }
        val old = if (id > 0) repo.student(id) else null
        val st = Student(if (id > 0) id else 0, name, Validation.cleanText(s.parent, Validation.NAME_MAX), phone, s.batchId,
            Validation.cleanText(s.note, Validation.NOTE_MAX), s.joined, old?.left)
        val saved = if (id > 0) {
            repo.updateStudent(st, if (fee != s.oldFee) Fee(0, id, maxOf(s.feeFrom, YearMonth.from(s.joined)), fee) else null); id
        } else repo.addStudent(st, fee)
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- batches

class BatchesViewModel(private val repo: TuitionRepository) : ViewModel() {
    val batches: StateFlow<List<Batch>?> = repo.batches.stateIn(viewModelScope, WhileSubscribed, null)

    /** False if the name, days or fee is not valid. */
    fun save(existing: Batch?, name: String, days: Int, time: LocalTime?, fee: String): Boolean {
        val n = Validation.cleanText(name, Validation.BATCH_MAX)
        val f = if (fee.isBlank()) 0L else Money.parseToPaise(fee)
        if (n.isEmpty() || f == null || days == 0) return false
        viewModelScope.launch { repo.saveBatch(Batch(existing?.id ?: 0, n, days, time, f)) }
        return true
    }

    fun delete(b: Batch) = viewModelScope.launch { repo.deleteBatch(b.id) }
}
