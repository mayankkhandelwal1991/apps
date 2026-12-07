package com.mayank.kittybook.ui.screens.groups

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.kittybook.R
import com.mayank.kittybook.domain.GroupCard
import com.mayank.kittybook.domain.Money
import com.mayank.kittybook.ui.GroupsViewModel
import com.mayank.kittybook.ui.components.EmptyState
import com.mayank.kittybook.ui.components.ItemRow
import com.mayank.kittybook.ui.components.ListCard
import com.mayank.kittybook.ui.components.NotificationNudge
import com.mayank.kittybook.ui.components.PrimaryButton
import com.mayank.kittybook.ui.components.SectionTitle
import com.mayank.kittybook.ui.components.TabScaffold
import com.mayank.kittybook.ui.theme.LocalMoneyColors
import com.mayank.kittybook.util.Dates

@Composable
fun GroupsScreen(vm: GroupsViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_groups), outer,
        fab = { if (s.open.isNotEmpty() || s.done.isNotEmpty()) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_new_group)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("groups"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.open.isEmpty() && s.done.isEmpty()) {
                item {
                    EmptyState("🪙", stringResource(R.string.groups_empty_title), stringResource(R.string.groups_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_new_group), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            if (s.dues > 0) item { Text(stringResource(R.string.groups_dues, Money.format(s.dues)), style = MaterialTheme.typography.bodyMedium, color = LocalMoneyColors.current.expense) }
            if (s.open.isNotEmpty()) item { ListCard(s.open) { c -> GroupRow(c) { onOpen(c.group.id) } } }
            if (s.done.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.groups_finished)) }
                item { ListCard(s.done) { c -> GroupRow(c) { onOpen(c.group.id) } } }
            }
        }
    }
}

@Composable
private fun GroupRow(c: GroupCard, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val r = c.now
    val sub = if (c.finished || r == null) stringResource(R.string.group_line_done, c.rounds, Money.format(c.group.amountPaise))
    else stringResource(R.string.group_line, r.round + 1, c.rounds, Dates.month(r.month), r.members.size - r.unpaid.size, r.members.size)
    ItemRow("🪙", if (c.finished) 0xFF78909C else 0xFFC2185B, c.group.name, sub, onClick = onClick, modifier = Modifier.testTag("group_${c.group.id}")) {
        Column(horizontalAlignment = Alignment.End) {
            Text(Money.format(c.group.amountPaise), style = MaterialTheme.typography.titleSmall)
            if (c.dues > 0 && !c.finished) Text(stringResource(R.string.due_short, Money.format(c.dues)), style = MaterialTheme.typography.labelSmall, color = mc.expense)
        }
    }
}
