package com.mayank.doodhhisaab.ui.screens.bills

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
import com.mayank.doodhhisaab.R
import com.mayank.doodhhisaab.domain.Mode
import com.mayank.doodhhisaab.domain.Money
import com.mayank.doodhhisaab.domain.Qty
import com.mayank.doodhhisaab.ui.BillRow
import com.mayank.doodhhisaab.ui.BillsViewModel
import com.mayank.doodhhisaab.ui.components.AmountText
import com.mayank.doodhhisaab.ui.components.CardBox
import com.mayank.doodhhisaab.ui.components.HeroCard
import com.mayank.doodhhisaab.ui.components.HeroLabel
import com.mayank.doodhhisaab.ui.components.ItemRow
import com.mayank.doodhhisaab.ui.components.ListCard
import com.mayank.doodhhisaab.ui.components.MonthSwitcher
import com.mayank.doodhhisaab.ui.components.TabScaffold
import com.mayank.doodhhisaab.ui.labelRes
import com.mayank.doodhhisaab.ui.theme.LocalMoneyColors
import com.mayank.doodhhisaab.util.Dates

@Composable
fun BillsScreen(vm: BillsViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_bills), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("bills"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.bills_total, Dates.month(s.month)))
                        AmountText(s.total, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.today_balance, Money.format(s.balance)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            if (s.rows.isEmpty()) item { CardBox { Text(stringResource(R.string.bills_none), style = MaterialTheme.typography.bodyLarge) } }
            else item { ListCard(s.rows) { r -> BillLine(r) { onOpen(r.card.service.id) } } }
            item { Text(stringResource(R.string.bills_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun BillLine(r: BillRow, onClick: () -> Unit) {
    val sv = r.card.service
    val mc = LocalMoneyColors.current
    val detail = if (sv.mode == Mode.MONTHLY) stringResource(R.string.bill_line_month, r.bill.deliveredDays, r.bill.missedDays)
        else stringResource(R.string.bill_line_unit, r.bill.deliveredDays, Qty.format(r.bill.totalMilli), stringResource(sv.unit.labelRes()))
    ItemRow(sv.kind.emoji, sv.kind.color, sv.name + if (sv.stopped) " · " + stringResource(R.string.stopped) else "", detail, onClick = onClick, modifier = Modifier.testTag("bill_${sv.id}")) {
        Column(horizontalAlignment = Alignment.End) {
            Text(Money.format(r.bill.amountPaise), style = MaterialTheme.typography.titleSmall)
            if (r.card.balance > 0) Text(stringResource(R.string.due_short, Money.format(r.card.balance)), style = MaterialTheme.typography.labelSmall, color = mc.expense)
            else Text(stringResource(R.string.settled), style = MaterialTheme.typography.labelSmall, color = mc.income)
        }
    }
}
