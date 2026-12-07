package com.mayank.societybook.ui.screens.collection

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
import com.mayank.societybook.R
import com.mayank.societybook.domain.BillStatus
import com.mayank.societybook.domain.Bills
import com.mayank.societybook.domain.FlatCard
import com.mayank.societybook.domain.Money
import com.mayank.societybook.domain.PayMode
import com.mayank.societybook.domain.Payment
import com.mayank.societybook.domain.Phone
import com.mayank.societybook.domain.Validation
import com.mayank.societybook.ui.FlatState
import com.mayank.societybook.ui.FlatViewModel
import com.mayank.societybook.ui.components.CardBox
import com.mayank.societybook.ui.components.ChoiceChips
import com.mayank.societybook.ui.components.ConfirmDialog
import com.mayank.societybook.ui.components.DateButton
import com.mayank.societybook.ui.components.HeroCard
import com.mayank.societybook.ui.components.HeroLabel
import com.mayank.societybook.ui.components.InfoRow
import com.mayank.societybook.ui.components.ItemRow
import com.mayank.societybook.ui.components.ListCard
import com.mayank.societybook.ui.components.MoneyField
import com.mayank.societybook.ui.components.MonthSwitcher
import com.mayank.societybook.ui.components.PrimaryButton
import com.mayank.societybook.ui.components.SectionTitle
import com.mayank.societybook.ui.components.SubScreen
import com.mayank.societybook.ui.components.TextInput
import com.mayank.societybook.ui.components.dial
import com.mayank.societybook.ui.components.openWhatsApp
import com.mayank.societybook.ui.components.shareText
import com.mayank.societybook.ui.components.sms
import com.mayank.societybook.ui.labelRes
import com.mayank.societybook.ui.theme.LocalMoneyColors
import com.mayank.societybook.util.Dates
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun FlatScreen(vm: FlatViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var pay by remember { mutableStateOf<Payment?>(null) }
    var adding by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.flat?.number.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_flat")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        val f = c.flat
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("flat"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(listOfNotNull(f.owner.ifBlank { null }, if (c.rateNow > 0) stringResource(R.string.per_month, Money.format(c.rateNow)) else null).joinToString(" · ").ifBlank { f.number })
                    Text(if (c.due > 0) stringResource(R.string.due_amount, Money.format(c.due)) else stringResource(R.string.no_due), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    if (c.unpaid.isNotEmpty()) Text(stringResource(R.string.for_months, c.unpaid.joinToString(", ") { Dates.shortMonth(it.month) }), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            PrimaryButton(stringResource(R.string.action_payment_received), { adding = true }, Modifier.testTag("add_payment"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { message = true }, modifier = Modifier.weight(1f).testTag("message")) { Text(stringResource(R.string.action_message)) }
                if (f.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, f.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            SectionTitle(stringResource(R.string.months))
            val shown = c.months.takeLast(12).reversed()
            if (shown.isEmpty()) Text(stringResource(R.string.no_months), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(shown) { m ->
                val (emoji, color) = when (m.status) { BillStatus.PAID -> "✅" to 0xFF2E7D32; BillStatus.PARTIAL -> "🟡" to 0xFFEF6C00; BillStatus.NONE -> "➖" to 0xFF78909C; else -> "⏳" to 0xFFC62828 }
                ItemRow(emoji, color, Dates.month(m.month), stringResource(R.string.month_line, Money.format(m.charge), Money.format(m.paid)) +
                    if (m.levies > 0) " · " + stringResource(R.string.incl_levies, Money.format(m.levies)) else "") {
                    if (m.due > 0) Text(Money.format(m.due), style = MaterialTheme.typography.titleSmall, color = mc.expense)
                }
            }
            SectionTitle(stringResource(R.string.payments))
            if (s.payments.isEmpty()) Text(stringResource(R.string.no_payments), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.payments) { p ->
                ItemRow(p.mode.emoji, 0xFF2E7D32, stringResource(R.string.payment_for, Dates.month(p.month)),
                    Dates.date(p.date) + " · " + stringResource(p.mode.labelRes()) + (if (p.note.isNotBlank()) " · " + p.note else ""),
                    onClick = { pay = p }) { Text(Money.format(p.amountPaise), style = MaterialTheme.typography.titleSmall) }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (f.owner.isNotBlank()) InfoRow(stringResource(R.string.field_owner_short), f.owner)
                    if (f.occupant.isNotBlank()) InfoRow(stringResource(R.string.field_occupant_short), f.occupant)
                    if (f.phone.isNotBlank()) InfoRow(stringResource(R.string.field_phone_short), f.phone)
                    if (f.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), f.note)
                    InfoRow(stringResource(R.string.billed_from), Dates.month(f.since))
                    f.until?.let { InfoRow(stringResource(R.string.billed_until), Dates.month(it)) }
                }
            }
            OutlinedButton(onClick = { vm.setUntil(f.until == null) }, modifier = Modifier.fillMaxWidth().testTag("stop_billing")) {
                Text(stringResource(if (f.until == null) R.string.action_stop_billing else R.string.action_resume_billing))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (c != null && (adding || pay != null)) {
        val p = pay
        PaymentDialog(p, c, p?.month ?: Bills.nextMonthToPay(c, s.today), s.today, { adding = false; pay = null }, onDelete = p?.let { { vm.deletePayment(it) } }) { m, a, d, md, n ->
            vm.savePayment(p, m, a, d, md, n)
        }
    }
    if (message && c != null) FlatMessageDialog(c, s) { message = false }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_flat_title), stringResource(R.string.delete_flat_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun PaymentDialog(
    existing: Payment?, c: FlatCard, initialMonth: YearMonth, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?,
    onSave: (YearMonth, String, LocalDate, PayMode, String) -> Boolean,
) {
    fun suggest(m: YearMonth): Long = c.inMonth(m)?.due?.takeIf { it > 0 } ?: c.rateNow
    var month by remember { mutableStateOf(initialMonth) }
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) } ?: suggest(initialMonth).takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var mode by remember { mutableStateOf(existing?.mode ?: PayMode.UPI) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_payment_received else R.string.payment_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.field_for_month), style = MaterialTheme.typography.titleSmall)
                MonthSwitcher(month, { month = it; if (existing == null) amount = suggest(it).takeIf { a -> a > 0 }?.let(Money::toEditable).orEmpty() }, month < YearMonth.from(today).plusMonths(12))
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("pay_amount"))
                ChoiceChips(PayMode.entries, mode, { it.emoji + " " + stringResource(it.labelRes()) }, { mode = it }) { "pm_${it.code}" }
                DateButton(date, today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_paid_on))
                TextInput(note, { note = it }, stringResource(R.string.field_payment_note), max = Validation.NOTE_MAX)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(month, amount, date, mode, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("pay_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

private enum class MsgKind { REMIND, RECEIPT }

@Composable
private fun FlatMessageDialog(c: FlatCard, s: FlatState, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val f = c.flat
    val soc = s.society?.name.orEmpty()
    val greet = f.owner.ifBlank { f.occupant }.substringBefore(' ').ifBlank { f.number }
    val last = s.payments.firstOrNull()
    val templates = mapOf(
        MsgKind.REMIND to stringResource(R.string.msg_remind, greet, Money.format(c.due), f.number, c.unpaid.joinToString(", ") { Dates.month(it.month) }, soc),
        MsgKind.RECEIPT to (last?.let { stringResource(R.string.msg_receipt, soc, f.number, Money.format(it.amountPaise), Dates.month(it.month), Dates.date(it.date), stringResource(it.mode.labelRes())) }.orEmpty()),
    )
    val kinds = listOfNotNull(if (c.due > 0) MsgKind.REMIND else null, if (last != null) MsgKind.RECEIPT else null).ifEmpty { listOf(MsgKind.REMIND) }
    var kind by remember { mutableStateOf(kinds.first()) }
    var text by remember { mutableStateOf(templates.getValue(kinds.first())) }
    val number = Phone.international(f.phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, f.number)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (kinds.size > 1) ChoiceChips(kinds, kind, { stringResource(if (it == MsgKind.REMIND) R.string.msg_kind_remind else R.string.msg_kind_receipt) },
                    { kind = it; text = templates.getValue(it) }) { "mk_${it.name.lowercase()}" }
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).testTag("msg_text"))
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (f.phone.isNotBlank()) TextButton(onClick = { sms(ctx, f.phone, text); onDismiss() }) { Text(stringResource(R.string.action_sms)) }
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
