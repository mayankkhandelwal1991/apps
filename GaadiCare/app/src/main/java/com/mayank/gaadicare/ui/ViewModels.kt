package com.mayank.gaadicare.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.gaadicare.data.GarageRepository
import com.mayank.gaadicare.data.prefs.PreferenceStore
import com.mayank.gaadicare.domain.DueItem
import com.mayank.gaadicare.domain.LogEntry
import com.mayank.gaadicare.domain.LogKind
import com.mayank.gaadicare.domain.Mileage
import com.mayank.gaadicare.domain.Money
import com.mayank.gaadicare.domain.Renewal
import com.mayank.gaadicare.domain.RenewalKind
import com.mayank.gaadicare.domain.Rules
import com.mayank.gaadicare.domain.Validation
import com.mayank.gaadicare.domain.Vehicle
import com.mayank.gaadicare.domain.VehicleType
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

// ---------------------------------------------------------------- garage (home)

data class VehicleCard(val vehicle: Vehicle, val next: DueItem?, val km: Long?)

data class GarageState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val due: List<DueItem> = emptyList(),
    val cards: List<VehicleCard> = emptyList(),
    val spentThisMonth: Long = 0,
    val remindersOn: Boolean = true,
) {
    /** Renewals overdue or due within 30 days. */
    val upcoming: List<DueItem> get() = due.filter { it.days <= 30 || (it.kmLeft != null && it.kmLeft <= Rules.KM_WARNING) }
}

class GarageViewModel(repo: GarageRepository, prefs: PreferenceStore, private val clock: Clock) : ViewModel() {
    val state: StateFlow<GarageState> = combine(repo.vehicles, repo.renewals, repo.logs, prefs.prefs) { v, r, l, p ->
        val today = LocalDate.now(clock)
        val month = YearMonth.from(today)
        val due = Rules.dueItems(v, r, today)
        GarageState(
            loading = false, today = today, due = due,
            cards = v.map { veh -> VehicleCard(veh, due.firstOrNull { it.vehicle.id == veh.id }, Rules.latestKm(veh, l)) },
            spentThisMonth = l.filter { YearMonth.from(it.date) == month }.sumOf { it.amountPaise },
            remindersOn = p.remindersOn,
        )
    }.stateIn(viewModelScope, WhileSubscribed, GarageState())
}

// ---------------------------------------------------------------- one vehicle

data class VehicleState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.MIN,
    val vehicle: Vehicle? = null,
    val due: List<DueItem> = emptyList(),
    val logs: List<LogEntry> = emptyList(),
    val km: Long? = null,
    val mileage: Mileage? = null,
    val spentThisYear: Long = 0,
)

class VehicleViewModel(private val repo: GarageRepository, private val clock: Clock, private val id: Long) : ViewModel() {
    val state: StateFlow<VehicleState> = combine(repo.vehicles, repo.renewals, repo.logs) { v, r, l ->
        val today = LocalDate.now(clock)
        val veh = v.firstOrNull { it.id == id }
        val logs = l.filter { it.vehicleId == id }
        VehicleState(
            loading = false, today = today, vehicle = veh,
            due = if (veh == null) emptyList() else Rules.dueItems(listOf(veh), r, today),
            logs = logs, km = veh?.let { Rules.latestKm(it, l) }, mileage = Rules.mileage(logs),
            spentThisYear = logs.filter { it.date.year == today.year }.sumOf { it.amountPaise },
        )
    }.stateIn(viewModelScope, WhileSubscribed, VehicleState())

    /**
     * Renewed: moves [r] to [newDue]; when an amount is given, records it as an expense on [paidOn].
     * Returns false when the amount or km is not valid.
     */
    suspend fun renew(r: Renewal, newDue: LocalDate, amountInput: String, kmInput: String, newDueKmInput: String): Boolean {
        val amount = if (amountInput.isBlank()) null else Money.parseToPaise(amountInput) ?: return false
        val km = if (kmInput.isBlank()) null else Validation.parseKm(kmInput) ?: return false
        val dueKm = if (newDueKmInput.isBlank()) null else Validation.parseKm(newDueKmInput) ?: return false
        val today = LocalDate.now(clock)
        val log = amount?.let { LogEntry(0, r.vehicleId, r.kind.logKind(), today, it, km, null, "") }
        repo.renew(r.copy(dueDate = newDue, dueKm = dueKm), log)
        if (km != null) repo.vehicle(r.vehicleId)?.let { v -> if ((v.odometerKm ?: 0) < km) repo.saveVehicle(v.copy(odometerKm = km)) }
        return true
    }

    fun deleteVehicle() = viewModelScope.launch { repo.deleteVehicle(id) }
}

