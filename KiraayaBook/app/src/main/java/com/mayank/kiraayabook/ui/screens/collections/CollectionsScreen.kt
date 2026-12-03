package com.mayank.kiraayabook.ui.screens.collections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import com.mayank.kiraayabook.R
import com.mayank.kiraayabook.domain.Money
import com.mayank.kiraayabook.ui.CollectionsViewModel
import com.mayank.kiraayabook.ui.components.AmountText
import com.mayank.kiraayabook.ui.components.CardBox
import com.mayank.kiraayabook.ui.components.EmptyState
import com.mayank.kiraayabook.ui.components.HeroCard
import com.mayank.kiraayabook.ui.components.HeroLabel
import com.mayank.kiraayabook.ui.components.ItemRow
import com.mayank.kiraayabook.ui.components.ListCard
import com.mayank.kiraayabook.ui.components.MonthSwitcher
import com.mayank.kiraayabook.ui.components.SectionTitle
import com.mayank.kiraayabook.ui.components.ShareBar
import com.mayank.kiraayabook.ui.components.TabScaffold
import com.mayank.kiraayabook.ui.labelRes
import com.mayank.kiraayabook.util.Dates

@Composable
fun CollectionsScreen(vm: CollectionsViewModel, outer: PaddingValues, onOpenTenant: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_collections), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("collections"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding(), bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.collections_received, Dates.month(s.month)))
                        AmountText(s.collected, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.collections_billed, Money.format(s.expected)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        ShareBar(if (s.expected > 0) s.collected.toFloat() / s.expected else 0f, Color.White, track = Color.White.copy(alpha = 0.25f))
                    }
                }
            }
            if (s.payments.isEmpty()) {
                item { EmptyState("🧾", stringResource(R.string.collections_empty_title), stringResource(R.string.collections_empty_body)) }
                return@LazyColumn
            }
            if (s.byMode.size > 1) item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        s.byMode.forEach { (m, amt) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(m.emoji + "  " + stringResource(m.labelRes()), modifier = Modifier.weight(1f))
                                AmountText(amt, MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.collections_payments)) }
            item {
                ListCard(s.payments) { p ->
                    val t = s.tenants[p.tenantId]
                    ItemRow(p.mode.emoji, 0xFF2E7D32, t?.name.orEmpty(),
                        listOfNotNull(t?.unit?.ifBlank { null }, Dates.shortDate(p.date), stringResource(p.mode.labelRes())).joinToString(" · "),
                        onClick = { onOpenTenant(p.tenantId) }) { AmountText(p.amountPaise, MaterialTheme.typography.titleSmall) }
                }
            }
        }
    }
}
