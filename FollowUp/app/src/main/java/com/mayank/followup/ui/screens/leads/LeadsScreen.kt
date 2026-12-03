package com.mayank.followup.ui.screens.leads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.followup.R
import com.mayank.followup.domain.FollowUps
import com.mayank.followup.domain.Lead
import com.mayank.followup.domain.Money
import com.mayank.followup.domain.Stage
import com.mayank.followup.ui.LeadsViewModel
import com.mayank.followup.ui.components.ChoiceChips
import com.mayank.followup.ui.components.EmptyState
import com.mayank.followup.ui.components.ItemRow
import com.mayank.followup.ui.components.ListCard
import com.mayank.followup.ui.components.PrimaryButton
import com.mayank.followup.ui.components.TabScaffold
import com.mayank.followup.ui.components.dueColor
import com.mayank.followup.ui.components.dueText
import com.mayank.followup.ui.labelRes
import java.time.LocalDate

@Composable
fun LeadsScreen(vm: LeadsViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_leads), outer,
        fab = { ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_lead)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("lead_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.total == 0) {
                item {
                    EmptyState("📇", stringResource(R.string.leads_empty_title), stringResource(R.string.leads_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_lead), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.leads_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            item {
                val options: List<Stage?> = listOf(null) + Stage.entries
                ChoiceChips(options, s.stage, { st ->
                    if (st == null) stringResource(R.string.leads_open) + " (" + s.counts.filterKeys { it.open }.values.sum() + ")"
                    else st.emoji + " " + stringResource(st.labelRes()) + " (" + (s.counts[st] ?: 0) + ")"
                }, vm::setStage) { "stage_${it?.code ?: "open"}" }
            }
            item {
                if (s.leads.isEmpty()) Text(stringResource(R.string.leads_none_match), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ListCard(s.leads) { l -> LeadRow(l, s.today) { onOpen(l.id) } }
            }
        }
    }
}

/** Lead row: stage badge, name, tag and when to follow up; value on the right. */
@Composable
fun LeadRow(l: Lead, today: LocalDate, trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val days = FollowUps.daysLeft(l, today)
    val when_ = when {
        !l.stage.open -> stringResource(l.stage.labelRes())
        days == null -> stringResource(R.string.lead_no_date)
        else -> dueText(days)
    }
    ItemRow(
        l.stage.emoji, l.stage.color, l.name, listOfNotNull(when_, l.tag.ifBlank { null }).joinToString(" · "),
        subtitleColor = if (l.stage.open && days != null) dueColor(days, soonDays = 0) else Color.Unspecified,
        onClick = onClick, modifier = Modifier.testTag("lead_${l.id}"),
        trailing = trailing ?: l.valuePaise?.let { v -> { Text(Money.format(v), style = MaterialTheme.typography.titleSmall) } },
    )
}
