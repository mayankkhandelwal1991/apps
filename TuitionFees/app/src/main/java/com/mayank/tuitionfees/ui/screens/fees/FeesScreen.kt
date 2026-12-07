package com.mayank.tuitionfees.ui.screens.fees

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.domain.FeeStatus
import com.mayank.tuitionfees.domain.Money
import com.mayank.tuitionfees.ui.FeeFilter
import com.mayank.tuitionfees.ui.FeesViewModel
import com.mayank.tuitionfees.ui.components.AmountText
import com.mayank.tuitionfees.ui.components.CardBox
import com.mayank.tuitionfees.ui.components.ChoiceChips
import com.mayank.tuitionfees.ui.components.HeroCard
import com.mayank.tuitionfees.ui.components.HeroLabel
import com.mayank.tuitionfees.ui.components.InfoRow
import com.mayank.tuitionfees.ui.components.ItemRow
import com.mayank.tuitionfees.ui.components.ListCard
import com.mayank.tuitionfees.ui.components.MonthSwitcher
import com.mayank.tuitionfees.ui.components.ShareBar
import com.mayank.tuitionfees.ui.components.TabScaffold
import com.mayank.tuitionfees.ui.theme.LocalMoneyColors
import com.mayank.tuitionfees.util.Dates

@Composable
fun FeesScreen(vm: FeesViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    TabScaffold(stringResource(R.string.tab_fees), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("fees"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.fees_pending, Dates.month(s.month)))
                        AmountText(s.pending, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.fees_collected, Money.format(s.collected), Money.format(s.expected)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        ShareBar(if (s.expected > 0) s.collected.toFloat() / s.expected else 0f, Color.White, track = Color.White.copy(alpha = 0.25f))
                    }
                }
            }
            item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow(stringResource(R.string.fees_paid_count), s.paidCount.toString())
                        InfoRow(stringResource(R.string.fees_due_count), s.dueCount.toString())
                        if (s.oldDues > 0) InfoRow(stringResource(R.string.fees_old_dues), Money.format(s.oldDues))
                        InfoRow(stringResource(R.string.fees_received_on), Money.format(s.receivedOn))
                    }
                }
            }
            item {
                ChoiceChips(FeeFilter.entries, s.filter, {
                    when (it) { FeeFilter.DUE -> stringResource(R.string.filter_due, s.dueCount); FeeFilter.PAID -> stringResource(R.string.filter_paid, s.paidCount); FeeFilter.ALL -> stringResource(R.string.filter_all) }
                }, vm::setFilter) { "f_${it.name.lowercase()}" }
            }
            if (s.rows.isEmpty()) item { CardBox { Text(stringResource(if (s.filter == FeeFilter.DUE) R.string.fees_all_paid else R.string.fees_none), style = MaterialTheme.typography.bodyLarge) } }
            else item {
                ListCard(s.rows) { r ->
                    val st = r.month.status
                    val (emoji, color) = when (st) { FeeStatus.PAID -> "✅" to 0xFF2E7D32; FeeStatus.PARTIAL -> "🟡" to 0xFFEF6C00; else -> "⏳" to 0xFFC62828 }
                    val older = r.card.unpaidMonths.count { it.month < s.month }
                    ItemRow(emoji, color, r.card.student.name,
                        listOfNotNull(r.card.batch?.name, if (older > 0) stringResource(R.string.older_months_due, older) else null).joinToString(" · ").ifBlank { null },
                        onClick = { onOpen(r.card.student.id) }, modifier = Modifier.testTag("fee_${r.card.student.id}")) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Money.format(r.month.fee), style = MaterialTheme.typography.titleSmall)
                            when (st) {
                                FeeStatus.PAID -> Text(stringResource(R.string.paid), style = MaterialTheme.typography.labelSmall, color = mc.income)
                                FeeStatus.PARTIAL -> Text(stringResource(R.string.due_short, Money.format(r.month.due)), style = MaterialTheme.typography.labelSmall, color = mc.warning)
                                else -> Text(stringResource(R.string.unpaid), style = MaterialTheme.typography.labelSmall, color = mc.expense)
                            }
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.fees_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
