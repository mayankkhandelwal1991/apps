package com.mayank.billbuddy.ui.screens.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.billbuddy.R
import com.mayank.billbuddy.domain.Money
import com.mayank.billbuddy.domain.Payment
import com.mayank.billbuddy.ui.HistoryViewModel
import com.mayank.billbuddy.ui.components.AmountText
import com.mayank.billbuddy.ui.components.CardBox
import com.mayank.billbuddy.ui.components.EmptyState
import com.mayank.billbuddy.ui.components.HeroCard
import com.mayank.billbuddy.ui.components.KindBadge
import com.mayank.billbuddy.ui.components.MonthSwitcher
import com.mayank.billbuddy.ui.components.SectionTitle
import com.mayank.billbuddy.ui.components.ShareBar
import com.mayank.billbuddy.ui.components.TabScaffold
import com.mayank.billbuddy.ui.components.labelRes
import com.mayank.billbuddy.ui.theme.AmountStyle
import com.mayank.billbuddy.ui.theme.LocalMoneyColors
import com.mayank.billbuddy.util.Dates

@Composable
fun HistoryScreen(vm: HistoryViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_history), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("history"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding(), bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MonthSwitcher(s.month, Dates.month(s.month), vm::setMonth, canGoNext = s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        Text(stringResource(R.string.history_paid_in, Dates.month(s.month)), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                        AmountText(s.total, MaterialTheme.typography.displaySmall, Color.White, Modifier.testTag("history_total"))
                        Text(stringResource(R.string.history_count, s.payments.size), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
            if (s.payments.isEmpty()) {
                item { EmptyState("🧾", stringResource(R.string.history_empty_title), stringResource(R.string.history_empty_body)) }
                return@LazyColumn
            }
            if (s.byKind.size > 1) item {
                SectionTitle(stringResource(R.string.history_by_kind))
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        s.byKind.forEach { (k, amt) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(k.emoji + "  " + stringResource(k.labelRes()), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                AmountText(amt, MaterialTheme.typography.titleSmall)
                            }
                            ShareBar(if (s.total > 0) amt.toFloat() / s.total else 0f, Color(k.color))
                        }
                    }
                }
            }
            item {
                SectionTitle(stringResource(R.string.history_payments))
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
                    Column {
                        s.payments.forEachIndexed { i, p ->
                            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(start = 70.dp))
                            PaymentRow(p, onClick = { onOpen(p.billId) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentRow(p: Payment, onClick: (() -> Unit)?, trailing: (@Composable () -> Unit)? = null) {
    val mc = LocalMoneyColors.current
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KindBadge(p.kind)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.billName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(stringResource(R.string.history_paid_on, Dates.shortDate(p.paidOn)), p.note.ifBlank { null }).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Text(Money.format(p.amountPaise), style = MaterialTheme.typography.titleMedium.merge(AmountStyle), color = mc.income)
        trailing?.invoke()
    }
}