// ---------------------------------------------------------------- vehicle edit

data class VehicleEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val type: VehicleType = VehicleType.CAR, val name: String = "", val reg: String = "", val km: String = "", val note: String = "",
    val nameError: Boolean = false, val kmError: Boolean = false, val savedId: Long? = null,
)

class VehicleEditViewModel(private val repo: GarageRepository, private val id: Long) : ViewModel() {
    private val _s = MutableStateFlow(VehicleEditState())
    val state: StateFlow<VehicleEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val v = if (id > 0) repo.vehicle(id) else null
            _s.update {
                if (v == null) it.copy(loading = false)
                else it.copy(loading = false, isEdit = true, type = v.type, name = v.name, reg = v.regNumber, km = v.odometerKm?.toString().orEmpty(), note = v.note)
            }
        }
    }

    fun setType(t: VehicleType) = _s.update { it.copy(type = t) }
    fun setName(v: String) = _s.update { it.copy(name = v.take(Validation.NAME_MAX), nameError = false) }
    fun setReg(v: String) = _s.update { it.copy(reg = v.uppercase().take(Validation.REG_MAX + 4)) }
    fun setKm(v: String) = _s.update { it.copy(km = v, kmError = false) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val name = Validation.cleanText(s.name, Validation.NAME_MAX)
        val km = if (s.km.isBlank()) null else Validation.parseKm(s.km)
        if (name.isEmpty() || (s.km.isNotBlank() && km == null)) { _s.update { it.copy(nameError = name.isEmpty(), kmError = s.km.isNotBlank() && km == null) }; return@launch }
        val saved = repo.saveVehicle(Vehicle(if (id > 0) id else 0, name, s.type, Validation.cleanReg(s.reg), km, Validation.cleanText(s.note, Validation.NOTE_MAX)))
        _s.update { it.copy(savedId = saved) }
    }
}

// ---------------------------------------------------------------- renewal edit

data class RenewalEditState(
    val loading: Boolean = true, val isEdit: Boolean = false,
    val kind: RenewalKind = RenewalKind.INSURANCE, val due: LocalDate = LocalDate.MIN, val dueKm: String = "",
    val remind: Int = 15, val note: String = "", val kmError: Boolean = false, val done: Boolean = false,
)

class RenewalEditViewModel(private val repo: GarageRepository, clock: Clock, private val id: Long, private val vehicleId: Long, kind: RenewalKind?) : ViewModel() {
    private val _s = MutableStateFlow(RenewalEditState(kind = kind ?: RenewalKind.INSURANCE, due = LocalDate.now(clock).plusMonths(1)))
    val state: StateFlow<RenewalEditState> = _s.asStateFlow()
    private var original: Renewal? = null

    init {
        viewModelScope.launch {
            val r = if (id > 0) repo.renewal(id) else null
            original = r
            _s.update {
                if (r == null) it.copy(loading = false)
                else it.copy(loading = false, isEdit = true, kind = r.kind, due = r.dueDate, dueKm = r.dueKm?.toString().orEmpty(), remind = r.remindDaysBefore, note = r.note)
            }
        }
    }

    fun setKind(k: RenewalKind) = _s.update { it.copy(kind = k) }
    fun setDue(d: LocalDate) = _s.update { it.copy(due = d) }
    fun setDueKm(v: String) = _s.update { it.copy(dueKm = v, kmError = false) }
    fun setRemind(d: Int) = _s.update { it.copy(remind = d) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val km = if (s.dueKm.isBlank()) null else Validation.parseKm(s.dueKm) ?: run { _s.update { it.copy(kmError = true) }; return@launch }
        repo.saveRenewal(Renewal(original?.id ?: 0, original?.vehicleId ?: vehicleId, s.kind, s.due, km, s.remind, Validation.cleanText(s.note, Validation.NOTE_MAX)))
        _s.update { it.copy(done = true) }
    }

    fun delete() = viewModelScope.launch { if (id > 0) repo.deleteRenewal(id); _s.update { it.copy(done = true) } }
}

// ---------------------------------------------------------------- expense / fuel edit

data class LogEditState(
    val loading: Boolean = true, val isEdit: Boolean = false, val vehicles: List<Vehicle> = emptyList(),
    val vehicleId: Long = 0, val kind: LogKind = LogKind.FUEL, val date: LocalDate = LocalDate.MIN,
    val amount: String = "", val km: String = "", val litres: String = "", val note: String = "",
    val amountError: Boolean = false, val kmError: Boolean = false, val litresError: Boolean = false, val done: Boolean = false,
)

