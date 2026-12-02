package com.mayank.paisatrack.ui.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.paisatrack.R
import com.mayank.paisatrack.domain.Money
import com.mayank.paisatrack.ui.HistoryViewModel
import com.mayank.paisatrack.ui.TypeFilter
import com.mayank.paisatrack.ui.components.EmptyState
import com.mayank.paisatrack.ui.components.MonthSwitcher
import com.mayank.paisatrack.ui.components.TabScaffold
import com.mayank.paisatrack.ui.components.TxnRow
import com.mayank.paisatrack.ui.components.txnSubtitle
import com.mayank.paisatrack.ui.theme.LocalMoneyColors
import com.mayank.paisatrack.util.Dates
import java.time.ZoneId

@Composable
fun HistoryScreen(vm: HistoryViewModel, outer: PaddingValues, onOpen: (Long) -> Unit, onAdd: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    TabScaffold(
        stringResource(R.string.tab_history), outer,
        fab = { FloatingActionButton(onClick = onAdd) { Icon(Icons.Filled.Add, stringResource(R.string.action_add_expense)) } },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("history"),
            contentPadding = PaddingValues(top = inner.calculateTopPadding(), bottom = 96.dp),
        ) {
            item { MonthSwitcher(s.month, Dates.month(s.month), vm::setMonth, !s.isCurrentMonth, Modifier.padding(horizontal = 8.dp)) }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.history_search)) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("history_search"),
                    shape = MaterialTheme.shapes.medium,
                )
            }
            item {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(TypeFilter.ALL to R.string.filter_all, TypeFilter.EXPENSE to R.string.filter_expense, TypeFilter.INCOME to R.string.filter_income).forEach { (f, res) ->
                        FilterChip(selected = s.filter == f, onClick = { vm.setFilter(f) }, label = { Text(stringResource(res)) }, modifier = Modifier.testTag("filter_${f.name}"))
                    }
                }
            }
            if (!s.loading && s.days.isEmpty()) {
                item {
                    EmptyState("🔍", stringResource(R.string.history_empty_title),
                        stringResource(if (s.query.isBlank()) R.string.history_empty_body else R.string.history_no_match))
                }
            }
            s.days.forEach { day ->
                item(key = "d" + day.day) {
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(Dates.dayLabel(day.day), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        if (day.income > 0) Text("+" + Money.format(day.income) + "  ", style = MaterialTheme.typography.bodySmall, color = mc.income)
                        if (day.expense > 0) Text("−" + Money.format(day.expense), style = MaterialTheme.typography.bodySmall, color = mc.expense)
                    }
                }
                item(key = "l" + day.day) {
                    Surface(Modifier.padding(horizontal = 16.dp), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
                        Column {
                            day.txns.forEachIndexed { i, t ->
                                if (i > 0) HorizontalDivider(Modifier.padding(start = 68.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                TxnRow(t, txnSubtitle(t, s.showMember, Dates.time(t.dateMillis, ZoneId.systemDefault())), onClick = { onOpen(t.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

