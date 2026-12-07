package com.mayank.salonbook.ui.screens.schedule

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
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.Money
import com.mayank.salonbook.domain.PayMode
import com.mayank.salonbook.domain.Phone
import com.mayank.salonbook.domain.Visit
import com.mayank.salonbook.domain.VisitStatus
import com.mayank.salonbook.ui.VisitViewModel
import com.mayank.salonbook.ui.components.CardBox
import com.mayank.salonbook.ui.components.ChoiceChips
import com.mayank.salonbook.ui.components.ConfirmDialog
import com.mayank.salonbook.ui.components.HeroCard
import com.mayank.salonbook.ui.components.HeroLabel
import com.mayank.salonbook.ui.components.InfoRow
import com.mayank.salonbook.ui.components.MoneyField
import com.mayank.salonbook.ui.components.PrimaryButton
import com.mayank.salonbook.ui.components.SubScreen
import com.mayank.salonbook.ui.components.dial
import com.mayank.salonbook.ui.components.openWhatsApp
import com.mayank.salonbook.ui.components.shareText
import com.mayank.salonbook.ui.components.sms
import com.mayank.salonbook.ui.labelRes
import com.mayank.salonbook.ui.theme.LocalMoneyColors
import com.mayank.salonbook.util.Dates

@Composable
fun VisitScreen(vm: VisitViewModel, onBack: () -> Unit, onEdit: () -> Unit, onCustomer: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var pay by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.visit) { if (!s.loading && s.visit == null) onBack() }
    val v = s.visit
    SubScreen(
        v?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_visit")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (v == null) return@SubScreen
        val phone = s.customer?.phone.orEmpty()
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("visit"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(Dates.dayLabel(v.date) + " · " + Dates.time(v.time) + "–" + Dates.time(v.end))
                    Text(Money.format(v.total), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(v.status.labelRes()) + (if (v.status == VisitStatus.DONE) " · " + stringResource(R.string.paid_amount, Money.format(v.paidPaise)) else ""),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            when (v.status) {
                VisitStatus.BOOKED -> {
                    PrimaryButton(stringResource(R.string.action_done_bill), { pay = true }, Modifier.testTag("complete"))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { vm.setStatus(VisitStatus.NO_SHOW) }, modifier = Modifier.weight(1f).testTag("noshow")) { Text(stringResource(R.string.action_noshow)) }
                        OutlinedButton(onClick = { vm.setStatus(VisitStatus.CANCELLED) }, modifier = Modifier.weight(1f).testTag("cancel_visit")) { Text(stringResource(R.string.action_cancel_visit)) }
                    }
                }
                VisitStatus.DONE -> {
                    if (v.due > 0) Text(stringResource(R.string.fee_due, Money.format(v.due)), style = MaterialTheme.typography.titleMedium, color = mc.expense)
                    OutlinedButton(onClick = { pay = true }, modifier = Modifier.fillMaxWidth().testTag("edit_payment")) { Text(stringResource(R.string.action_edit_payment)) }
                }
                else -> OutlinedButton(onClick = { vm.setStatus(VisitStatus.BOOKED) }, modifier = Modifier.fillMaxWidth().testTag("rebook")) { Text(stringResource(R.string.action_rebook)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { message = true }, modifier = Modifier.weight(1f).testTag("message")) { Text(stringResource(R.string.action_message)) }
                if (phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    v.items.forEach { InfoRow(it.name, Money.format(it.pricePaise)) }
                    if (v.discountPaise > 0) InfoRow(stringResource(R.string.field_discount), "− " + Money.format(v.discountPaise))
                    InfoRow(stringResource(R.string.total), Money.format(v.total))
                    if (v.status == VisitStatus.DONE) InfoRow(stringResource(R.string.paid_by), v.mode.emoji + " " + stringResource(v.mode.labelRes()))
                    if (v.staff.isNotBlank()) InfoRow(stringResource(R.string.field_staff_short), v.staff)
                    if (v.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), v.note)
                }
            }
            s.customer?.let { c -> TextButton(onClick = { onCustomer(c.id) }, modifier = Modifier.testTag("open_customer")) { Text(stringResource(R.string.open_customer, c.name)) } }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (pay && v != null) PayDialog(v, { pay = false }, vm::complete)
    if (message && v != null) MessageDialog(v, s.customer?.phone.orEmpty()) { message = false }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_visit_title), stringResource(R.string.delete_visit_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun PayDialog(v: Visit, onDismiss: () -> Unit, onSave: (String, PayMode, String) -> Boolean) {
    var discount by remember { mutableStateOf(if (v.discountPaise > 0) Money.toEditable(v.discountPaise) else "") }
    val d = (if (discount.isBlank()) 0L else Money.parseToPaise(discount)) ?: 0L
    val total = (v.subtotal - d).coerceAtLeast(0)
    var paid by remember { mutableStateOf(if (v.status == VisitStatus.DONE) Money.toEditable(v.paidPaise) else Money.toEditable(v.total)) }
    var paidTouched by remember { mutableStateOf(v.status == VisitStatus.DONE) }
    var mode by remember { mutableStateOf(v.mode) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_done_bill)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow(stringResource(R.string.subtotal), Money.format(v.subtotal))
                MoneyField(discount, { discount = it; invalid = false; if (!paidTouched) paid = Money.toEditable(((v.subtotal - ((if (it.isBlank()) 0L else Money.parseToPaise(it)) ?: 0L)).coerceAtLeast(0))) },
                    stringResource(R.string.field_discount_optional), modifier = Modifier.testTag("discount"))
                InfoRow(stringResource(R.string.total), Money.format(total))
                MoneyField(paid, { paid = it; paidTouched = true; invalid = false }, stringResource(R.string.field_received), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("paid"))
                ChoiceChips(PayMode.entries, mode, { it.emoji + " " + stringResource(it.labelRes()) }, { mode = it }) { "pm_${it.code}" }
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(paid, mode, discount)) onDismiss() else invalid = true }, modifier = Modifier.testTag("pay_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private enum class MsgKind { CONFIRM, REMIND, THANKS }

@Composable
fun MessageDialog(v: Visit, phone: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val first = v.name.substringBefore(' ')
    val services = v.items.joinToString(", ") { it.name }
    val templates = mapOf(
        MsgKind.CONFIRM to stringResource(R.string.msg_confirm, first, services, Dates.dayLabel(v.date), Dates.time(v.time)),
        MsgKind.REMIND to stringResource(R.string.msg_remind, first, Dates.dayLabel(v.date), Dates.time(v.time)),
        MsgKind.THANKS to (stringResource(R.string.msg_thanks, first, services, Money.format(v.total)) +
            if (v.due > 0) " " + stringResource(R.string.msg_due, Money.format(v.due)) else ""),
    )
    val kinds = if (v.status == VisitStatus.DONE) listOf(MsgKind.THANKS) else listOf(MsgKind.CONFIRM, MsgKind.REMIND)
    var kind by remember { mutableStateOf(kinds.first()) }
    var text by remember { mutableStateOf(templates.getValue(kinds.first())) }
    val number = Phone.international(phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, v.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (kinds.size > 1) ChoiceChips(kinds, kind, {
                    stringResource(when (it) { MsgKind.CONFIRM -> R.string.msg_kind_confirm; MsgKind.REMIND -> R.string.msg_kind_remind; MsgKind.THANKS -> R.string.msg_kind_thanks })
                }, { kind = it; text = templates.getValue(it) }) { "mk_${it.name.lowercase()}" }
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).testTag("msg_text"))
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (phone.isNotBlank()) TextButton(onClick = { sms(ctx, phone, text); onDismiss() }) { Text(stringResource(R.string.action_sms)) }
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
