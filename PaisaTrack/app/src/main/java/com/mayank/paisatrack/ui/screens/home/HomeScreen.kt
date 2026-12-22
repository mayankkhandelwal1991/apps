package com.mayank.paisatrack.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.mayank.paisatrack.R
import com.mayank.paisatrack.domain.Money
import com.mayank.paisatrack.domain.TxnType
import com.mayank.paisatrack.ui.HomeViewModel
import com.mayank.paisatrack.ui.components.AmountText
import com.mayank.paisatrack.ui.components.BudgetBar
import com.mayank.paisatrack.ui.components.CardBox
import com.mayank.paisatrack.ui.components.CategoryBadge
import com.mayank.paisatrack.ui.components.EmptyState
import com.mayank.paisatrack.ui.components.HeroCard
import com.mayank.paisatrack.ui.components.MonthSwitcher
import com.mayank.paisatrack.ui.components.SectionTitle
import com.mayank.paisatrack.ui.components.ShareBar
import com.mayank.paisatrack.ui.components.TabScaffold
import com.mayank.paisatrack.ui.components.TxnRow
import com.mayank.paisatrack.ui.components.label
import com.mayank.paisatrack.ui.components.labelRes
import com.mayank.paisatrack.ui.components.txnSubtitle
import com.mayank.paisatrack.ui.theme.LocalMoneyColors
import com.mayank.paisatrack.util.Dates

@Composable
fun HomeScreen(vm: HomeViewModel, outer: PaddingValues, onAdd: (TxnType) -> Unit, onOpen: (Long) -> Unit, onSeeAll: () -> Unit, onBudget: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    TabScaffold(
        title = stringResource(R.string.app_name), outer = outer,
        fab = {
            ExtendedFloatingActionButton(
                onClick = { onAdd(TxnType.EXPENSE) },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.action_add_expense)) },
                modifier = Modifier.testTag("fab_add"),
            )
        },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("home"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding(), bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MonthSwitcher(s.month, Dates.month(s.month), vm::setMonth, canGoNext = !s.isCurrentMonth) }
            item {
                HeroCard {
                    Column {
                        Text(stringResource(R.string.home_spent), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                        AmountText(s.summary.expense, MaterialTheme.typography.displaySmall, Color.White, Modifier.testTag("home_spent"))
                        Spacer(Modifier.height(14.dp))
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.home_income), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                                AmountText(s.summary.income, MaterialTheme.typography.titleLarge, Color.White)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.home_balance), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                                AmountText(s.summary.balance, MaterialTheme.typography.titleLarge, if (s.summary.balance < 0) Color(0xFFFFB4AB) else Color.White)
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { onAdd(TxnType.INCOME) }, modifier = Modifier.weight(1f).testTag("add_income")) {
                        Text("+ " + stringResource(R.string.action_add_income), color = mc.income)
                    }
                    OutlinedButton(onClick = onBudget, modifier = Modifier.weight(1f)) {
                        Text(stringResource(if (s.budget == null) R.string.home_set_budget else R.string.home_view_budget))
                    }
                }
            }
            s.budget?.let { b ->
                item {
                    CardBox(Modifier.testTag("home_budget")) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.home_budget), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text(
                                    stringResource(R.string.budget_used_of, Money.format(b.spent), Money.format(b.limit)),
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            BudgetBar(b)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                when {
                                    b.over -> stringResource(R.string.budget_over_by, Money.format(-b.left))
                                    s.isCurrentMonth && s.daysLeft > 0 -> stringResource(R.string.budget_per_day, Money.format(s.perDay), s.daysLeft)
                                    else -> stringResource(R.string.budget_left, Money.format(b.left))
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (b.over) mc.expense else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            if (s.topCategories.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.home_where_money_went)) }
                item {
                    CardBox {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            s.topCategories.forEach { share ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryBadge(share.category, 36)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row {
                                            Text(share.category.label(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                            AmountText(share.amount, MaterialTheme.typography.bodyMedium)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        ShareBar(share.fraction, Color(share.category.color), height = 6)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                SectionTitle(stringResource(R.string.home_recent)) {
                    if (s.recent.isNotEmpty()) TextButton(onClick = onSeeAll) { Text(stringResource(R.string.action_see_all)) }
                }
            }
            if (!s.loading && s.recent.isEmpty()) {
                item {
                    EmptyState(
                        "🧾",
                        stringResource(if (s.hasAnyEntry) R.string.home_empty_month_title else R.string.home_empty_title),
                        stringResource(R.string.home_empty_body),
                    )
                }
            } else {
                item {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            s.recent.forEach { t ->
                                TxnRow(t, txnSubtitle(t, s.showMember, Dates.dayLabel(java.time.Instant.ofEpochMilli(t.dateMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate())), onClick = { onOpen(t.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}
