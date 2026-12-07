package com.mayank.tiffinbook.ui.screens.dues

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
import com.mayank.tiffinbook.R
import com.mayank.tiffinbook.domain.Money
import com.mayank.tiffinbook.ui.DuesViewModel
import com.mayank.tiffinbook.ui.components.AmountText
import com.mayank.tiffinbook.ui.components.CardBox
import com.mayank.tiffinbook.ui.components.HeroCard
import com.mayank.tiffinbook.ui.components.HeroLabel
import com.mayank.tiffinbook.ui.components.InfoRow
import com.mayank.tiffinbook.ui.components.ItemRow
import com.mayank.tiffinbook.ui.components.ListCard
import com.mayank.tiffinbook.ui.components.MonthSwitcher
import com.mayank.tiffinbook.ui.components.SectionTitle
import com.mayank.tiffinbook.ui.components.TabScaffold
import com.mayank.tiffinbook.ui.theme.LocalMoneyColors
import com.mayank.tiffinbook.util.Dates

@Composable
fun DuesScreen(vm: DuesViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    TabScaffold(stringResource(R.string.tab_dues), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("dues"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.dues_to_collect))
                        AmountText(s.toCollect, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.dues_from, s.owing), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow(stringResource(R.string.dues_billed, Dates.month(s.month)), Money.format(s.billed))
                        InfoRow(stringResource(R.string.dues_received), Money.format(s.received))
                        InfoRow(stringResource(R.string.dues_tiffins), s.tiffins.toString())
                    }
                }
            }
            if (s.rows.isEmpty()) item { CardBox { Text(stringResource(R.string.dues_none), style = MaterialTheme.typography.bodyLarge) } }
            else {
                item { SectionTitle(stringResource(R.string.dues_customers)) }
                item {
                    ListCard(s.rows) { r ->
                        val c = r.card.customer
                        ItemRow("🍱", 0xFFE65100, c.name + if (c.stopped) " · " + stringResource(R.string.stopped) else "",
                            stringResource(R.string.dues_line, r.bill.tiffins, Money.format(r.bill.amountPaise)), onClick = { onOpen(c.id) }, modifier = Modifier.testTag("due_${c.id}")) {
                            Column(horizontalAlignment = Alignment.End) {
                                if (r.card.balance > 0) Text(Money.format(r.card.balance), style = MaterialTheme.typography.titleSmall, color = mc.expense)
                                else Text(stringResource(R.string.settled), style = MaterialTheme.typography.labelMedium, color = mc.income)
                            }
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.dues_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
