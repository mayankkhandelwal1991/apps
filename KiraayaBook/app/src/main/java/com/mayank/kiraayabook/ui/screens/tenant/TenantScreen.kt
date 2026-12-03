package com.mayank.kiraayabook.ui.screens.tenant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.kiraayabook.R
import com.mayank.kiraayabook.domain.Account
import com.mayank.kiraayabook.domain.Charge
import com.mayank.kiraayabook.domain.ChargeKind
import com.mayank.kiraayabook.domain.Money
import com.mayank.kiraayabook.domain.PayMode
import com.mayank.kiraayabook.domain.Payment
import com.mayank.kiraayabook.domain.Validation
import com.mayank.kiraayabook.ui.Entry
import com.mayank.kiraayabook.ui.TenantViewModel
import com.mayank.kiraayabook.ui.components.AmountText
import com.mayank.kiraayabook.ui.components.CardBox
import com.mayank.kiraayabook.ui.components.ChoiceChips
import com.mayank.kiraayabook.ui.components.ConfirmDialog
import com.mayank.kiraayabook.ui.components.DateButton
import com.mayank.kiraayabook.ui.components.HeroCard
import com.mayank.kiraayabook.ui.components.HeroLabel
import com.mayank.kiraayabook.ui.components.InfoRow
import com.mayank.kiraayabook.ui.components.ItemRow
import com.mayank.kiraayabook.ui.components.ListCard
import com.mayank.kiraayabook.ui.components.MoneyField
import com.mayank.kiraayabook.ui.components.PrimaryButton
import com.mayank.kiraayabook.ui.components.SectionTitle
import com.mayank.kiraayabook.ui.components.SubScreen
import com.mayank.kiraayabook.ui.components.TextInput
import com.mayank.kiraayabook.ui.components.dial
import com.mayank.kiraayabook.ui.components.shareText
import com.mayank.kiraayabook.ui.labelRes
import com.mayank.kiraayabook.ui.screens.home.statusColor
import com.mayank.kiraayabook.ui.screens.home.statusText
import com.mayank.kiraayabook.ui.theme.LocalMoneyColors
import com.mayank.kiraayabook.util.Dates
import kotlinx.coroutines.launch
import java.time.LocalDate

private sealed interface Dialog {
    data class Pay(val payment: Payment?) : Dialog
    data class AddCharge(val charge: Charge?) : Dialog
    data class PaidOptions(val payment: Payment) : Dialog
}

