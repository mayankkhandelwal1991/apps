package com.mayank.gaadicare.ui.screens.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.gaadicare.R
import com.mayank.gaadicare.ui.ExpensesViewModel
import com.mayank.gaadicare.ui.components.AmountText
import com.mayank.gaadicare.ui.components.CardBox
import com.mayank.gaadicare.ui.components.EmptyState
import com.mayank.gaadicare.ui.components.HeroCard
import com.mayank.gaadicare.ui.components.HeroLabel
import com.mayank.gaadicare.ui.components.ItemRow
import com.mayank.gaadicare.ui.components.ListCard
import com.mayank.gaadicare.ui.components.MonthSwitcher
import com.mayank.gaadicare.ui.components.SectionTitle
import com.mayank.gaadicare.ui.components.ShareBar
import com.mayank.gaadicare.ui.components.TabScaffold
import com.mayank.gaadicare.ui.labelRes
import com.mayank.gaadicare.util.Dates

@Composable
fun ExpensesScreen(vm: ExpensesViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_expenses), outer,
        fab = {
            if (s.hasVehicles) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.action_add_expense)) }, modifier = Modifier.testTag("fab_expense"))
        },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("expenses"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding(), bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.expenses_total, Dates.month(s.month)))
                        AmountText(s.total, MaterialTheme.typography.displaySmall, Color.White)
                    }
                }
            }
            if (s.logs.isEmpty()) {
                item { EmptyState("⛽", stringResource(R.string.expenses_empty_title), stringResource(R.string.expenses_empty_body)) }
                return@LazyColumn
            }
            if (s.byVehicle.size > 1) item {
                SectionTitle(stringResource(R.string.expenses_by_vehicle))
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        s.byVehicle.forEach { (v, amt) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(v.type.emoji + "  " + v.name, modifier = Modifier.weight(1f))
                                AmountText(amt, MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
            item {
                SectionTitle(stringResource(R.string.expenses_by_type))
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        s.byKind.forEach { (k, amt) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(k.emoji + "  " + stringResource(k.labelRes()), modifier = Modifier.weight(1f))
                                AmountText(amt, MaterialTheme.typography.titleSmall)
                            }
                            ShareBar(if (s.total > 0) amt.toFloat() / s.total else 0f, Color(k.color))
                        }
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.expenses_entries)) }
            item {
                ListCard(s.logs) { l ->
                    ItemRow(
                        l.kind.emoji, l.kind.color, l.note.ifBlank { stringResource(l.kind.labelRes()) },
                        listOfNotNull(s.vehicles[l.vehicleId]?.name, Dates.shortDate(l.date)).joinToString(" · "),
                        onClick = { onOpen(l.id) },
                    ) { AmountText(l.amountPaise, MaterialTheme.typography.titleSmall) }
                }
            }
        }
    }
}
