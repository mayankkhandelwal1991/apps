package com.mayank.followup.ui.screens.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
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
import com.mayank.followup.R
import com.mayank.followup.domain.Lead
import com.mayank.followup.domain.Money
import com.mayank.followup.ui.TodayViewModel
import com.mayank.followup.ui.components.CardBox
import com.mayank.followup.ui.components.EmptyState
import com.mayank.followup.ui.components.HeroCard
import com.mayank.followup.ui.components.HeroLabel
import com.mayank.followup.ui.components.ListCard
import com.mayank.followup.ui.components.NotificationNudge
import com.mayank.followup.ui.components.PrimaryButton
import com.mayank.followup.ui.components.SectionTitle
import com.mayank.followup.ui.components.TabScaffold
import com.mayank.followup.ui.screens.leads.LeadRow
import com.mayank.followup.ui.screens.leads.NextDialog

@Composable
fun TodayScreen(vm: TodayViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit, onTemplates: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var done by remember { mutableStateOf<Lead?>(null) }
    var showAllUnplanned by remember { mutableStateOf(false) }
    TabScaffold(
        stringResource(R.string.tab_today), outer,
        actions = { TextButton(onClick = onTemplates, modifier = Modifier.testTag("open_templates")) { Text(stringResource(R.string.templates_short)) } },
        fab = { ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_lead)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("today"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { NotificationNudge(s.remindersOn) }
            if (!s.hasLeads) {
                item {
                    EmptyState("📞", stringResource(R.string.today_empty_title), stringResource(R.string.today_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_lead), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.today_due_label))
                        Text(s.due.size.toString(), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        val parts = listOfNotNull(
                            if (s.overdue > 0) pluralStringResource(R.plurals.today_overdue, s.overdue, s.overdue) else null,
                            pluralStringResource(R.plurals.today_open, s.openCount, s.openCount),
                            if (s.openValue > 0) stringResource(R.string.today_pipeline, Money.format(s.openValue)) else null,
                        )
                        Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.today_due_now)) }
            item {
                if (s.due.isEmpty()) CardBox { Text(stringResource(R.string.today_all_done), style = MaterialTheme.typography.bodyLarge) }
                else ListCard(s.due) { l -> DueRow(l, s.today, { done = l }) { onOpen(l.id) } }
            }
            if (s.upcoming.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.today_upcoming)) }
                item { ListCard(s.upcoming) { l -> LeadRow(l, s.today) { onOpen(l.id) } } }
            }
            if (s.unplanned.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.today_unplanned)) }
                item {
                    Text(stringResource(R.string.today_unplanned_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    val shown = if (showAllUnplanned) s.unplanned else s.unplanned.take(5)
                    ListCard(shown) { l -> LeadRow(l, s.today) { onOpen(l.id) } }
                }
                if (!showAllUnplanned && s.unplanned.size > 5) item {
                    TextButton(onClick = { showAllUnplanned = true }) { Text(stringResource(R.string.action_show_all, s.unplanned.size)) }
                }
            }
        }
    }
    done?.let { l ->
        NextDialog(s.today, l.next, askKind = true, onDismiss = { done = null }) { kind, date ->
            vm.done(l, kind, date?.let { it.toEpochDay() - s.today.toEpochDay() })
        }
    }
}

@Composable
private fun DueRow(l: Lead, today: java.time.LocalDate, onDone: () -> Unit, onClick: () -> Unit) {
    LeadRow(l, today, trailing = {
        FilledTonalIconButton(onClick = onDone, modifier = Modifier.testTag("done_${l.id}")) { Icon(Icons.Filled.Check, stringResource(R.string.action_done)) }
    }, onClick = onClick)
}

