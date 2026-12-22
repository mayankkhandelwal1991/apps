package com.mayank.paisatrack.ui

import com.mayank.paisatrack.data.ItemName
import com.mayank.paisatrack.domain.CustomCategories

import com.mayank.paisatrack.data.CategoryStore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.paisatrack.data.ExpenseRepository
import com.mayank.paisatrack.data.prefs.PreferenceStore
import com.mayank.paisatrack.data.prefs.Prefs
import com.mayank.paisatrack.domain.BudgetStatus
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.CategoryShare
import com.mayank.paisatrack.domain.Csv
import com.mayank.paisatrack.domain.DayGroup
import com.mayank.paisatrack.domain.Money
import com.mayank.paisatrack.domain.MonthSummary
import com.mayank.paisatrack.domain.PayMode
import com.mayank.paisatrack.domain.Periods
import com.mayank.paisatrack.domain.Reports
import com.mayank.paisatrack.domain.Txn
import com.mayank.paisatrack.domain.TxnType
import com.mayank.paisatrack.domain.Validation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

private val WhileSubscribed = SharingStarted.WhileSubscribed(5_000)

// ---------------------------------------------------------------- root

class RootViewModel(private val prefs: PreferenceStore) : ViewModel() {
    /** null while loading. */
    val prefsState: StateFlow<Prefs?> = prefs.prefs.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    fun finishOnboarding() = viewModelScope.launch { prefs.setOnboarded() }
}

// ---------------------------------------------------------------- home

data class HomeState(
    val loading: Boolean = true,
    val month: YearMonth,
    val isCurrentMonth: Boolean = true,
    val summary: MonthSummary,
    val budget: BudgetStatus? = null,
    val perDay: Long = 0,
    val daysLeft: Int = 0,
    val topCategories: List<CategoryShare> = emptyList(),
    val recent: List<Txn> = emptyList(),
    val showMember: Boolean = false,
    val hasAnyEntry: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val repo: ExpenseRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val zone: ZoneId get() = clock.zone
    private val today get() = LocalDate.now(clock)
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<HomeState> = month.flatMapLatest { m ->
        combine(repo.observeRange(Periods.monthRange(m, zone)), repo.observeBudgets(), prefs.prefs, repo.observeCount()) { txns, budgets, p, count ->
            val (total, _) = Reports.budgetStatus(budgets, txns)
            val daysLeft = Periods.daysLeft(m, today)
            HomeState(
                loading = false, month = m, isCurrentMonth = m == YearMonth.now(clock),
                summary = Reports.summary(m, txns),
                budget = total, daysLeft = daysLeft,
                perDay = total?.let { Reports.perDayAllowance(it, daysLeft) } ?: 0,
                topCategories = Reports.byCategory(txns).take(5),
                recent = txns.take(6),
                showMember = p.members.isNotEmpty(),
                hasAnyEntry = count > 0,
            )
        }
    }.stateIn(viewModelScope, WhileSubscribed, HomeState(month = month.value, summary = MonthSummary(month.value, 0, 0)))

    fun setMonth(m: YearMonth) { if (!m.isAfter(YearMonth.now(clock))) month.value = m }
}

// ---------------------------------------------------------------- history

enum class TypeFilter { ALL, EXPENSE, INCOME }

data class HistoryState(
    val loading: Boolean = true,
    val month: YearMonth,
    val isCurrentMonth: Boolean = true,
    val query: String = "",
    val filter: TypeFilter = TypeFilter.ALL,
    val days: List<DayGroup> = emptyList(),
    val totalShown: Long = 0,
    val showMember: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val repo: ExpenseRepository, prefs: PreferenceStore, private val clock: Clock,
    private val labelOf: (Category) -> String,
) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(TypeFilter.ALL)

    val state: StateFlow<HistoryState> = month.flatMapLatest { m ->
        combine(repo.observeRange(Periods.monthRange(m, clock.zone)), query, filter, prefs.prefs) { txns, q, f, p ->
            val typed = when (f) {
                TypeFilter.ALL -> txns
                TypeFilter.EXPENSE -> txns.filter { it.type == TxnType.EXPENSE }
                TypeFilter.INCOME -> txns.filter { it.type == TxnType.INCOME }
            }
            val shown = Reports.search(typed, q, labelOf)
            HistoryState(
                loading = false, month = m, isCurrentMonth = m == YearMonth.now(clock), query = q, filter = f,
                days = Reports.groupByDay(shown, clock.zone),
                totalShown = shown.sumOf { if (it.type == TxnType.EXPENSE) -it.amountPaise else it.amountPaise },
                showMember = p.members.isNotEmpty(),
            )
        }
    }.stateIn(viewModelScope, WhileSubscribed, HistoryState(month = month.value))

    fun setMonth(m: YearMonth) { if (!m.isAfter(YearMonth.now(clock))) month.value = m }
    fun setQuery(q: String) { query.value = q.take(40) }
    fun setFilter(f: TypeFilter) { filter.value = f }
}

