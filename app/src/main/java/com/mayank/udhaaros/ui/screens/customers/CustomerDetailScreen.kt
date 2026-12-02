package com.mayank.udhaaros.ui.screens.customers

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.LedgerTxn
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.domain.TxnType
import com.mayank.udhaaros.ui.components.AmountText
import com.mayank.udhaaros.ui.components.EmptyState
import com.mayank.udhaaros.ui.components.ErrorState
import com.mayank.udhaaros.ui.components.HeroCard
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.TxnRow
import com.mayank.udhaaros.ui.components.labelRes
import com.mayank.udhaaros.ui.theme.LocalLedgerColors
import com.mayank.udhaaros.util.Dates

@Composable
fun CustomerDetailScreen(
    vm: CustomerDetailViewModel,
    snackbar: SnackbarHostState,
    onAddEntry: (TxnType) -> Unit,
    onRemind: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var reversing by remember { mutableStateOf<LedgerTxn?>(null) }
    LaunchedEffect(Unit) { vm.messages.collect { snackbar.showSnackbar(context.getString(it)) } }

    when (val s = state) {
        CustomerDetailUiState.Loading -> LoadingState()
        CustomerDetailUiState.NotFound -> ErrorState(R.string.customer_not_found, null)
        is CustomerDetailUiState.Error -> ErrorState(s.messageRes, vm::retry)
        is CustomerDetailUiState.Content -> Column(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.weight(1f).testTag("customer_detail"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { BalanceHeader(s.customer) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (s.customer.phone.isNotEmpty()) OutlinedButton(
                            onClick = {
                                try { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91" + s.customer.phone))) } catch (_: ActivityNotFoundException) {}
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Icon(Icons.Filled.Call, null); Text(" " + stringResource(R.string.ledger_call)) }
                        OutlinedButton(onClick = onRemind, enabled = s.customer.balancePaise > 0, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("detail_remind")) {
                            Icon(Icons.Filled.Send, null); Text(" " + stringResource(R.string.ledger_remind))
                        }
                    }
                }
                item { Text(stringResource(R.string.ledger_history), style = MaterialTheme.typography.titleMedium) }
                if (s.txns.isEmpty()) item { EmptyState(Icons.Filled.List, stringResource(R.string.ledger_empty), "") }
                else item {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
                        Column {
                            s.txns.forEachIndexed { i, t ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
                                TxnRow(t, showCustomer = false, onClick = if (!t.isReversal && !t.isReversed) ({ reversing = t }) else null)
                            }
                        }
                    }
                }
            }
            val lc = LocalLedgerColors.current
            Surface(tonalElevation = 3.dp, shadowElevation = 8.dp) {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { onAddEntry(TxnType.CREDIT) },
                        colors = ButtonDefaults.buttonColors(containerColor = lc.credit, contentColor = Color.White),
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp).testTag("detail_credit"), shape = MaterialTheme.shapes.medium,
                    ) { Text(stringResource(R.string.ledger_give_credit), style = MaterialTheme.typography.labelLarge) }
                    Button(
                        onClick = { onAddEntry(TxnType.PAYMENT) },
                        colors = ButtonDefaults.buttonColors(containerColor = lc.payment, contentColor = Color.White),
                        modifier = Modifier.weight(1f).heightIn(min = 54.dp).testTag("detail_payment"), shape = MaterialTheme.shapes.medium,
                    ) { Text(stringResource(R.string.ledger_got_payment), style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
    }

    reversing?.let { t ->
        ReverseDialog(t, onConfirm = { reason -> reversing = null; vm.reverse(t, reason) }, onDismiss = { reversing = null })
    }
}

@Composable
private fun BalanceHeader(c: Customer) {
    HeroCard {
        Column {
            Text(c.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
            if (c.phone.isNotEmpty()) Text("+91 " + c.phone, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = .8f))
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(
                    when {
                        c.balancePaise > 0 -> R.string.ledger_balance_due
                        c.balancePaise < 0 -> R.string.ledger_advance
                        else -> R.string.ledger_settled
                    }
                ),
                color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.bodyMedium
            )
            AmountText(kotlin.math.abs(c.balancePaise), MaterialTheme.typography.displaySmall, Color.White, Modifier.testTag("detail_balance"))
            Spacer(Modifier.height(12.dp))
            Row {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.ledger_total_credit), color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall)
                    AmountText(c.totalCreditPaise, MaterialTheme.typography.titleMedium, Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.ledger_total_payment), color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.bodySmall)
                    AmountText(c.totalPaymentPaise, MaterialTheme.typography.titleMedium, Color.White)
                }
            }
        }
    }
}

@Composable
private fun ReverseDialog(t: LedgerTxn, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.txn_reverse_title)) },
        text = {
            Column {
                Text(stringResource(t.labelRes()) + " · " + Money.format(t.amountPaise) + " · " + Dates.dateTime(t.occurredAtMillis), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.txn_reverse_body, Money.format(t.amountPaise)))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(reason, { reason = it.take(120) }, label = { Text(stringResource(R.string.txn_reverse_reason)) }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(reason) }, modifier = Modifier.testTag("reverse_confirm")) { Text(stringResource(R.string.txn_reverse)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
