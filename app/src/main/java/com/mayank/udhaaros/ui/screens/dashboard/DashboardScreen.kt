package com.mayank.udhaaros.ui.screens.dashboard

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.ui.components.AmountText
import com.mayank.udhaaros.ui.components.EmptyState
import com.mayank.udhaaros.ui.components.ErrorState
import com.mayank.udhaaros.ui.components.HeroCard
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.QuickAction
import com.mayank.udhaaros.ui.components.SectionTitle
import com.mayank.udhaaros.ui.components.StatTile
import com.mayank.udhaaros.ui.components.TxnRow
import com.mayank.udhaaros.ui.theme.LocalLedgerColors

@Composable
fun DashboardScreen(
    vm: DashboardViewModel,
    ownerName: String,
    shopName: String,
    onAddCustomer: () -> Unit,
    onGiveCredit: () -> Unit,
    onGotPayment: () -> Unit,
    onOpenCustomer: (String) -> Unit,
    onViewCustomers: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val lc = LocalLedgerColors.current
    when (val s = state) {
        DashboardUiState.Loading -> LoadingState()
        is DashboardUiState.Error -> ErrorState(s.messageRes, vm::retry)
        is DashboardUiState.Content -> LazyColumn(
            Modifier.fillMaxSize().testTag("dashboard"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(stringResource(R.string.dash_greeting, ownerName.split(" ").first()), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(shopName, style = MaterialTheme.typography.headlineSmall)
            }
            item {
                HeroCard {
                    Column {
                        Text(stringResource(R.string.dash_outstanding), color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        AmountText(s.totals.outstandingPaise, MaterialTheme.typography.displaySmall, Color.White, Modifier.testTag("dash_outstanding"))
                        Spacer(Modifier.height(16.dp))
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.dash_collected), color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall)
                                AmountText(s.totals.collectedPaise, MaterialTheme.typography.titleLarge, Color.White)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.dash_total_credit), color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall)
                                AmountText(s.totals.totalCreditPaise, MaterialTheme.typography.titleLarge, Color.White)
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(stringResource(R.string.dash_customers), s.totals.customerCount.toString(), Modifier.weight(1f))
                    StatTile(stringResource(R.string.dash_with_dues), s.totals.customersWithDues.toString(), Modifier.weight(1f), lc.credit)
                }
            }
            item { SectionTitle(stringResource(R.string.dash_quick_actions)) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(Icons.Filled.Add, stringResource(R.string.qa_add_customer), MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, onAddCustomer, Modifier.weight(1f).testTag("qa_add_customer"))
                    QuickAction(Icons.Filled.KeyboardArrowUp, stringResource(R.string.qa_give_credit), lc.credit, lc.creditContainer, onGiveCredit, Modifier.weight(1f).testTag("qa_credit"))
                    QuickAction(Icons.Filled.KeyboardArrowDown, stringResource(R.string.qa_got_payment), lc.payment, lc.paymentContainer, onGotPayment, Modifier.weight(1f).testTag("qa_payment"))
                }
            }
            item {
                SectionTitle(stringResource(R.string.dash_recent)) {
                    TextButton(onClick = onViewCustomers) { Text(stringResource(R.string.dash_view_all)) }
                }
            }
            if (s.recent.isEmpty()) {
                item { EmptyState(Icons.Filled.List, stringResource(R.string.dash_empty_title), stringResource(R.string.dash_empty_body)) }
            } else {
                item {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
                        Column {
                            s.recent.forEachIndexed { i, t ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
                                TxnRow(t, showCustomer = true) { onOpenCustomer(t.customerId) }
                            }
                        }
                    }
                }
            }
            if (s.totals.advancePaise > 0) item {
                Text("+ " + Money.format(s.totals.advancePaise) + " " + stringResource(R.string.customer_advance), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
            }
            item { Spacer(Modifier.width(1.dp).height(24.dp)) }
        }
    }
}
