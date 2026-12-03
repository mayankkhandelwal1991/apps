package com.mayank.billbuddy.ui.screens.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.billbuddy.R
import com.mayank.billbuddy.domain.Occurrence
import com.mayank.billbuddy.ui.CalendarState
import com.mayank.billbuddy.ui.CalendarViewModel
import com.mayank.billbuddy.ui.components.AmountText
import com.mayank.billbuddy.ui.components.BillRow
import com.mayank.billbuddy.ui.components.EmptyState
import com.mayank.billbuddy.ui.components.MonthSwitcher
import com.mayank.billbuddy.ui.components.TabScaffold
import com.mayank.billbuddy.ui.theme.LocalMoneyColors
import com.mayank.billbuddy.util.Dates
import java.time.LocalDate

@Composable
fun CalendarScreen(vm: CalendarViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_calendar), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("calendar"),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = inner.calculateTopPadding(), bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { MonthSwitcher(s.month, Dates.month(s.month), vm::setMonth, canGoNext = true) }
            item { MonthGrid(s, vm::select) }
            item {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        s.selected?.let { stringResource(R.string.calendar_on_day, Dates.dayLabel(it)) } ?: stringResource(R.string.calendar_month_total),
                        style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f),
                    )
                    AmountText(if (s.selected == null) s.total else s.shown.sumOf { it.bill.amountPaise ?: 0 }, MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("calendar_total"))
                }
            }
            if (s.shown.isEmpty()) item {
                EmptyState("📅", stringResource(R.string.calendar_empty_title), stringResource(R.string.calendar_empty_body))
            } else item {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
                    Column {
                        s.shown.forEachIndexed { i, o ->
                            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            OccurrenceRow(o, s.today, onOpen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OccurrenceRow(o: Occurrence, today: LocalDate, onOpen: (Long) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.padding(start = 14.dp).size(40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(o.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium)
            Text(Dates.weekdays()[o.date.dayOfWeek.ordinal], style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        BillRow(o.bill, today, onClick = { onOpen(o.bill.id) }, dateOverride = o.date, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MonthGrid(s: CalendarState, onSelect: (LocalDate) -> Unit) {
    val mc = LocalMoneyColors.current
    val byDay = s.byDay
    val first = s.month.atDay(1)
    val lead = first.dayOfWeek.ordinal // Monday = 0
    val days = s.month.lengthOfMonth()
    val cells = ((lead + days + 6) / 7) * 7
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
        Column(Modifier.padding(8.dp)) {
            Row {
                Dates.weekdays().forEach { w ->
                    Text(w, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(4.dp))
            for (week in 0 until cells / 7) {
                Row {
                    for (d in 0 until 7) {
                        val n = week * 7 + d - lead + 1
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp)) {
                            if (n in 1..days) {
                                val date = s.month.atDay(n)
                                val occ = byDay[date].orEmpty()
                                val selected = s.selected == date
                                val overdue = occ.any { it.date < s.today }
                                val dot = when {
                                    occ.isEmpty() -> Color.Transparent
                                    overdue -> mc.expense
                                    date == s.today || date <= s.today.plusDays(7) -> mc.warning
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                Column(
                                    Modifier.fillMaxSize().clip(MaterialTheme.shapes.small)
                                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        .then(if (date == s.today) Modifier.border(BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary), MaterialTheme.shapes.small) else Modifier)
                                        .clickable { onSelect(date) }.testTag("day_$n"),
                                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        n.toString(), style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (occ.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(occ.size.coerceAtMost(3)) { Box(Modifier.size(6.dp).clip(CircleShape).background(dot)) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
