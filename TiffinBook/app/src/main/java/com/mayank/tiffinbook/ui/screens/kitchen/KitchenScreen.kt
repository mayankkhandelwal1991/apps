package com.mayank.tiffinbook.ui.screens.kitchen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.tiffinbook.R
import com.mayank.tiffinbook.domain.Customer
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.ui.KitchenRow
import com.mayank.tiffinbook.ui.KitchenViewModel
import com.mayank.tiffinbook.ui.components.CardBox
import com.mayank.tiffinbook.ui.components.DateButton
import com.mayank.tiffinbook.ui.components.EmptyState
import com.mayank.tiffinbook.ui.components.HeroCard
import com.mayank.tiffinbook.ui.components.HeroLabel
import com.mayank.tiffinbook.ui.components.NotificationNudge
import com.mayank.tiffinbook.ui.components.PrimaryButton
import com.mayank.tiffinbook.ui.components.TabScaffold
import com.mayank.tiffinbook.ui.labelRes
import com.mayank.tiffinbook.ui.theme.LocalMoneyColors

@Composable
fun KitchenScreen(vm: KitchenViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var edit by remember { mutableStateOf<Pair<KitchenRow, Meal>?>(null) }
    TabScaffold(
        stringResource(R.string.tab_kitchen), outer,
        fab = { if (s.hasCustomers) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_customer)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("kitchen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasCustomers) {
                item {
                    EmptyState("🍱", stringResource(R.string.kitchen_empty_title), stringResource(R.string.kitchen_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_customer), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.setDate(s.date.minusDays(1)) }, modifier = Modifier.testTag("day_prev")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.day_previous)) }
                    DateButton(s.date, s.today, allowFuture = true, onPick = vm::setDate, modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.setDate(s.date.plusDays(1)) }, modifier = Modifier.testTag("day_next")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.day_next)) }
                }
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.kitchen_to_cook))
                        val parts = Meal.entries.filter { (s.kitchen[it] ?: 0) > 0 }
                        if (parts.isEmpty()) Text(stringResource(R.string.kitchen_nothing), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        else Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            parts.forEach { m ->
                                Column {
                                    Text((s.kitchen[m] ?: 0).toString(), style = MaterialTheme.typography.displaySmall, color = Color.White, modifier = Modifier.testTag("count_${m.code}"))
                                    Text(m.emoji + " " + stringResource(m.labelRes()), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                            }
                        }
                        if (s.skippedToday > 0) {
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(R.string.kitchen_skipped, s.skippedToday), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.kitchen_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            item { Text(stringResource(R.string.kitchen_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (s.rows.isEmpty()) item { CardBox { Text(stringResource(R.string.kitchen_none), style = MaterialTheme.typography.bodyLarge) } }
            s.rows.forEach { row ->
                item(key = row.customer.id) {
                    CustomerMeals(row, onToggle = { m -> vm.setCount(row, m, if ((row.counts[m] ?: 0) > 0) 0 else row.usual[m]?.takeIf { it > 0 } ?: 1) },
                        onCount = { m -> edit = row to m }, onOpen = { onOpen(row.customer.id) })
                }
            }
        }
    }
    edit?.let { (row, m) -> CountDialog(row.customer.name, m, row.counts[m] ?: 0, { edit = null }) { vm.setCount(row, m, it) } }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomerMeals(row: KitchenRow, onToggle: (Meal) -> Unit, onCount: (Meal) -> Unit, onOpen: () -> Unit) {
    val mc = LocalMoneyColors.current
    val c = row.customer
    CardBox(Modifier.testTag("cust_${c.id}")) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(c.name, style = MaterialTheme.typography.titleSmall)
                    if (c.note.isNotBlank()) Text(c.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                TextButton(onClick = onOpen, modifier = Modifier.testTag("open_${c.id}")) { Text(stringResource(R.string.action_hisaab)) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Meal.entries.filter { (row.usual[it] ?: 0) > 0 || (row.counts[it] ?: 0) > 0 }.forEach { m ->
                    val n = row.counts[m] ?: 0
                    val skipped = n == 0
                    FilterChip(
                        selected = !skipped, onClick = { onToggle(m) },
                        label = {
                            Text(m.emoji + " " + stringResource(m.labelRes()) + (if (n > 1) " ×$n" else "") + (if (skipped) " · " + stringResource(R.string.skip) else ""),
                                color = if (skipped) mc.expense else Color.Unspecified)
                        },
                        modifier = Modifier.testTag("meal_${c.id}_${m.code}"),
                    )
                    IconButton(onClick = { onCount(m) }, modifier = Modifier.width(32.dp)) { Text("±", style = MaterialTheme.typography.titleMedium) }
                }
            }
            if (row.changed.isNotEmpty()) Text(stringResource(R.string.changed_today), style = MaterialTheme.typography.labelSmall, color = mc.warning)
        }
    }
}

@Composable
fun CountDialog(name: String, meal: Meal, current: Int, onDismiss: () -> Unit, onSet: (Int) -> Unit) {
    var n by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(name + " · " + meal.emoji + " " + stringResource(meal.labelRes())) },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FilledTonalIconButton(onClick = { n = (n - 1).coerceAtLeast(0) }, enabled = n > 0) { Text("−", style = MaterialTheme.typography.titleLarge) }
                Text(if (n == 0) stringResource(R.string.skip) else stringResource(R.string.tiffins_n, n), style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("dlg_count"))
                FilledTonalIconButton(onClick = { n = (n + 1).coerceAtMost(Customer.MAX_TIFFINS) }, modifier = Modifier.testTag("dlg_plus")) { Text("+", style = MaterialTheme.typography.titleLarge) }
            }
        },
        confirmButton = { TextButton(onClick = { onSet(n); onDismiss() }, modifier = Modifier.testTag("dlg_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