// ---------------------------------------------------------------- add / edit entry

enum class EntryError { AMOUNT, CATEGORY, FUTURE_DATE }

data class EntryState(
    val loading: Boolean = true,
    val id: Long = 0,
    val type: TxnType = TxnType.EXPENSE,
    val amount: String = "",
    val category: Category? = null,
    val mode: PayMode = PayMode.UPI,
    val member: String = "",
    val members: List<String> = emptyList(),
    val date: LocalDate,
    val today: LocalDate = date,
    val note: String = "",
    val error: EntryError? = null,
    val saved: Boolean = false,
    val deleted: Boolean = false,
    /** Categories to pick from (built-in and the user's own) for [type]. */
    val categories: List<Category> = Category.of(type),
    /** Item names typed before for [type], most used first. */
    val itemNames: List<ItemName> = emptyList(),
) {
    val isEdit get() = id != 0L

    /** Up to 8 past item names that match what is typed (or the most used ones while the field is empty). */
    val suggestions: List<ItemName>
        get() {
            val q = note.trim()
            val pool = if (q.isEmpty() && category != null) itemNames.filter { it.category == category }.ifEmpty { itemNames } else itemNames
            return pool.asSequence()
                .filter { q.isEmpty() || (it.name.contains(q, ignoreCase = true) && !it.name.equals(q, ignoreCase = true)) }
                .sortedByDescending { if (q.isNotEmpty() && it.name.startsWith(q, ignoreCase = true)) 1 else 0 }
                .take(8).toList()
        }
}

class EntryViewModel(
    private val repo: ExpenseRepository, private val prefs: PreferenceStore, private val clock: Clock,
    private val editId: Long, startType: TxnType, private val categoryStore: CategoryStore,
) : ViewModel() {
    private val _state = MutableStateFlow(EntryState(type = startType, date = LocalDate.now(clock), today = LocalDate.now(clock)))
    val state: StateFlow<EntryState> = _state.asStateFlow()
    private var originalTime: LocalTime? = null

    init {
        viewModelScope.launch {
            val members = prefs.prefs.first().members
            val existing = if (editId != 0L) repo.get(editId) else null
            _state.update { s ->
                if (existing == null) s.copy(loading = false, members = members)
                else {
                    val at = java.time.Instant.ofEpochMilli(existing.dateMillis).atZone(clock.zone)
                    originalTime = at.toLocalTime()
                    s.copy(
                        loading = false, id = existing.id, type = existing.type,
                        amount = Money.toEditable(existing.amountPaise), category = existing.category,
                        mode = existing.mode, member = existing.member,
                        members = (members + existing.member).filter { it.isNotEmpty() }.distinct(),
                        date = at.toLocalDate(), note = existing.note,
                    )
                }
            }
            loadNames()
        }
        viewModelScope.launch {
            categoryStore.changes.collect { _state.update { s -> s.copy(categories = Category.of(s.type)) } }
        }
    }

    private suspend fun loadNames() {
        val type = _state.value.type
        val names = repo.itemNames(type)
        _state.update { if (it.type == type) it.copy(itemNames = names) else it }
    }

    /** A past item name was tapped: use it, and its usual category when none is chosen yet. */
    fun pickName(n: ItemName) = _state.update {
        it.copy(
            note = n.name.take(Validation.NOTE_MAX),
            category = it.category ?: n.category?.takeIf { c -> c.type == it.type && c in it.categories },
            error = if (it.error == EntryError.CATEGORY && n.category != null) null else it.error,
        )
    }

    /** Adds the user's own category for the current type and selects it. Null = added; else the problem. */
    fun addCategory(name: String, emoji: String): CategoryStore.Problem? {
        val r = categoryStore.add(name, _state.value.type, emoji)
        r.onSuccess { c -> _state.update { it.copy(categories = Category.of(it.type), category = c, error = null) } }
        return (r.exceptionOrNull() as? CategoryStore.Failure)?.problem
    }

    fun setType(t: TxnType) {
        if (_state.value.type == t) return
        _state.update { it.copy(type = t, category = null, error = null, categories = Category.of(t), itemNames = emptyList()) }
        viewModelScope.launch { loadNames() }
    }
    fun setAmount(v: String) = _state.update { it.copy(amount = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(13), error = null) }
    fun setCategory(c: Category) = _state.update { it.copy(category = c, error = if (it.error == EntryError.CATEGORY) null else it.error) }
    fun setMode(m: PayMode) = _state.update { it.copy(mode = m) }
    fun setMember(m: String) = _state.update { it.copy(member = m) }
    fun setDate(d: LocalDate) = _state.update { it.copy(date = d, error = null) }
    fun setNote(n: String) = _state.update { it.copy(note = n.take(Validation.NOTE_MAX)) }

    fun save() {
        val s = _state.value
        val paise = Money.parseToPaise(s.amount)
        val err = when {
            paise == null -> EntryError.AMOUNT
            s.category == null || s.category.type != s.type -> EntryError.CATEGORY
            s.date.isAfter(LocalDate.now(clock)) -> EntryError.FUTURE_DATE
            else -> null
        }
        if (err != null) { _state.update { it.copy(error = err) }; return }
        // New entries for today keep the current time; other days keep the original (or noon) so ordering is stable.
        val time = when {
            originalTime != null -> originalTime!!
            s.date == LocalDate.now(clock) -> LocalTime.now(clock)
            else -> LocalTime.NOON
        }
        val millis = s.date.atTime(time).atZone(clock.zone).toInstant().toEpochMilli()
        viewModelScope.launch {
            repo.save(Txn(s.id, s.type, paise!!, s.category!!, Validation.cleanNote(s.note), millis, s.mode, s.member))
            _state.update { it.copy(saved = true) }
        }
    }

    fun delete() {
        val id = _state.value.id
        if (id == 0L) return
        viewModelScope.launch { repo.delete(id); _state.update { it.copy(deleted = true) } }
    }
}

