package com.mayank.billbuddy.ui.screens.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.billbuddy.R
import com.mayank.billbuddy.domain.Money
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.domain.Schedule
import com.mayank.billbuddy.ui.BillDetailViewModel
import com.mayank.billbuddy.ui.components.CardBox
import com.mayank.billbuddy.ui.components.EmptyState
import com.mayank.billbuddy.ui.components.HeroCard
import com.mayank.billbuddy.ui.components.KindBadge
import com.mayank.billbuddy.ui.components.PayDialog
import com.mayank.billbuddy.ui.components.PrimaryButton
import com.mayank.billbuddy.ui.components.SectionTitle
import com.mayank.billbuddy.ui.components.dueText
import com.mayank.billbuddy.ui.components.labelRes
import com.mayank.billbuddy.ui.screens.history.PaymentRow
import com.mayank.billbuddy.ui.theme.AmountStyle
import com.mayank.billbuddy.util.Dates

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillDetailScreen(vm: BillDetailViewModel, onBack: () -> Unit, onEdit: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var paying by remember { mutableStateOf(false) }
    var confirmSkip by remember { mutableStateOf(false) }
    var deletePayment by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(s.loading, s.bill) { if (!s.loading && s.bill == null) onBack() }
    val b = s.bill

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(b?.name.orEmpty()) },
                navigationIcon = { IconButton(onClick = onBack, modifier = Modifier.testTag("nav_back")) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) } },
                actions = {
                    if (b != null) IconButton(onClick = { onEdit(b.id) }, modifier = Modifier.testTag("detail_edit")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) }
                },
            )
        },
    ) { pad ->
        if (b == null) return@Scaffold
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("detail"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = MaterialTheme.shapes.extraLarge, color = Color.White) { KindBadge(b.kind, 48) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(b.kind.labelRes()), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                            Text(
                                b.amountPaise?.let { Money.format(it) } ?: stringResource(R.string.bill_amount_varies),
                                style = MaterialTheme.typography.headlineMedium.merge(AmountStyle), color = Color.White,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (b.active) dueText(b, s.today) + " · " + Dates.date(b.dueDate) else stringResource(R.string.status_done),
                        style = MaterialTheme.typography.titleMedium, color = Color.White, modifier = Modifier.testTag("detail_due"),
                    )
                }
            }
            if (b.active) {
                PrimaryButton(stringResource(R.string.action_mark_paid), { paying = true }, Modifier.testTag("detail_pay"))
                if (b.repeat != Repeat.ONCE) OutlinedButton(onClick = { confirmSkip = true }, modifier = Modifier.fillMaxWidth().testTag("detail_skip")) {
                    Text(stringResource(R.string.action_skip))
                }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Info(stringResource(R.string.detail_repeat), stringResource(b.repeat.labelRes()))
                    Info(
                        stringResource(R.string.detail_reminder),
                        if (b.remindDaysBefore == 0) stringResource(R.string.remind_on_day) else pluralStringResource(R.plurals.remind_days_before, b.remindDaysBefore, b.remindDaysBefore),
                    )
                    if (b.autopay) Info(stringResource(R.string.edit_autopay), stringResource(R.string.detail_yes))
                    b.installmentsLeft?.let { Info(stringResource(R.string.detail_installments_left), it.toString()) }
                    if (b.active && b.repeat != Repeat.ONCE) Info(stringResource(R.string.detail_after_that), Dates.date(Schedule.advance(b.dueDate, b.repeat, b.anchorDay)))
                    if (b.note.isNotBlank()) Info(stringResource(R.string.edit_note), b.note)
                }
            }
            SectionTitle(stringResource(R.string.detail_payments))
            if (s.payments.isEmpty()) EmptyState("💸", stringResource(R.string.detail_no_payments), stringResource(R.string.detail_no_payments_body))
            else Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
                Column {
                    s.payments.forEachIndexed { i, p ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        PaymentRow(p, onClick = null) {
                            IconButton(onClick = { deletePayment = p.id }) { Icon(Icons.Filled.Close, stringResource(R.string.action_delete)) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (paying && b != null) PayDialog(b, s.today, onDismiss = { paying = false }) { a, d, n -> vm.pay(a, d, n) }
    if (confirmSkip) AlertDialog(
        onDismissRequest = { confirmSkip = false },
        title = { Text(stringResource(R.string.skip_title)) },
        text = { Text(stringResource(R.string.skip_body)) },
        confirmButton = { TextButton(onClick = { confirmSkip = false; vm.skip() }, modifier = Modifier.testTag("confirm_skip")) { Text(stringResource(R.string.action_skip)) } },
        dismissButton = { TextButton(onClick = { confirmSkip = false }) { Text(stringResource(R.string.action_cancel)) } },
    )
    deletePayment?.let { id ->
        AlertDialog(
            onDismissRequest = { deletePayment = null },
            title = { Text(stringResource(R.string.delete_payment_title)) },
            text = { Text(stringResource(R.string.delete_payment_body)) },
            confirmButton = {
                TextButton(onClick = { deletePayment = null; vm.deletePayment(id) }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deletePayment = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun Info(label: String, value: String) {
    Row {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
