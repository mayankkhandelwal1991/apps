package com.mayank.orderbook.ui.screens.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.OutlinedTextField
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
import com.mayank.orderbook.R
import com.mayank.orderbook.domain.Money
import com.mayank.orderbook.domain.OrderCard
import com.mayank.orderbook.domain.PayMode
import com.mayank.orderbook.domain.Payment
import com.mayank.orderbook.domain.Phone
import com.mayank.orderbook.domain.Status
import com.mayank.orderbook.domain.Validation
import com.mayank.orderbook.ui.OrderViewModel
import com.mayank.orderbook.ui.components.CardBox
import com.mayank.orderbook.ui.components.ChoiceChips
import com.mayank.orderbook.ui.components.ConfirmDialog
import com.mayank.orderbook.ui.components.DateButton
import com.mayank.orderbook.ui.components.HeroCard
import com.mayank.orderbook.ui.components.HeroLabel
import com.mayank.orderbook.ui.components.InfoRow
import com.mayank.orderbook.ui.components.ItemRow
import com.mayank.orderbook.ui.components.ListCard
import com.mayank.orderbook.ui.components.MoneyField
import com.mayank.orderbook.ui.components.PrimaryButton
import com.mayank.orderbook.ui.components.SectionTitle
import com.mayank.orderbook.ui.components.SubScreen
import com.mayank.orderbook.ui.components.TextInput
import com.mayank.orderbook.ui.components.dial
import com.mayank.orderbook.ui.components.openWhatsApp
import com.mayank.orderbook.ui.components.shareText
import com.mayank.orderbook.ui.components.sms
import com.mayank.orderbook.ui.labelRes
import com.mayank.orderbook.util.Dates
import java.time.LocalDate

private sealed interface OrderDialog {
    data object Message : OrderDialog
    data class Pay(val payment: Payment?) : OrderDialog
}

