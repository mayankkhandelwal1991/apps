package com.mayank.societybook.ui.screens.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.mayank.societybook.R
import com.mayank.societybook.domain.BillStatus
import com.mayank.societybook.domain.Money
import com.mayank.societybook.ui.BillFilter
import com.mayank.societybook.ui.CollectionViewModel
import com.mayank.societybook.ui.components.AmountText
import com.mayank.societybook.ui.components.CardBox
import com.mayank.societybook.ui.components.ChoiceChips
import com.mayank.societybook.ui.components.EmptyState
import com.mayank.societybook.ui.components.HeroCard
import com.mayank.societybook.ui.components.HeroLabel
import com.mayank.societybook.ui.components.ItemRow
import com.mayank.societybook.ui.components.ListCard
import com.mayank.societybook.ui.components.MonthSwitcher
import com.mayank.societybook.ui.components.NotificationNudge
import com.mayank.societybook.ui.components.PrimaryButton
import com.mayank.societybook.ui.components.ShareBar
import com.mayank.societybook.ui.components.TabScaffold
import com.mayank.societybook.ui.screens.accounts.SocietyDialog
import com.mayank.societybook.ui.theme.LocalMoneyColors
import com.mayank.societybook.util.Dates

@Composable
fun CollectionScreen(vm: CollectionViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit, onLevies: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    var setup by remember { mutableStateOf(false) }
    TabScaffold(
        s.society?.name?.ifBlank { null } ?: stringResource(R.string.tab_collection), outer,
        actions = { if (s.hasFlats) TextButton(onClick = onLevies, modifier = Modifier.testTag("levies")) { Text(stringResource(R.string.action_levies)) } },
        fab = { if (s.hasFlats) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_flat)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("collection"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.society == null) {
                item {
                    EmptyState("🏢", stringResource(R.string.setup_title), stringResource(R.string.setup_body)) {
                        PrimaryButton(stringResource(R.string.action_setup), { setup = true }, Modifier.testTag("setup"))
                    }
                }
                return@LazyColumn
            }
            if (!s.hasFlats) {
                item {
                    EmptyState("🚪", stringResource(R.string.flats_empty_title), stringResource(R.string.flats_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_flats), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.pending_for, Dates.month(s.month)))
                        AmountText(s.pending, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.collected_of, Money.format(s.collected), Money.format(s.expected)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        ShareBar(if (s.expected > 0) s.collected.toFloat() / s.expected else 0f, Color.White, track = Color.White.copy(alpha = 0.25f))
                    }
                }
            }
            if (s.levies.isNotEmpty()) item {
                Text(stringResource(R.string.levies_this_month, s.levies.joinToString(", ") { it.name + " " + Money.format(it.paise) }),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                ChoiceChips(BillFilter.entries, s.filter, {
                    when (it) { BillFilter.DUE -> stringResource(R.string.filter_due, s.dueCount); BillFilter.PAID -> stringResource(R.string.filter_paid, s.paidCount); BillFilter.ALL -> stringResource(R.string.filter_all) }
                }, vm::setFilter) { "f_${it.name.lowercase()}" }
            }
            if (s.rows.isEmpty()) item { CardBox { Text(stringResource(if (s.filter == BillFilter.DUE) R.string.all_paid else R.string.nobody_here), style = MaterialTheme.typography.bodyLarge) } }
            else item {
                ListCard(s.rows) { r ->
                    val st = r.bill.status
                    val (emoji, color) = when (st) { BillStatus.PAID -> "✅" to 0xFF2E7D32; BillStatus.PARTIAL -> "🟡" to 0xFFEF6C00; else -> "⏳" to 0xFFC62828 }
                    val older = r.card.unpaid.count { it.month < s.month }
                    ItemRow(emoji, color, r.card.flat.number, listOfNotNull(r.card.flat.owner.ifBlank { null }, if (older > 0) stringResource(R.string.older_due, older) else null).joinToString(" · ").ifBlank { null },
                        onClick = { onOpen(r.card.flat.id) }, modifier = Modifier.testTag("flat_${r.card.flat.id}")) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Money.format(r.bill.charge), style = MaterialTheme.typography.titleSmall)
                            when (st) {
                                BillStatus.PAID -> Text(stringResource(R.string.paid), style = MaterialTheme.typography.labelSmall, color = mc.income)
                                BillStatus.PARTIAL -> Text(stringResource(R.string.due_short, Money.format(r.bill.due)), style = MaterialTheme.typography.labelSmall, color = mc.warning)
                                else -> Text(stringResource(R.string.unpaid), style = MaterialTheme.typography.labelSmall, color = mc.expense)
                            }
                        }
                    }
                }
            }
        }
    }
    if (setup) SocietyDialog(null, { setup = false }, vm::saveSociety)
}
