package com.mayank.doodhhisaab.ui.screens.today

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.doodhhisaab.R
import com.mayank.doodhhisaab.domain.Mode
import com.mayank.doodhhisaab.domain.Money
import com.mayank.doodhhisaab.domain.Qty
import com.mayank.doodhhisaab.ui.DayRow
import com.mayank.doodhhisaab.ui.TodayViewModel
import com.mayank.doodhhisaab.ui.components.AmountText
import com.mayank.doodhhisaab.ui.components.CardBox
import com.mayank.doodhhisaab.ui.components.DateButton
import com.mayank.doodhhisaab.ui.components.EmojiBadge
import com.mayank.doodhhisaab.ui.components.EmptyState
import com.mayank.doodhhisaab.ui.components.HeroCard
import com.mayank.doodhhisaab.ui.components.HeroLabel
import com.mayank.doodhhisaab.ui.components.NotificationNudge
import com.mayank.doodhhisaab.ui.components.PrimaryButton
import com.mayank.doodhhisaab.ui.components.TabScaffold
import com.mayank.doodhhisaab.ui.labelRes
import com.mayank.doodhhisaab.ui.theme.LocalMoneyColors
import com.mayank.doodhhisaab.util.Dates

@Composable
fun TodayScreen(vm: TodayViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_today), outer,
        fab = { if (s.hasServices) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_service)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("today"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasServices) {
                item {
                    EmptyState("🥛", stringResource(R.string.today_empty_title), stringResource(R.string.today_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_service), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.today_month_so_far, Dates.month(java.time.YearMonth.from(s.today))))
                        AmountText(s.monthSoFar, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.today_balance, Money.format(s.balance)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.setDate(s.date.minusDays(1)) }, modifier = Modifier.testTag("day_prev")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.day_previous))
                    }
                    DateButton(s.date, s.today, allowFuture = false, onPick = vm::setDate, modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.setDate(s.date.plusDays(1)) }, enabled = s.date < s.today, modifier = Modifier.testTag("day_next")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.day_next))
                    }
                }
            }
            item { Text(stringResource(R.string.today_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (s.rows.isEmpty()) item { CardBox { Text(stringResource(R.string.today_none), style = MaterialTheme.typography.bodyLarge) } }
            s.rows.forEach { row -> item(key = row.service.id) { DayCard(row, { vm.setQty(row, it) }) { onOpen(row.service.id) } } }
        }
    }
}

@Composable
private fun DayCard(row: DayRow, onQty: (Int) -> Unit, onOpen: () -> Unit) {
    val sv = row.service
    val mc = LocalMoneyColors.current
    CardBox(Modifier.testTag("svc_${sv.id}")) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                EmojiBadge(sv.kind.emoji, sv.kind.color)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(sv.name, style = MaterialTheme.typography.titleSmall)
                    val usual = if (sv.mode == Mode.MONTHLY) stringResource(R.string.monthly_amount, Money.format(row.ratePaise))
                        else stringResource(R.string.usual_line, Qty.format(row.usual), stringResource(sv.unit.labelRes()), Money.format(row.ratePaise))
                    Text(usual, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (row.changed) Text(stringResource(R.string.changed_today), style = MaterialTheme.typography.labelSmall, color = mc.warning)
                }
                androidx.compose.material3.TextButton(onClick = onOpen, modifier = Modifier.testTag("open_${sv.id}")) { Text(stringResource(R.string.action_hisaab)) }
            }
            if (sv.mode == Mode.MONTHLY) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = row.qty > 0, onClick = { onQty(1000) }, label = { Text("✅ " + stringResource(R.string.came)) }, modifier = Modifier.testTag("came_${sv.id}"))
                    FilterChip(selected = row.qty == 0, onClick = { onQty(0) }, label = { Text("❌ " + stringResource(R.string.absent)) }, modifier = Modifier.testTag("absent_${sv.id}"))
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(onClick = { onQty((row.qty - sv.unit.step).coerceAtLeast(0)) }, enabled = row.qty > 0, modifier = Modifier.testTag("minus_${sv.id}")) {
                        Text("−", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        if (row.qty == 0) stringResource(R.string.not_delivered) else Qty.format(row.qty) + " " + stringResource(sv.unit.labelRes()),
                        style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                        color = if (row.qty == 0) mc.expense else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.widthIn(min = 110.dp).padding(horizontal = 4.dp).testTag("qty_${sv.id}"),
                    )
                    FilledTonalIconButton(onClick = { onQty(row.qty + sv.unit.step) }, modifier = Modifier.testTag("plus_${sv.id}")) {
                        Text("+", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.weight(1f))
                    if (row.qty > 0) androidx.compose.material3.TextButton(onClick = { onQty(0) }) { Text(stringResource(R.string.action_none_today)) }
                    else if (row.usual > 0) androidx.compose.material3.TextButton(onClick = { onQty(row.usual) }) { Text(stringResource(R.string.action_usual)) }
                }
            }
        }
    }
}
