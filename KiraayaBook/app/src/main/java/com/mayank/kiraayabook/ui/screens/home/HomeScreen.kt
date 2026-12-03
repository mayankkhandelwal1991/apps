package com.mayank.kiraayabook.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.kiraayabook.R
import com.mayank.kiraayabook.domain.Account
import com.mayank.kiraayabook.domain.Money
import com.mayank.kiraayabook.domain.Rent
import com.mayank.kiraayabook.domain.RentStatus
import com.mayank.kiraayabook.ui.HomeViewModel
import com.mayank.kiraayabook.ui.components.AmountText
import com.mayank.kiraayabook.ui.components.EmptyState
import com.mayank.kiraayabook.ui.components.HeroCard
import com.mayank.kiraayabook.ui.components.HeroLabel
import com.mayank.kiraayabook.ui.components.ItemRow
import com.mayank.kiraayabook.ui.components.ListCard
import com.mayank.kiraayabook.ui.components.NotificationNudge
import com.mayank.kiraayabook.ui.components.PrimaryButton
import com.mayank.kiraayabook.ui.components.SectionTitle
import com.mayank.kiraayabook.ui.components.TabScaffold
import com.mayank.kiraayabook.ui.components.dueText
import com.mayank.kiraayabook.ui.theme.LocalMoneyColors
import java.time.LocalDate

@Composable
fun HomeScreen(vm: HomeViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.app_name), outer,
        fab = {
            if (!s.empty) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.action_add_tenant)) }, modifier = Modifier.testTag("fab_add"))
        },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("home"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.empty) {
                item {
                    EmptyState("🏠", stringResource(R.string.home_empty_title), stringResource(R.string.home_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_tenant), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.home_to_collect))
                        AmountText(s.toCollect, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.home_collected_month, Money.format(s.collectedThisMonth)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item { NotificationNudge(s.remindersOn) }
            section(R.string.home_late, s.late, s.today, onOpen)
            section(R.string.home_due, s.due, s.today, onOpen)
            section(R.string.home_paid_up, s.clear, s.today, onOpen)
            section(R.string.home_moved_out, s.movedOut, s.today, onOpen)
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(title: Int, list: List<Account>, today: LocalDate, onOpen: (Long) -> Unit) {
    if (list.isEmpty()) return
    item { SectionTitle(stringResource(title)) }
    item { ListCard(list) { a -> TenantRow(a, today) { onOpen(a.tenant.id) } } }
}

@Composable
fun statusText(a: Account, today: LocalDate): String = when (a.status) {
    RentStatus.CLEAR -> if (a.balance < 0) stringResource(R.string.tenant_advance, Money.format(-a.balance)) else stringResource(R.string.tenant_paid_up)
    RentStatus.LATE -> pluralStringResource(R.plurals.late_days, a.daysLate, a.daysLate)
    RentStatus.DUE -> dueText(Rent.daysUntil(a.unpaidSince!!, today))
}

@Composable
fun statusColor(a: Account): Color {
    val mc = LocalMoneyColors.current
    return when (a.status) {
        RentStatus.LATE -> mc.expense
        RentStatus.DUE -> mc.warning
        RentStatus.CLEAR -> mc.income
    }
}

@Composable
private fun TenantRow(a: Account, today: LocalDate, onClick: () -> Unit) {
    ItemRow(
        "🏠", 0xFF5B3FA0, a.tenant.name,
        listOfNotNull(a.tenant.unit.ifBlank { null }, statusText(a, today)).joinToString(" · "),
        subtitleColor = statusColor(a), onClick = onClick, modifier = Modifier.testTag("tenant_${a.tenant.id}"),
    ) { if (a.balance > 0) AmountText(a.balance, MaterialTheme.typography.titleMedium, statusColor(a)) }
}
