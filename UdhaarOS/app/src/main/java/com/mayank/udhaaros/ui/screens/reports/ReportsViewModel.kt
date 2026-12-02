package com.mayank.udhaaros.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.DayRow
import com.mayank.udhaaros.domain.MonthRow
import com.mayank.udhaaros.domain.PeriodSummary
import com.mayank.udhaaros.domain.ReportCalculator
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

enum class RangePreset { TODAY, LAST_7, THIS_MONTH, LAST_MONTH, CUSTOM }

data class DateRange(val from: LocalDate, val to: LocalDate)

data class ReportsUiState(
    val loading: Boolean = true,
    val preset: RangePreset = RangePreset.THIS_MONTH,
    val range: DateRange,
    val summary: PeriodSummary = PeriodSummary(),
    val daily: List<DayRow> = emptyList(),
    val monthly: List<MonthRow> = emptyList(),
    val customerBalances: List<Customer> = emptyList(),
    val outstandingNowPaise: Long = 0,
    val errorRes: Int? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModel(
    private val repo: LedgerRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val today: () -> LocalDate = { LocalDate.now(zone) },
) : ViewModel() {

    private val selection = MutableStateFlow(RangePreset.THIS_MONTH to rangeFor(RangePreset.THIS_MONTH))

    val state: StateFlow<ReportsUiState> = selection.flatMapLatest { (preset, range) ->
        val from = range.from.atStartOfDay(zone).toInstant().toEpochMilli()
        val to = range.to.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        combine(repo.observeTxnsBetween(from, to), repo.observeCustomers()) { txns, customers ->
            ReportsUiState(
                loading = false,
                preset = preset,
                range = range,
                summary = ReportCalculator.summarize(txns),
                daily = ReportCalculator.daily(txns, zone),
                monthly = ReportCalculator.monthly(txns, zone),
                customerBalances = customers.filter { it.balancePaise != 0L }.sortedByDescending { it.balancePaise },
                outstandingNowPaise = ReportCalculator.shopTotals(customers).outstandingPaise,
            )
        }.catch { emit(ReportsUiState(loading = false, preset = preset, range = range, errorRes = it.toMessageRes())) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportsUiState(range = rangeFor(RangePreset.THIS_MONTH)))

    fun selectPreset(p: RangePreset) {
        if (p == RangePreset.CUSTOM) return
        selection.value = p to rangeFor(p)
    }

    fun selectCustom(from: LocalDate, to: LocalDate) {
        val (a, b) = if (from.isAfter(to)) to to from else from to to
        selection.value = RangePreset.CUSTOM to DateRange(a, b)
    }

    fun rangeFor(p: RangePreset): DateRange {
        val t = today()
        return when (p) {
            RangePreset.TODAY -> DateRange(t, t)
            RangePreset.LAST_7 -> DateRange(t.minusDays(6), t)
            RangePreset.THIS_MONTH -> DateRange(t.withDayOfMonth(1), t)
            RangePreset.LAST_MONTH -> t.minusMonths(1).let { DateRange(it.withDayOfMonth(1), it.withDayOfMonth(it.lengthOfMonth())) }
            RangePreset.CUSTOM -> selection.value.second
        }
    }
}
