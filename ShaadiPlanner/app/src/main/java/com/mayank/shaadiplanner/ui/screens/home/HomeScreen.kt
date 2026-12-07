package com.mayank.shaadiplanner.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.domain.Event
import com.mayank.shaadiplanner.domain.Money
import com.mayank.shaadiplanner.domain.Validation
import com.mayank.shaadiplanner.ui.HomeViewModel
import com.mayank.shaadiplanner.ui.components.CardBox
import com.mayank.shaadiplanner.ui.components.EmptyState
import com.mayank.shaadiplanner.ui.components.HeroCard
import com.mayank.shaadiplanner.ui.components.HeroLabel
import com.mayank.shaadiplanner.ui.components.InfoRow
import com.mayank.shaadiplanner.ui.components.ItemRow
import com.mayank.shaadiplanner.ui.components.ListCard
import com.mayank.shaadiplanner.ui.components.MoneyField
import com.mayank.shaadiplanner.ui.components.NotificationNudge
import com.mayank.shaadiplanner.ui.components.PrimaryButton
import com.mayank.shaadiplanner.ui.components.SectionTitle
import com.mayank.shaadiplanner.ui.components.ShareBar
import com.mayank.shaadiplanner.ui.components.TabScaffold
import com.mayank.shaadiplanner.ui.components.TextInput
import com.mayank.shaadiplanner.ui.screens.OptionalDate
import com.mayank.shaadiplanner.ui.screens.dueLine
import com.mayank.shaadiplanner.ui.theme.LocalMoneyColors
import com.mayank.shaadiplanner.util.Dates
import java.time.LocalDate

@Composable
fun HomeScreen(vm: HomeViewModel, outer: PaddingValues, onGuests: () -> Unit, onBudget: () -> Unit, onTasks: () -> Unit, onVendor: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    var editEvent by remember { mutableStateOf(false) }
    TabScaffold(
        s.event?.title ?: stringResource(R.string.app_name), outer,
        actions = { if (s.event != null) IconButton(onClick = { editEvent = true }, modifier = Modifier.testTag("edit_event")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("home"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            val e = s.event
            if (e == null) {
                item {
                    EmptyState("💍", stringResource(R.string.setup_title), stringResource(R.string.setup_body)) {
                        PrimaryButton(stringResource(R.string.action_setup), { editEvent = true }, Modifier.testTag("setup"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(listOfNotNull(e.date?.let(Dates::dayLabel), e.venue.ifBlank { null }).joinToString(" · ").ifBlank { stringResource(R.string.no_date) })
                        val d = s.daysLeft
                        Text(
                            when {
                                d == null -> stringResource(R.string.set_date)
                                d > 0 -> pluralStringResource(R.plurals.days_to_go, d, d)
                                d == 0 -> stringResource(R.string.big_day)
                                else -> stringResource(R.string.event_over)
                            },
                            style = MaterialTheme.typography.headlineMedium, color = Color.White,
                        )
                    }
                }
            }
            item {
                CardBox(Modifier.testTag("guest_card")) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row { Text(stringResource(R.string.tab_guests), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); TextButton(onClick = onGuests) { Text(stringResource(R.string.action_open)) } }
                        InfoRow(stringResource(R.string.guests_total), stringResource(R.string.persons_families, s.stats.persons, s.stats.families))
                        InfoRow(stringResource(R.string.rsvp_yes), s.stats.yes.toString())
                        InfoRow(stringResource(R.string.rsvp_pending), s.stats.pending.toString())
                        if (s.stats.maybe > 0) InfoRow(stringResource(R.string.rsvp_maybe), s.stats.maybe.toString())
                    }
                }
            }
            item {
                CardBox(Modifier.testTag("budget_card")) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row { Text(stringResource(R.string.tab_budget), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f)); TextButton(onClick = onBudget) { Text(stringResource(R.string.action_open)) } }
                        val b = s.budget
                        if (b.budget > 0) {
                            ShareBar(b.committed.toFloat() / b.budget, if (b.left < 0) mc.expense else MaterialTheme.colorScheme.primary)
                            InfoRow(stringResource(R.string.budget_total), Money.format(b.budget))
                        }
                        InfoRow(stringResource(R.string.budget_committed), Money.format(b.committed))
                        InfoRow(stringResource(R.string.budget_paid), Money.format(b.paid))
                        if (b.budget > 0) Text(
                            if (b.left >= 0) stringResource(R.string.budget_left, Money.format(b.left)) else stringResource(R.string.budget_over, Money.format(-b.left)),
                            style = MaterialTheme.typography.bodyMedium, color = if (b.left >= 0) mc.income else mc.expense,
                        )
                    }
                }
            }
            if (s.vendorDues.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.payments_due)) }
                item {
                    ListCard(s.vendorDues) { c ->
                        val d = c.vendor.dueDate!!
                        ItemRow(c.vendor.category.emoji, 0xFFAD1457, c.vendor.name, dueLine(d, s.today), onClick = { onVendor(c.vendor.id) }) {
                            Text(Money.format(c.balance), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
            item {
                SectionTitle(stringResource(R.string.tasks_progress, s.tasksDone, s.tasksDone + s.tasksLeft)) { TextButton(onClick = onTasks) { Text(stringResource(R.string.action_open)) } }
            }
            if (s.nextTasks.isEmpty()) item { CardBox { Text(stringResource(if (s.tasksDone + s.tasksLeft == 0) R.string.tasks_none_home else R.string.tasks_all_done)) } }
            else item {
                ListCard(s.nextTasks) { t ->
                    ItemRow("📝", 0xFFF9A825, t.title, t.due?.let { dueLine(it, s.today) }) {
                        Checkbox(t.done, { vm.toggle(t) }, modifier = Modifier.testTag("task_${t.id}"))
                    }
                }
            }
        }
    }
    if (editEvent) EventDialog(s.event, if (s.loading) LocalDate.now() else s.today, { editEvent = false }, vm::saveEvent)
}

@Composable
fun EventDialog(existing: Event?, today: LocalDate, onDismiss: () -> Unit, onSave: (String, LocalDate?, String, String) -> Boolean) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var date by remember { mutableStateOf(existing?.date) }
    var venue by remember { mutableStateOf(existing?.venue.orEmpty()) }
    var budget by remember { mutableStateOf(existing?.budgetPaise?.takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.setup_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(title, { title = it; invalid = false }, stringResource(R.string.field_event_title), max = Validation.TITLE_MAX,
                    placeholder = stringResource(R.string.field_event_title_hint), modifier = Modifier.testTag("event_title"))
                OptionalDate(date, today, stringResource(R.string.field_event_date), allowPast = false) { date = it }
                TextInput(venue, { venue = it }, stringResource(R.string.field_venue), max = Validation.NAME_MAX)
                MoneyField(budget, { budget = it; invalid = false }, stringResource(R.string.field_budget), supporting = stringResource(R.string.field_budget_hint), modifier = Modifier.testTag("event_budget"))
                if (invalid) Text(stringResource(R.string.error_event), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(title, date, venue, budget)) onDismiss() else invalid = true }, modifier = Modifier.testTag("event_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

