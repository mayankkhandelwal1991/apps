package com.mayank.salonbook.ui.screens.earnings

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.Money
import com.mayank.salonbook.ui.EarningsViewModel
import com.mayank.salonbook.ui.components.AmountText
import com.mayank.salonbook.ui.components.CardBox
import com.mayank.salonbook.ui.components.HeroCard
import com.mayank.salonbook.ui.components.HeroLabel
import com.mayank.salonbook.ui.components.InfoRow
import com.mayank.salonbook.ui.components.ItemRow
import com.mayank.salonbook.ui.components.ListCard
import com.mayank.salonbook.ui.components.MonthSwitcher
import com.mayank.salonbook.ui.components.SectionTitle
import com.mayank.salonbook.ui.components.TabScaffold
import com.mayank.salonbook.ui.labelRes
import com.mayank.salonbook.ui.screens.schedule.VisitRow
import com.mayank.salonbook.util.Dates

@Composable
fun EarningsScreen(vm: EarningsViewModel, outer: PaddingValues, onVisit: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    TabScaffold(stringResource(R.string.tab_earnings), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("earnings"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.earnings_received, Dates.month(s.month)))
                        AmountText(s.received, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(ctx.resources.getQuantityString(R.plurals.visits_n, s.visits, s.visits) + " · " + stringResource(R.string.average_bill, Money.format(s.average)),
                            style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        s.byMode.forEach { (m, v) -> InfoRow(m.emoji + " " + stringResource(m.labelRes()), Money.format(v)) }
                        if (s.discounts > 0) InfoRow(stringResource(R.string.discounts_given), Money.format(s.discounts))
                        if (s.missed > 0) InfoRow(stringResource(R.string.missed_visits), s.missed.toString())
                    }
                }
            }
            if (s.byService.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.top_services)) }
                item { ListCard(s.byService) { (n, c, v) -> ItemRow("✂️", 0xFF8E24AA, n, "× $c") { Text(Money.format(v), style = MaterialTheme.typography.titleSmall) } } }
            }
            if (s.byStaff.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.by_staff)) }
                item { ListCard(s.byStaff) { (n, v) -> ItemRow("🧑", 0xFF00897B, n, null) { Text(Money.format(v), style = MaterialTheme.typography.titleSmall) } } }
            }
            if (s.days.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.by_day)) }
                item { ListCard(s.days) { (d, c, v) -> ItemRow("📅", 0xFF78909C, Dates.dayLabel(d), ctx.resources.getQuantityString(R.plurals.visits_n, c, c)) { Text(Money.format(v), style = MaterialTheme.typography.titleSmall) } } }
            }
            if (s.dues.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.dues_all)) }
                item { ListCard(s.dues) { v -> VisitRow(v, showDate = true) { onVisit(v.id) } } }
            }
            if (s.visits == 0) item { Text(stringResource(R.string.earnings_none), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