// ---------------------------------------------------------------- budgets

data class CategoryBudgetRow(val category: Category, val limit: Long?, val spent: Long)

data class BudgetState(
    val loading: Boolean = true,
    val month: YearMonth,
    val total: BudgetStatus? = null,
    val spentTotal: Long = 0,
    val daysLeft: Int = 0,
    val perDay: Long = 0,
    val rows: List<CategoryBudgetRow> = emptyList(),
)

class BudgetViewModel(private val repo: ExpenseRepository, private val clock: Clock) : ViewModel() {
    private val month = YearMonth.now(clock)

    val state: StateFlow<BudgetState> = combine(repo.observeRange(Periods.monthRange(month, clock.zone)), repo.observeBudgets()) { txns, budgets ->
        val (total, per) = Reports.budgetStatus(budgets, txns)
        val spentBy = txns.filter { it.type == TxnType.EXPENSE }.groupBy { it.category }.mapValues { (_, l) -> l.sumOf { it.amountPaise } }
        val days = Periods.daysLeft(month, LocalDate.now(clock))
        BudgetState(
            loading = false, month = month, total = total,
            spentTotal = spentBy.values.sum(), daysLeft = days,
            perDay = total?.let { Reports.perDayAllowance(it, days) } ?: 0,
            rows = Category.of(TxnType.EXPENSE).map { c -> CategoryBudgetRow(c, per[c]?.limit, spentBy[c] ?: 0) }
                .sortedWith(compareByDescending<CategoryBudgetRow> { it.limit != null }.thenByDescending { it.spent }.thenBy { it.category.ordinal }),
        )
    }.stateIn(viewModelScope, WhileSubscribed, BudgetState(month = month))

    /** Returns false when [input] is not a valid amount; blank removes the budget. */
    fun setBudget(category: Category?, input: String): Boolean {
        val paise = if (input.isBlank()) null else Money.parseToPaise(input) ?: return false
        viewModelScope.launch { repo.setBudget(category, paise) }
        return true
    }
}

// ---------------------------------------------------------------- reports

