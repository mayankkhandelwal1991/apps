package com.mayank.gymdesk.ui.screens.members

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.mayank.gymdesk.R
import com.mayank.gymdesk.domain.MemberCard
import com.mayank.gymdesk.domain.Money
import com.mayank.gymdesk.domain.Status
import com.mayank.gymdesk.ui.MemberFilter
import com.mayank.gymdesk.ui.MembersViewModel
import com.mayank.gymdesk.ui.components.CardBox
import com.mayank.gymdesk.ui.components.ChoiceChips
import com.mayank.gymdesk.ui.components.EmptyState
import com.mayank.gymdesk.ui.components.HeroCard
import com.mayank.gymdesk.ui.components.HeroLabel
import com.mayank.gymdesk.ui.components.ItemRow
import com.mayank.gymdesk.ui.components.ListCard
import com.mayank.gymdesk.ui.components.NotificationNudge
import com.mayank.gymdesk.ui.components.PrimaryButton
import com.mayank.gymdesk.ui.components.TabScaffold
import com.mayank.gymdesk.ui.endsText
import com.mayank.gymdesk.ui.theme.LocalMoneyColors

@Composable
fun MembersScreen(vm: MembersViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit, onPlans: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_members), outer,
        actions = { TextButton(onClick = onPlans, modifier = Modifier.testTag("plans")) { Text(stringResource(R.string.action_plans)) } },
        fab = { if (s.hasMembers) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_member)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("members"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasMembers) {
                item {
                    EmptyState("🏋️", stringResource(R.string.members_empty_title), stringResource(if (s.hasPlans) R.string.members_empty_body else R.string.members_empty_plans)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!s.hasPlans) PrimaryButton(stringResource(R.string.action_setup_plans), onPlans, Modifier.testTag("setup_plans"))
                            if (s.hasPlans) PrimaryButton(stringResource(R.string.action_add_member), onAdd, Modifier.testTag("add_first"))
                            else OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_add_member)) }
                        }
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.members_active))
                        Text(s.active.toString(), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.members_summary, s.ending, s.expired, s.checkedIn), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        if (s.dues > 0) Text(stringResource(R.string.members_dues, Money.format(s.dues), s.withDues), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.members_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            item {
                ChoiceChips(MemberFilter.entries, s.filter, {
                    when (it) {
                        MemberFilter.ALL -> stringResource(R.string.filter_all)
                        MemberFilter.ENDING -> stringResource(R.string.filter_ending, s.ending)
                        MemberFilter.EXPIRED -> stringResource(R.string.filter_expired, s.expired)
                        MemberFilter.DUES -> stringResource(R.string.filter_dues, s.withDues)
                    }
                }, vm::setFilter) { "f_${it.name.lowercase()}" }
            }
            if (s.cards.isEmpty()) item { CardBox { Text(stringResource(R.string.members_none), style = MaterialTheme.typography.bodyLarge) } }
            else item { ListCard(s.cards) { c -> MemberRow(c, { vm.toggleCheckIn(c) }) { onOpen(c.member.id) } } }
        }
    }
}

@Composable
fun MemberRow(c: MemberCard, onCheckIn: (() -> Unit)?, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val (emoji, color) = when (c.status) {
        Status.ACTIVE -> "✅" to 0xFF2E7D32
        Status.ENDING -> "⏰" to 0xFFEF6C00
        Status.EXPIRED -> "⛔" to 0xFFC62828
        Status.NONE -> "👤" to 0xFF78909C
    }
    val sub = listOfNotNull(
        c.latest?.planName, c.daysLeft?.let { endsText(it) } ?: stringResource(R.string.no_plan), c.member.batch.ifBlank { null },
    ).joinToString(" · ")
    ItemRow(emoji, color, c.member.name, sub, onClick = onClick, modifier = Modifier.testTag("member_${c.member.id}"),
        subtitleColor = when (c.status) { Status.EXPIRED -> mc.expense; Status.ENDING -> mc.warning; else -> Color.Unspecified }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (c.due > 0) Text(Money.format(c.due), style = MaterialTheme.typography.labelMedium, color = mc.expense)
            if (onCheckIn != null && c.status != Status.EXPIRED && c.status != Status.NONE) FilledTonalIconToggleButton(
                checked = c.checkedInToday, onCheckedChange = { onCheckIn() }, modifier = Modifier.testTag("checkin_${c.member.id}"),
            ) { Text(if (c.checkedInToday) "✓" else "→") }
        }
    }
}