class LogEditViewModel(private val repo: GarageRepository, private val clock: Clock, private val id: Long, vehicleId: Long, kind: LogKind?) : ViewModel() {
    private val _s = MutableStateFlow(LogEditState(vehicleId = vehicleId, kind = kind ?: LogKind.FUEL, date = LocalDate.now(clock)))
    val state: StateFlow<LogEditState> = _s.asStateFlow()

    init {
        viewModelScope.launch {
            val vehicles = repo.vehicles.first()
            val l = if (id > 0) repo.log(id) else null
            _s.update {
                val base = it.copy(loading = false, vehicles = vehicles, vehicleId = if (it.vehicleId > 0) it.vehicleId else vehicles.firstOrNull()?.id ?: 0)
                if (l == null) base
                else base.copy(
                    isEdit = true, vehicleId = l.vehicleId, kind = l.kind, date = l.date, amount = Money.toEditable(l.amountPaise),
                    km = l.odometerKm?.toString().orEmpty(), litres = l.litres?.let { v -> "%.2f".format(java.util.Locale.US, v).trimEnd('0').trimEnd('.') }.orEmpty(), note = l.note,
                )
            }
        }
    }

    fun setVehicle(v: Long) = _s.update { it.copy(vehicleId = v) }
    fun setKind(k: LogKind) = _s.update { it.copy(kind = k) }
    fun setDate(d: LocalDate) = _s.update { it.copy(date = d) }
    fun setAmount(v: String) = _s.update { it.copy(amount = v, amountError = false) }
    fun setKm(v: String) = _s.update { it.copy(km = v, kmError = false) }
    fun setLitres(v: String) = _s.update { it.copy(litres = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(7), litresError = false) }
    fun setNote(v: String) = _s.update { it.copy(note = v.take(Validation.NOTE_MAX)) }

    fun save() = viewModelScope.launch {
        val s = _s.value
        val amount = Money.parseToPaise(s.amount)
        val km = if (s.km.isBlank()) null else Validation.parseKm(s.km)
        val litres = if (s.litres.isBlank() || s.kind != LogKind.FUEL) null else Validation.parseLitres(s.litres)
        val kmBad = s.km.isNotBlank() && km == null
        val litresBad = s.kind == LogKind.FUEL && s.litres.isNotBlank() && litres == null
        if (amount == null || kmBad || litresBad || s.vehicleId == 0L || s.date > LocalDate.now(clock)) {
            _s.update { it.copy(amountError = amount == null, kmError = kmBad, litresError = litresBad) }; return@launch
        }
        repo.saveLog(LogEntry(if (id > 0) id else 0, s.vehicleId, s.kind, s.date, amount, km, litres, Validation.cleanText(s.note, Validation.NOTE_MAX)))
        if (km != null) repo.vehicle(s.vehicleId)?.let { v -> if ((v.odometerKm ?: 0) < km) repo.saveVehicle(v.copy(odometerKm = km)) }
        _s.update { it.copy(done = true) }
    }

    fun delete() = viewModelScope.launch { if (id > 0) repo.deleteLog(id); _s.update { it.copy(done = true) } }
}

// ---------------------------------------------------------------- expenses tab

data class ExpensesState(
    val month: YearMonth = YearMonth.of(2000, 1),
    val logs: List<LogEntry> = emptyList(),
    val vehicles: Map<Long, Vehicle> = emptyMap(),
    val byKind: List<Pair<LogKind, Long>> = emptyList(),
    val byVehicle: List<Pair<Vehicle, Long>> = emptyList(),
    val canGoNext: Boolean = false,
    val hasVehicles: Boolean = false,
) {
    val total: Long get() = logs.sumOf { it.amountPaise }
}

class ExpensesViewModel(repo: GarageRepository, private val clock: Clock) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<ExpensesState> = combine(repo.logs, repo.vehicles, month) { l, v, m ->
        val inMonth = l.filter { YearMonth.from(it.date) == m }
        val byId = v.associateBy { it.id }
        ExpensesState(
            m, inMonth, byId,
            inMonth.groupBy { it.kind }.map { (k, x) -> k to x.sumOf { it.amountPaise } }.sortedByDescending { it.second },
            inMonth.groupBy { it.vehicleId }.mapNotNull { (vid, x) -> byId[vid]?.let { it to x.sumOf { e -> e.amountPaise } } }.sortedByDescending { it.second },
            canGoNext = m < YearMonth.now(clock), hasVehicles = v.isNotEmpty(),
        )
    }.stateIn(viewModelScope, WhileSubscribed, ExpensesState(month.value))

    fun setMonth(m: YearMonth) { if (m <= YearMonth.now(clock)) month.value = m }
}
