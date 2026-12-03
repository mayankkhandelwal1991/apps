package com.mayank.orderbook.ui.screens.dues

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.orderbook.R
import com.mayank.orderbook.domain.Money
import com.mayank.orderbook.domain.PayMode
import com.mayank.orderbook.domain.Status
import com.mayank.orderbook.ui.MoneyViewModel
import com.mayank.orderbook.ui.components.AmountText
import com.mayank.orderbook.ui.components.CardBox
import com.mayank.orderbook.ui.components.HeroCard
import com.mayank.orderbook.ui.components.HeroLabel
import com.mayank.orderbook.ui.components.InfoRow
import com.mayank.orderbook.ui.components.ItemRow
import com.mayank.orderbook.ui.components.ListCard
import com.mayank.orderbook.ui.components.MonthSwitcher
import com.mayank.orderbook.ui.components.SectionTitle
import com.mayank.orderbook.ui.components.TabScaffold
import com.mayank.orderbook.ui.labelRes
import com.mayank.orderbook.util.Dates

@Composable
fun MoneyScreen(vm: MoneyViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_money), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("money"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.money_pending))
                        AmountText(s.pending, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.money_pending_from, s.dues.size), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            if (s.dues.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.money_to_collect)) }
                item {
                    ListCard(s.dues) { c ->
                        ItemRow(c.order.status.emoji, c.order.status.color, c.order.customer,
                            c.order.title + " · " + Dates.date(c.order.due) + (if (c.order.status == Status.DELIVERED) " · " + stringResource(R.string.st_delivered) else ""),
                            onClick = { onOpen(c.order.id) }) { Text(Money.format(c.balance), style = MaterialTheme.typography.titleSmall) }
                    }
                }
            }
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow(stringResource(R.string.money_received), Money.format(s.received))
                        PayMode.entries.filter { (s.receivedByMode[it] ?: 0) > 0 }.forEach { m ->
                            InfoRow("   " + m.emoji + " " + stringResource(m.labelRes()), Money.format(s.receivedByMode[m] ?: 0))
                        }
                        InfoRow(stringResource(R.string.money_booked, s.booked), Money.format(s.bookedValue))
                        InfoRow(stringResource(R.string.money_delivered, s.delivered), Money.format(s.deliveredValue))
                    }
                }
            }
            item { Text(stringResource(R.string.money_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
