package com.mayank.staffbook.ui.screens.staff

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.staffbook.R
import com.mayank.staffbook.domain.Money
import com.mayank.staffbook.ui.StaffCard
import com.mayank.staffbook.ui.StaffListViewModel
import com.mayank.staffbook.ui.components.AmountText
import com.mayank.staffbook.ui.components.EmptyState
import com.mayank.staffbook.ui.components.HeroCard
import com.mayank.staffbook.ui.components.HeroLabel
import com.mayank.staffbook.ui.components.ItemRow
import com.mayank.staffbook.ui.components.ListCard
import com.mayank.staffbook.ui.components.PrimaryButton
import com.mayank.staffbook.ui.components.SectionTitle
import com.mayank.staffbook.ui.components.TabScaffold
import com.mayank.staffbook.ui.theme.LocalMoneyColors
import com.mayank.staffbook.util.Dates

@Composable
fun StaffListScreen(vm: StaffListViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_staff), outer,
        fab = { ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_staff)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("staff_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.active.isEmpty() && s.left.isEmpty()) {
                item {
                    EmptyState("👷", stringResource(R.string.staff_empty_title), stringResource(R.string.staff_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_staff), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.staff_owed_total))
                        AmountText(s.totalOwed, MaterialTheme.typography.displaySmall, Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.staff_month_earned, Dates.month(s.month), Money.format(s.monthEarned)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            if (s.active.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.staff_working)) }
                item { ListCard(s.active) { c -> StaffRow(c) { onOpen(c.staff.id) } } }
            }
            if (s.left.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.staff_left)) }
                item { ListCard(s.left) { c -> StaffRow(c) { onOpen(c.staff.id) } } }
            }
        }
    }
}

@Composable
fun balanceText(b: Long): String = when {
    b > 0 -> stringResource(R.string.balance_owed, Money.format(b))
    b < 0 -> stringResource(R.string.balance_advance, Money.format(-b))
    else -> stringResource(R.string.balance_settled)
}

@Composable
private fun StaffRow(c: StaffCard, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val m = c.month
    ItemRow(
        "👷", 0xFFB4461E, c.staff.name,
        listOfNotNull(c.staff.role.ifBlank { null }, stringResource(R.string.month_days_short, m.present + m.unmarked * (if (c.staff.payType == com.mayank.staffbook.domain.PayType.MONTHLY) 1 else 0), m.half, m.absent), balanceText(c.balance)).joinToString(" · "),
        subtitleColor = if (c.balance < 0) mc.warning else Color.Unspecified, onClick = onClick, modifier = Modifier.testTag("staff_${c.staff.id}"),
    ) { if (c.balance > 0) AmountText(c.balance, MaterialTheme.typography.titleMedium) }
}
