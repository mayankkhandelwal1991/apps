package com.mayank.salonbook.ui.screens.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.Money
import com.mayank.salonbook.domain.Visit
import com.mayank.salonbook.domain.VisitStatus
import com.mayank.salonbook.ui.ScheduleViewModel
import com.mayank.salonbook.ui.color
import com.mayank.salonbook.ui.components.AmountText
import com.mayank.salonbook.ui.components.CardBox
import com.mayank.salonbook.ui.components.DateButton
import com.mayank.salonbook.ui.components.EmptyState
import com.mayank.salonbook.ui.components.HeroCard
import com.mayank.salonbook.ui.components.HeroLabel
import com.mayank.salonbook.ui.components.ItemRow
import com.mayank.salonbook.ui.components.ListCard
import com.mayank.salonbook.ui.components.NotificationNudge
import com.mayank.salonbook.ui.components.PrimaryButton
import com.mayank.salonbook.ui.components.TabScaffold
import com.mayank.salonbook.ui.emoji
import com.mayank.salonbook.ui.labelRes
import com.mayank.salonbook.ui.theme.LocalMoneyColors
import com.mayank.salonbook.util.Dates

@Composable
fun ScheduleScreen(vm: ScheduleViewModel, outer: PaddingValues, onBook: () -> Unit, onWalkIn: () -> Unit, onOpen: (Long) -> Unit, onServices: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_schedule), outer,
        actions = { TextButton(onClick = onServices, modifier = Modifier.testTag("services")) { Text(stringResource(R.string.action_services)) } },
        fab = { if (s.hasServices) ExtendedFloatingActionButton(onClick = onBook, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_book)) }, modifier = Modifier.testTag("fab_book")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("schedule"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasServices) {
                item {
                    EmptyState("💇", stringResource(R.string.schedule_empty_title), stringResource(R.string.schedule_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_setup_services), onServices, Modifier.testTag("setup_services"))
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
                        HeroLabel(stringResource(R.string.schedule_earned, Dates.dayLabel(s.date)))
                        AmountText(s.earned, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.schedule_counts, s.done, s.booked), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        if (s.due > 0) Text(stringResource(R.string.schedule_due, Money.format(s.due)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            if (s.date == s.today) item {
                OutlinedButton(onClick = onWalkIn, modifier = Modifier.fillMaxWidth().testTag("walk_in")) { Text(stringResource(R.string.action_walk_in)) }
            }
            if (s.visits.isEmpty()) item { CardBox { Text(stringResource(R.string.schedule_none), style = MaterialTheme.typography.bodyLarge) } }
            else item { ListCard(s.visits) { v -> VisitRow(v) { onOpen(v.id) } } }
        }
    }
}

@Composable
fun VisitRow(v: Visit, showDate: Boolean = false, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val head = (if (showDate) Dates.shortDate(v.date) + " · " else "") + Dates.time(v.time)
    val sub = listOfNotNull(head, v.items.joinToString(", ") { it.name }.ifBlank { null }, v.staff.ifBlank { null },
        if (v.status != VisitStatus.BOOKED) stringResource(v.status.labelRes()) else null).joinToString(" · ")
    ItemRow(v.status.emoji(), v.status.color(), v.name, sub, onClick = onClick, modifier = Modifier.testTag("visit_${v.id}")) {
        Column(horizontalAlignment = Alignment.End) {
            Text(Money.format(v.total), style = MaterialTheme.typography.titleSmall)
            if (v.due > 0) Text(stringResource(R.string.due_short, Money.format(v.due)), style = MaterialTheme.typography.labelSmall, color = mc.expense)
        }
    }
}
