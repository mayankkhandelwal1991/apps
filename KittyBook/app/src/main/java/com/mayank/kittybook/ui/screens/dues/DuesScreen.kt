package com.mayank.kittybook.ui.screens.dues

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.kittybook.R
import com.mayank.kittybook.domain.Money
import com.mayank.kittybook.ui.DueRow
import com.mayank.kittybook.ui.DuesViewModel
import com.mayank.kittybook.ui.components.AmountText
import com.mayank.kittybook.ui.components.CardBox
import com.mayank.kittybook.ui.components.HeroCard
import com.mayank.kittybook.ui.components.HeroLabel
import com.mayank.kittybook.ui.components.ItemRow
import com.mayank.kittybook.ui.components.ListCard
import com.mayank.kittybook.ui.components.SectionTitle
import com.mayank.kittybook.ui.components.TabScaffold
import com.mayank.kittybook.ui.screens.groups.RemindDialog
import com.mayank.kittybook.ui.theme.LocalMoneyColors
import com.mayank.kittybook.util.Dates

@Composable
fun DuesScreen(vm: DuesViewModel, outer: PaddingValues, onGroup: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    var remind by remember { mutableStateOf<DueRow?>(null) }
    TabScaffold(stringResource(R.string.tab_dues), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("dues"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item {
                HeroCard {
                    androidx.compose.foundation.layout.Column {
                        HeroLabel(stringResource(R.string.dues_total))
                        AmountText(s.total, MaterialTheme.typography.displaySmall, Color.White)
                    }
                }
            }
            if (s.payouts.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.pots_pending)) }
                item {
                    ListCard(s.payouts) { (c, r) ->
                        ItemRow("🎁", 0xFFFFA000, c.group.name, stringResource(R.string.round_of, r.round + 1, c.rounds) + " · " + Dates.month(r.month),
                            onClick = { onGroup(c.group.id) }) { Text(Money.format(r.collected), style = MaterialTheme.typography.titleSmall) }
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.unpaid_shares)) }
            if (s.rows.isEmpty()) item { CardBox { Text(stringResource(R.string.dues_none), style = MaterialTheme.typography.bodyLarge) } }
            else item {
                ListCard(s.rows) { d ->
                    val late = d.round.dueDate < s.today
                    ItemRow(if (late) "⏳" else "📅", if (late) 0xFFC62828 else 0xFFC2185B, d.member.member.name,
                        d.group.name + " · " + Dates.month(d.round.month) + " · " + stringResource(R.string.due_on, Dates.shortDate(d.round.dueDate)),
                        onClick = { remind = d }, modifier = Modifier.testTag("due_${d.member.member.id}_${d.round.round}")) {
                        Text(Money.format(d.member.due), style = MaterialTheme.typography.titleSmall, color = if (late) mc.expense else Color.Unspecified)
                    }
                }
            }
            item { Text(stringResource(R.string.dues_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
    remind?.let { d -> RemindDialog(d.group, d.round, d.member) { remind = null } }
}
