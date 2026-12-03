package com.mayank.orderbook.ui.screens.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.mayank.orderbook.R
import com.mayank.orderbook.domain.Money
import com.mayank.orderbook.domain.OrderCard
import com.mayank.orderbook.ui.OrderFilter
import com.mayank.orderbook.ui.OrdersViewModel
import com.mayank.orderbook.ui.components.CardBox
import com.mayank.orderbook.ui.components.ChoiceChips
import com.mayank.orderbook.ui.components.EmptyState
import com.mayank.orderbook.ui.components.HeroCard
import com.mayank.orderbook.ui.components.HeroLabel
import com.mayank.orderbook.ui.components.ItemRow
import com.mayank.orderbook.ui.components.ListCard
import com.mayank.orderbook.ui.components.NotificationNudge
import com.mayank.orderbook.ui.components.PrimaryButton
import com.mayank.orderbook.ui.components.SectionTitle
import com.mayank.orderbook.ui.components.TabScaffold
import com.mayank.orderbook.ui.labelRes
import com.mayank.orderbook.ui.theme.LocalMoneyColors
import com.mayank.orderbook.util.Dates

@Composable
fun OrdersScreen(vm: OrdersViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_orders), outer,
        fab = { ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_order)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("orders"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { NotificationNudge(s.remindersOn) }
            if (!s.hasOrders) {
                item {
                    EmptyState("📦", stringResource(R.string.orders_empty_title), stringResource(R.string.orders_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_order), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.orders_today))
                        Text(s.todays.size.toString(), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.orders_summary, s.late.size, s.tomorrows.size, s.openCount), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.orders_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            item {
                ChoiceChips(OrderFilter.entries, s.filter, {
                    when (it) {
                        OrderFilter.ACTIVE -> stringResource(R.string.filter_active, s.openCount)
                        OrderFilter.DONE -> stringResource(R.string.filter_done, s.doneCount)
                        OrderFilter.CANCELLED -> stringResource(R.string.filter_cancelled, s.cancelledCount)
                    }
                }, vm::setFilter) { "f_${it.name.lowercase()}" }
            }
            if (s.filter == OrderFilter.ACTIVE) {
                section(R.string.orders_late, s.late, onOpen)
                section(R.string.date_today, s.todays, onOpen)
                section(R.string.date_tomorrow, s.tomorrows, onOpen)
                section(R.string.orders_later, s.later, onOpen)
                if (s.late.isEmpty() && s.todays.isEmpty() && s.tomorrows.isEmpty() && s.later.isEmpty())
                    item { CardBox { Text(stringResource(R.string.orders_none_open), style = MaterialTheme.typography.bodyLarge) } }
            } else item {
                if (s.closed.isEmpty()) Text(stringResource(R.string.orders_none), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ListCard(s.closed) { c -> OrderRow(c, showDate = true) { onOpen(c.order.id) } }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(title: Int, list: List<OrderCard>, onOpen: (Long) -> Unit) {
    if (list.isEmpty()) return
    item { SectionTitle(stringResource(title) + " · " + list.size) }
    item { ListCard(list) { c -> OrderRow(c, showDate = title == R.string.orders_late || title == R.string.orders_later) { onOpen(c.order.id) } } }
}

@Composable
fun OrderRow(c: OrderCard, showDate: Boolean, onClick: () -> Unit) {
    val o = c.order
    val mc = LocalMoneyColors.current
    val whenText = listOfNotNull(if (showDate) Dates.dayLabel(o.due) else null, o.time?.let { Dates.time(it) }).joinToString(" ")
    ItemRow(
        o.status.emoji, o.status.color, o.title,
        listOfNotNull(o.customer, whenText.ifBlank { null }, stringResource(o.status.labelRes())).joinToString(" · "),
        onClick = onClick, modifier = Modifier.testTag("order_${o.id}"),
    ) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
            if (o.amountPaise > 0) Text(Money.format(o.amountPaise), style = MaterialTheme.typography.titleSmall)
            if (c.balance > 0 && c.paid > 0) Text(stringResource(R.string.order_due_short, Money.format(c.balance)), style = MaterialTheme.typography.labelSmall, color = mc.warning)
            else if (c.balance > 0 && o.status == com.mayank.orderbook.domain.Status.DELIVERED) Text(stringResource(R.string.order_unpaid), style = MaterialTheme.typography.labelSmall, color = mc.expense)
        }
    }
}