data class ReportsState(
    val loading: Boolean = true,
    val month: YearMonth,
    val isCurrentMonth: Boolean = true,
    val trend: List<MonthSummary> = emptyList(),
    val summary: MonthSummary,
    val expenseShares: List<CategoryShare> = emptyList(),
    val incomeShares: List<CategoryShare> = emptyList(),
    val byMember: List<Pair<String, Long>> = emptyList(),
    val modeTotals: List<Pair<PayMode, Long>> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModel(private val repo: ExpenseRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<ReportsState> = month.flatMapLatest { m ->
        val range = Periods.monthRange(m.minusMonths(5), clock.zone).first until Periods.monthRange(m, clock.zone).last + 1
        combine(repo.observeRange(range), prefs.prefs) { txns, p ->
            val inMonth = txns.filter { Periods.monthOf(it.dateMillis, clock.zone) == m }
            ReportsState(
                loading = false, month = m, isCurrentMonth = m == YearMonth.now(clock),
                trend = Reports.trend(m, 6, txns, clock.zone),
                summary = Reports.summary(m, inMonth),
                expenseShares = Reports.byCategory(inMonth, TxnType.EXPENSE),
                incomeShares = Reports.byCategory(inMonth, TxnType.INCOME),
                byMember = if (p.members.isEmpty()) emptyList() else Reports.byMember(inMonth),
                modeTotals = inMonth.filter { it.type == TxnType.EXPENSE }.groupBy { it.mode }
                    .map { (k, l) -> k to l.sumOf { it.amountPaise } }.sortedByDescending { it.second },
            )
        }
    }.stateIn(viewModelScope, WhileSubscribed, ReportsState(month = month.value, summary = MonthSummary(month.value, 0, 0)))

    fun setMonth(m: YearMonth) { if (!m.isAfter(YearMonth.now(clock))) month.value = m }
}

// ---------------------------------------------------------------- settings

sealed interface SettingsEvent {
    data class Exported(val count: Int) : SettingsEvent
    data class Imported(val count: Int, val skipped: Int) : SettingsEvent
    data object ImportFailed : SettingsEvent
    data object MemberInvalid : SettingsEvent
}

data class SettingsState(
    val members: List<String> = emptyList(), val entryCount: Int = 0, val event: SettingsEvent? = null,
    /** The user's own categories. */
    val categories: List<Category> = emptyList(),
)

class SettingsViewModel(
    private val repo: ExpenseRepository, private val prefs: PreferenceStore, private val clock: Clock,
    private val categoryStore: CategoryStore,
) : ViewModel() {
    private val event = MutableStateFlow<SettingsEvent?>(null)

    val state: StateFlow<SettingsState> = combine(prefs.prefs, repo.observeCount(), event, categoryStore.changes) { p, c, e, _ ->
        SettingsState(p.members, c, e, categoryStore.list)
    }.stateIn(viewModelScope, WhileSubscribed, SettingsState())

    fun addCategory(name: String, type: TxnType, emoji: String): CategoryStore.Problem? =
        (categoryStore.add(name, type, emoji).exceptionOrNull() as? CategoryStore.Failure)?.problem

    fun editCategory(c: Category, name: String, emoji: String): CategoryStore.Problem? =
        if (categoryStore.edit(c, name, emoji)) null
        else if (CustomCategories.cleanName(name) == null) CategoryStore.Problem.NAME else CategoryStore.Problem.DUPLICATE

    /** Moves the category's entries to "Other", then removes it. */
    fun deleteCategory(c: Category) = viewModelScope.launch {
        repo.recategorize(c, Category.other(c.type))
        categoryStore.remove(c)
    }

    fun consumeEvent() { event.value = null }

    fun addMember(name: String) = viewModelScope.launch {
        val clean = Validation.cleanMember(name)
        val current = prefs.prefs.first().members
        if (clean == null || current.any { it.equals(clean, ignoreCase = true) } || current.size >= Validation.MEMBERS_MAX) {
            event.value = SettingsEvent.MemberInvalid; return@launch
        }
        prefs.setMembers(current + clean)
    }

    fun renameMember(old: String, new: String) = viewModelScope.launch {
        val clean = Validation.cleanMember(new)
        val current = prefs.prefs.first().members
        if (clean == null || current.any { it != old && it.equals(clean, ignoreCase = true) }) { event.value = SettingsEvent.MemberInvalid; return@launch }
        prefs.setMembers(current.map { if (it == old) clean else it })
        repo.renameMember(old, clean)
    }

    /** Removing a member keeps their entries; they are shown under the owner ("Me"). */
    fun removeMember(name: String) = viewModelScope.launch {
        prefs.setMembers(prefs.prefs.first().members - name)
        repo.renameMember(name, "")
    }

    suspend fun exportCsv(): String {
        val (txns, budgets) = repo.snapshot()
        event.value = SettingsEvent.Exported(txns.size)
        return Csv.write(txns, budgets, clock.zone)
    }

    /** Replaces everything with the backup. Members found in the file are added to the member list. */
    fun importCsv(text: String) = viewModelScope.launch {
        val parsed = runCatching { Csv.parse(text, clock.zone) }.getOrNull()
        if (parsed == null) { event.value = SettingsEvent.ImportFailed; return@launch }
        // The backup's own categories first, so its entries keep them.
        categoryStore.merge(parsed.categories)
        repo.replaceAll(parsed.txns, parsed.budgets)
        val found = parsed.txns.map { it.member }.filter { it.isNotEmpty() }.distinct()
        val merged = (prefs.prefs.first().members + found).distinctBy { it.lowercase() }.take(Validation.MEMBERS_MAX)
        prefs.setMembers(merged)
        event.value = SettingsEvent.Imported(parsed.txns.size, parsed.skippedLines)
    }
}