@Composable
fun OrderScreen(vm: OrderViewModel, onBack: () -> Unit, onEdit: () -> Unit, onRepeat: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<OrderDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.order?.title.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_order")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        val o = c.order
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("order"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(o.status.emoji + " " + stringResource(o.status.labelRes()) + " · " + o.customer)
                    Text(Dates.dayLabel(o.due) + (o.time?.let { ", " + Dates.time(it) } ?: ""), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    if (o.amountPaise > 0) Text(stringResource(R.string.order_money_line, Money.format(o.amountPaise), Money.format(c.paid), Money.format(c.balance)),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            NextStep(o.status) { vm.setStatus(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dialog = OrderDialog.Message }, modifier = Modifier.weight(1f).testTag("message")) { Text(stringResource(R.string.action_message)) }
                if (o.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, o.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            SectionTitle(stringResource(R.string.field_status))
            ChoiceChips(Status.entries, o.status, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setStatus) { "set_${it.code}" }
            if (o.details.isNotBlank()) { SectionTitle(stringResource(R.string.field_details)); CardBox { Text(o.details, style = MaterialTheme.typography.bodyMedium) } }
            SectionTitle(stringResource(R.string.order_payments)) {
                TextButton(onClick = { dialog = OrderDialog.Pay(null) }, modifier = Modifier.testTag("add_payment")) { Text(stringResource(R.string.action_receive)) }
            }
            if (o.amountPaise > 0) CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(stringResource(R.string.order_total), Money.format(o.amountPaise))
                    InfoRow(stringResource(R.string.order_received), Money.format(c.paid))
                    InfoRow(stringResource(R.string.order_balance), Money.format(c.balance))
                    if (c.overpaid > 0) InfoRow(stringResource(R.string.order_overpaid), Money.format(c.overpaid))
                }
            }
            if (s.payments.isNotEmpty()) ListCard(s.payments) { p ->
                ItemRow(p.mode.emoji, 0xFF00897B, stringResource(p.mode.labelRes()) + " · " + Dates.date(p.date), p.note.ifBlank { null },
                    onClick = { dialog = OrderDialog.Pay(p) }) { Text(Money.format(p.amountPaise), style = MaterialTheme.typography.titleSmall) }
            } else Text(stringResource(R.string.order_no_payments), color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onRepeat, modifier = Modifier.fillMaxWidth().testTag("repeat")) { Text(stringResource(R.string.action_repeat)) }
            Text(stringResource(R.string.order_booked_on, Dates.date(o.created)) + (if (o.phone.isNotBlank()) " · " + o.phone else ""),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        OrderDialog.Message -> if (c != null) MessageDialog(c) { dialog = null }
        is OrderDialog.Pay -> if (c != null) PaymentDialog(d.payment, if (d.payment == null) c.balance else 0, s.today, { dialog = null },
            onDelete = d.payment?.let { p -> { vm.deletePayment(p) } }) { a, date, m, n -> vm.savePayment(d.payment, a, date, m, n) }
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_order_title), stringResource(R.string.delete_order_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteOrder() }, onDismiss = { confirmDelete = false },
    )
}

/** The one obvious next status as a big button. */
@Composable
private fun NextStep(st: Status, onSet: (Status) -> Unit) {
    val next = when (st) { Status.NEW -> Status.MAKING; Status.MAKING -> Status.READY; Status.READY -> Status.DELIVERED; else -> null } ?: return
    val label = when (next) { Status.MAKING -> R.string.next_making; Status.READY -> R.string.next_ready; else -> R.string.next_delivered }
    PrimaryButton(stringResource(label), { onSet(next) }, Modifier.testTag("next_status"))
}

private enum class MsgKind { CONFIRM, READY, PAYMENT }

@Composable
private fun messageText(k: MsgKind, c: OrderCard): String {
    val o = c.order
    val name = o.customer.substringBefore(' ')
    val whenText = Dates.dayLabel(o.due) + (o.time?.let { ", " + Dates.time(it) } ?: "")
    return when (k) {
        MsgKind.CONFIRM -> stringResource(R.string.msg_confirm, name, o.title, whenText) +
            (if (o.amountPaise > 0) "\n" + stringResource(R.string.msg_amounts, Money.format(o.amountPaise), Money.format(c.paid), Money.format(c.balance)) else "") +
            "\n" + stringResource(R.string.msg_thanks)
        MsgKind.READY -> stringResource(R.string.msg_ready, name, o.title) +
            (if (c.balance > 0) "\n" + stringResource(R.string.msg_balance, Money.format(c.balance)) else "") + "\n" + stringResource(R.string.msg_thanks)
        MsgKind.PAYMENT -> stringResource(R.string.msg_payment, name, Money.format(c.balance), o.title)
    }
}

@Composable
private fun MessageDialog(c: OrderCard, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val kinds = listOfNotNull(MsgKind.CONFIRM, MsgKind.READY, if (c.balance > 0) MsgKind.PAYMENT else null)
    val initial = when { c.order.status == Status.READY -> MsgKind.READY; c.order.status == Status.DELIVERED && c.balance > 0 -> MsgKind.PAYMENT; else -> MsgKind.CONFIRM }
    var kind by remember { mutableStateOf(initial) }
    val templates = kinds.associateWith { messageText(it, c) }
    var text by remember { mutableStateOf(templates[initial].orEmpty()) }
    val number = Phone.international(c.order.phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, c.order.customer)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(kinds, kind, {
                    stringResource(when (it) { MsgKind.CONFIRM -> R.string.msg_kind_confirm; MsgKind.READY -> R.string.msg_kind_ready; MsgKind.PAYMENT -> R.string.msg_kind_payment })
                }, { kind = it; text = templates[it].orEmpty() }) { "mk_${it.name.lowercase()}" }
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).testTag("msg_text"))
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (c.order.phone.isNotBlank()) TextButton(onClick = { sms(ctx, c.order.phone, text); onDismiss() }) { Text(stringResource(R.string.action_sms)) }
                    TextButton(onClick = { shareText(ctx, text); onDismiss() }) { Text(stringResource(R.string.action_other_app)) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = number != null, onClick = { if (openWhatsApp(ctx, number!!, text)) onDismiss() else noWhatsApp = true }, modifier = Modifier.testTag("send_whatsapp")) {
                Text(stringResource(R.string.action_open_whatsapp))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun PaymentDialog(existing: Payment?, suggested: Long, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: (String, LocalDate, PayMode, String) -> Boolean) {
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) } ?: if (suggested > 0) Money.toEditable(suggested) else "") }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var mode by remember { mutableStateOf(existing?.mode ?: PayMode.CASH) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_receive else R.string.payment_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("pay_amount"))
                ChoiceChips(PayMode.entries, mode, { it.emoji + " " + stringResource(it.labelRes()) }, { mode = it }) { "pm_${it.code}" }
                DateButton(date, today, allowFuture = false, onPick = { date = it })
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(amount, date, mode, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("pay_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
