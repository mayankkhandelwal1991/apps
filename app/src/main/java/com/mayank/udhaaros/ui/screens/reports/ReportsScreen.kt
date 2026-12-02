package com.mayank.udhaaros.ui.screens.reports

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.domain.PeriodSummary
import com.mayank.udhaaros.ui.components.AmountText
import com.mayank.udhaaros.ui.components.EmptyState
import com.mayank.udhaaros.ui.components.ErrorState
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.StatTile
import com.mayank.udhaaros.ui.screens.customers.CustomerRow
import com.mayank.udhaaros.ui.theme.LocalLedgerColors
import com.mayank.udhaaros.util.Dates
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(vm: ReportsViewModel, onOpenCustomer: (String) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val lc = LocalLedgerColors.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var customPicker by remember { mutableStateOf(false) }
    val zone = ZoneId.systemDefault()
    fun millis(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                RangePreset.TODAY to R.string.range_today,
                RangePreset.LAST_7 to R.string.range_7_days,
                RangePreset.THIS_MONTH to R.string.range_this_month,
                RangePreset.LAST_MONTH to R.string.range_last_month,
            ).forEach { (p, label) -> FilterChip(s.preset == p, { vm.selectPreset(p) }, { Text(stringResource(label)) }, Modifier.testTag("range_${p.name}")) }
            FilterChip(s.preset == RangePreset.CUSTOM, { customPicker = true }, { Text(stringResource(R.string.range_custom)) },
                leadingIcon = { androidx.compose.material3.Icon(Icons.Filled.DateRange, null) })
        }
        Text(
            stringResource(R.string.range_label, Dates.date(millis(s.range.from)), Dates.date(millis(s.range.to))),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        when {
            s.loading -> LoadingState()
            s.errorRes != null -> ErrorState(s.errorRes!!, null)
            else -> {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(stringResource(R.string.reports_credit), Money.format(s.summary.creditPaise), Modifier.weight(1f).testTag("report_credit"), lc.credit)
                    StatTile(stringResource(R.string.reports_payment), Money.format(s.summary.paymentPaise), Modifier.weight(1f).testTag("report_payment"), lc.payment)
                }
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(stringResource(R.string.reports_net), Money.format(s.summary.netPaise), Modifier.weight(1f))
                    StatTile(stringResource(R.string.reports_outstanding_now), Money.format(s.outstandingNowPaise), Modifier.weight(1f).testTag("report_outstanding"))
                }
                Spacer(Modifier.height(8.dp))
                PrimaryTabRow(selectedTabIndex = tab) {
                    listOf(R.string.reports_tab_daily, R.string.reports_tab_monthly, R.string.reports_tab_customers).forEachIndexed { i, r ->
                        Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(r), maxLines = 1) })
                    }
                }
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                    when (tab) {
                        0 -> if (s.daily.isEmpty()) item { EmptyState(Icons.Filled.DateRange, stringResource(R.string.reports_empty), "") }
                        else items(s.daily, key = { it.date.toString() }) { r -> PeriodRow(Dates.dayLabel(millis(r.date)), r.summary) }
                        1 -> if (s.monthly.isEmpty()) item { EmptyState(Icons.Filled.DateRange, stringResource(R.string.reports_empty), "") }
                        else items(s.monthly, key = { it.month.toString() }) { r -> PeriodRow(Dates.monthYear(millis(r.month.atDay(1))), r.summary) }
                        else -> if (s.customerBalances.isEmpty()) item { EmptyState(Icons.Filled.DateRange, stringResource(R.string.reports_no_customers), "") }
                        else items(s.customerBalances, key = { it.id }) { c -> CustomerRow(c) { onOpenCustomer(c.id) } }
                    }
                }
            }
        }
    }

    if (customPicker) {
        val st = rememberDateRangePickerState(
            initialSelectedStartDateMillis = s.range.from.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            initialSelectedEndDateMillis = s.range.to.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { customPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val a = st.selectedStartDateMillis; val b = st.selectedEndDateMillis ?: a
                    if (a != null && b != null) vm.selectCustom(
                        Instant.ofEpochMilli(a).atZone(ZoneOffset.UTC).toLocalDate(),
                        Instant.ofEpochMilli(b).atZone(ZoneOffset.UTC).toLocalDate(),
                    )
                    customPicker = false
                }) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = { TextButton(onClick = { customPicker = false }) { Text(stringResource(R.string.action_cancel)) } },
        ) { DateRangePicker(st, Modifier.height(480.dp)) }
    }
}

@Composable
private fun PeriodRow(label: String, s: PeriodSummary) {
    val lc = LocalLedgerColors.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(pluralStringResource(R.plurals.reports_entries, s.entryCount, s.entryCount), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(4.dp))
        Row {
            Text("↑ ", color = lc.credit); AmountText(s.creditPaise, MaterialTheme.typography.bodyLarge, lc.credit, Modifier.weight(1f))
            Text("↓ ", color = lc.payment); AmountText(s.paymentPaise, MaterialTheme.typography.bodyLarge, lc.payment, Modifier.weight(1f))
        }
    }
    HorizontalDivider(Modifier.padding(horizontal = 16.dp).width(1.dp).let { Modifier.padding(horizontal = 16.dp) }, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
}