@Composable
fun TenantScreen(vm: TenantViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<Dialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.account) { if (!s.loading && s.account == null) onBack() }
    val a = s.account
    val reminderText = a?.let { reminderMessage(it) }

    SubScreen(
        a?.tenant?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_tenant")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (a == null) return@SubScreen
        val t = a.tenant
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("tenant"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(if (a.balance >= 0) stringResource(R.string.tenant_balance) else stringResource(R.string.tenant_advance_label))
                    AmountText(if (a.balance >= 0) a.balance else -a.balance, MaterialTheme.typography.displaySmall, Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(statusText(a, s.today), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            PrimaryButton(stringResource(R.string.action_record_payment), { dialog = Dialog.Pay(null) }, Modifier.testTag("record_payment"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dialog = Dialog.AddCharge(null) }, modifier = Modifier.weight(1f).testTag("add_charge")) { Text(stringResource(R.string.action_add_charge)) }
                if (a.balance > 0 && reminderText != null) OutlinedButton(onClick = { shareText(ctx, reminderText) }, modifier = Modifier.weight(1f).testTag("send_reminder")) {
                    Text(stringResource(R.string.action_send_reminder))
                }
                if (t.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, t.phone) }, modifier = Modifier.weight(0.7f)) { Text(stringResource(R.string.action_call)) }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (t.unit.isNotBlank()) InfoRow(stringResource(R.string.field_unit), t.unit)
                    InfoRow(stringResource(R.string.field_rent), Money.format(t.rentPaise))
                    InfoRow(stringResource(R.string.field_due_day), stringResource(R.string.due_day_value, t.dueDay))
                    if (t.depositPaise > 0) InfoRow(stringResource(R.string.field_deposit), Money.format(t.depositPaise))
                    if (t.phone.isNotBlank()) InfoRow(stringResource(R.string.field_phone), t.phone)
                    InfoRow(stringResource(R.string.field_start), Dates.date(t.startDate))
                    t.endDate?.let { InfoRow(stringResource(R.string.field_end), Dates.date(it)) }
                    if (t.note.isNotBlank()) InfoRow(stringResource(R.string.note), t.note)
                }
            }
            SectionTitle(stringResource(R.string.tenant_ledger))
            if (s.entries.isEmpty()) Text(stringResource(R.string.tenant_ledger_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.entries.take(120)) { e -> EntryRow(e) { dialog = if (e is Entry.Paid) Dialog.PaidOptions(e.payment) else Dialog.AddCharge((e as Entry.Due).charge) } }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        is Dialog.Pay -> PaymentDialog(d.payment, a?.balance ?: 0, s.today, { dialog = null }) { amt, date, mode, note -> vm.savePayment(d.payment, amt, date, mode, note) }
        is Dialog.AddCharge -> ChargeDialog(d.charge, s.today, { dialog = null }, onDelete = d.charge?.let { c -> { vm.deleteCharge(c) } }) { kind, amt, date, note -> vm.saveCharge(d.charge, kind, amt, date, note) }
        is Dialog.PaidOptions -> {
            val receipt = a?.let { receiptMessage(it, d.payment) }.orEmpty()
            AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text(Money.format(d.payment.amountPaise) + " · " + Dates.date(d.payment.date)) },
                text = { Text(receipt) },
                confirmButton = { TextButton(onClick = { shareText(ctx, receipt); dialog = null }, modifier = Modifier.testTag("share_receipt")) { Text(stringResource(R.string.action_share_receipt)) } },
                dismissButton = {
                    Row {
                        TextButton(onClick = { dialog = Dialog.Pay(d.payment) }) { Text(stringResource(R.string.action_edit)) }
                        TextButton(onClick = { vm.deletePayment(d.payment); dialog = null }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                    }
                },
            )
        }
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_tenant_title), stringResource(R.string.delete_tenant_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteTenant() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun EntryRow(e: Entry, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    when (e) {
        is Entry.Due -> {
            val c = e.charge
            val title = c.rentMonth?.let { stringResource(R.string.rent_for, Dates.month(it)) } ?: c.note.ifBlank { stringResource(c.kind.labelRes()) }
            val sub = listOfNotNull(Dates.date(c.date), if (c.rentMonth == null && c.note.isNotBlank()) stringResource(c.kind.labelRes()) else null,
                if (c.amountPaise == 0L) stringResource(R.string.waived) else null).joinToString(" · ")
            ItemRow(c.kind.emoji, c.kind.color, title, sub, onClick = onClick) { AmountText(c.amountPaise, MaterialTheme.typography.titleSmall) }
        }
        is Entry.Paid -> {
            val p = e.payment
            ItemRow("✅", 0xFF2E7D32, stringResource(R.string.paid_via, stringResource(p.mode.labelRes())),
                listOfNotNull(Dates.date(p.date), p.note.ifBlank { null }).joinToString(" · "), onClick = onClick) {
                Text("− " + Money.format(p.amountPaise), style = MaterialTheme.typography.titleSmall, color = mc.income)
            }
        }
    }
}

@Composable
private fun reminderMessage(a: Account): String {
    val t = a.tenant
    return stringResource(R.string.msg_reminder, t.name, Money.format(a.balance), t.unit.ifBlank { stringResource(R.string.msg_your_place) })
}

@Composable
private fun receiptMessage(a: Account, p: Payment): String {
    val t = a.tenant
    val after = (a.balance).coerceAtLeast(0)
    return stringResource(R.string.msg_receipt, Money.format(p.amountPaise), t.name, Dates.date(p.date), stringResource(p.mode.labelRes()),
        t.unit.ifBlank { "-" }, Money.format(after))
}

@Composable
private fun PaymentDialog(existing: Payment?, balance: Long, today: LocalDate, onDismiss: () -> Unit, onSave: suspend (String, LocalDate, PayMode, String) -> Boolean) {
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) } ?: if (balance > 0) Money.toEditable(balance) else "") }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var mode by remember { mutableStateOf(existing?.mode ?: PayMode.UPI) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_record_payment)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount_received), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("pay_amount"))
                ChoiceChips(PayMode.entries, mode, { stringResource(it.labelRes()) }, { mode = it }) { "pm_${it.code}" }
                DateButton(date, today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_date))
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            }
        },
        confirmButton = { TextButton(onClick = { scope.launch { if (onSave(amount, date, mode, note)) onDismiss() else invalid = true } }, modifier = Modifier.testTag("pay_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun ChargeDialog(existing: Charge?, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: suspend (ChargeKind, String, LocalDate, String) -> Boolean) {
    val isRent = existing?.rentMonth != null
    var kind by remember { mutableStateOf(existing?.kind ?: ChargeKind.ELECTRICITY) }
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) }.orEmpty()) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isRent) stringResource(R.string.rent_for, Dates.month(existing!!.rentMonth!!)) else stringResource(if (existing == null) R.string.action_add_charge else R.string.charge_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isRent) ChoiceChips(ChargeKind.entries.filter { it != ChargeKind.RENT }, kind, { it.emoji + " " + stringResource(it.labelRes()) }, { kind = it }) { "ck_${it.code}" }
                else Text(stringResource(R.string.rent_edit_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("charge_amount"))
                DateButton(date, today, allowFuture = true, onPick = { date = it }, label = stringResource(R.string.field_due_on))
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.charge_note_hint))
            }
        },
        confirmButton = { TextButton(onClick = { scope.launch { if (onSave(kind, amount, date, note)) onDismiss() else invalid = true } }, modifier = Modifier.testTag("charge_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) {
                    Text(stringResource(if (isRent) R.string.action_waive else R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
