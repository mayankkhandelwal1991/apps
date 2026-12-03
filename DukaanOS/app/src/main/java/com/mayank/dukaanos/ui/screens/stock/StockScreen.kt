package com.mayank.dukaanos.ui.screens.stock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.mayank.dukaanos.R
import com.mayank.dukaanos.domain.Money
import com.mayank.dukaanos.domain.Product
import com.mayank.dukaanos.domain.Qty
import com.mayank.dukaanos.ui.StockFilter
import com.mayank.dukaanos.ui.StockViewModel
import com.mayank.dukaanos.ui.components.AmountText
import com.mayank.dukaanos.ui.components.ChoiceChips
import com.mayank.dukaanos.ui.components.EmptyState
import com.mayank.dukaanos.ui.components.HeroCard
import com.mayank.dukaanos.ui.components.HeroLabel
import com.mayank.dukaanos.ui.components.ItemRow
import com.mayank.dukaanos.ui.components.ListCard
import com.mayank.dukaanos.ui.components.PrimaryButton
import com.mayank.dukaanos.ui.components.TabScaffold
import com.mayank.dukaanos.ui.theme.LocalMoneyColors
import com.mayank.dukaanos.ui.unitLabel

@Composable
fun StockScreen(vm: StockViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_stock), outer,
        fab = { ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_product)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("stock"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.total == 0) {
                item {
                    EmptyState("📦", stringResource(R.string.stock_empty_title), stringResource(R.string.stock_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_product), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.stock_value))
                        AmountText(s.stockValue, MaterialTheme.typography.headlineMedium, Color.White)
                        Text(stringResource(R.string.stock_counts, s.total, s.lowCount), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.stock_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            item {
                val options = listOfNotNull(StockFilter.ALL, StockFilter.LOW, if (s.hiddenCount > 0) StockFilter.HIDDEN else null)
                ChoiceChips(options, s.filter, {
                    when (it) {
                        StockFilter.ALL -> stringResource(R.string.stock_all)
                        StockFilter.LOW -> stringResource(R.string.stock_low, s.lowCount)
                        StockFilter.HIDDEN -> stringResource(R.string.stock_hidden, s.hiddenCount)
                    }
                }, vm::setFilter) { "f_${it.name.lowercase()}" }
            }
            item {
                if (s.shown.isEmpty()) Text(stringResource(R.string.stock_none), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else ListCard(s.shown) { p -> ProductRow(p) { onOpen(p.id) } }
            }
        }
    }
}

@Composable
private fun ProductRow(p: Product, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val stock = if (!p.trackStock) stringResource(R.string.stock_not_tracked)
        else stringResource(R.string.stock_in_hand, Qty.format(p.stockMilli) + " " + unitLabel(p.unit))
    ItemRow(
        if (p.isLow) "⚠️" else "📦", if (p.isLow) 0xFFE4572E else 0xFFC2410C, p.name, stock,
        subtitleColor = when { p.trackStock && p.stockMilli < 0 -> mc.expense; p.isLow -> mc.warning; else -> Color.Unspecified },
        onClick = onClick, modifier = Modifier.testTag("product_${p.id}"),
    ) { Text(Money.format(p.pricePaise) + "/" + unitLabel(p.unit), style = MaterialTheme.typography.titleSmall) }
}
