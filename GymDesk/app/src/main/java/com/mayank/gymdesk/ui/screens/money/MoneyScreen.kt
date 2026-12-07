package com.mayank.gymdesk.ui.screens.money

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
import com.mayank.gymdesk.R
import com.mayank.gymdesk.domain.Money
import com.mayank.gymdesk.domain.PayMode
import com.mayank.gymdesk.ui.MoneyViewModel
import com.mayank.gymdesk.ui.components.AmountText
import com.mayank.gymdesk.ui.components.CardBox
import com.mayank.gymdesk.ui.components.HeroCard
import com.mayank.gymdesk.ui.components.HeroLabel
import com.mayank.gymdesk.ui.components.InfoRow
import com.mayank.gymdesk.ui.components.ListCard
import com.mayank.gymdesk.ui.components.MonthSwitcher
import com.mayank.gymdesk.ui.components.SectionTitle
import com.mayank.gymdesk.ui.components.TabScaffold
import com.mayank.gymdesk.ui.labelRes
import com.mayank.gymdesk.ui.screens.members.MemberRow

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
            item { MonthSwitcher(s.month, vm::setMonth, s.canGoNext) }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.money_received))
                        AmountText(s.received, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.money_summary, s.joined, s.renewals), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PayMode.entries.forEach { m -> InfoRow(m.emoji + " " + stringResource(m.labelRes()), Money.format(s.byMode[m] ?: 0)) }
                        InfoRow(stringResource(R.string.money_sold), Money.format(s.sold))
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.money_dues, Money.format(s.dues.sumOf { it.due }))) }
            if (s.dues.isEmpty()) item { Text(stringResource(R.string.money_no_dues), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else item { ListCard(s.dues) { c -> MemberRow(c, null) { onOpen(c.member.id) } } }
            item { Text(stringResource(R.string.money_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}
