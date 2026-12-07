package com.mayank.tuitionfees.ui.screens.students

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.domain.FeeStatus
import com.mayank.tuitionfees.domain.Fees
import com.mayank.tuitionfees.domain.Money
import com.mayank.tuitionfees.domain.PayMode
import com.mayank.tuitionfees.domain.Payment
import com.mayank.tuitionfees.domain.Phone
import com.mayank.tuitionfees.domain.StudentCard
import com.mayank.tuitionfees.domain.Validation
import com.mayank.tuitionfees.ui.StudentState
import com.mayank.tuitionfees.ui.StudentViewModel
import com.mayank.tuitionfees.ui.components.CardBox
import com.mayank.tuitionfees.ui.components.ChoiceChips
import com.mayank.tuitionfees.ui.components.ConfirmDialog
import com.mayank.tuitionfees.ui.components.DateButton
import com.mayank.tuitionfees.ui.components.HeroCard
import com.mayank.tuitionfees.ui.components.HeroLabel
import com.mayank.tuitionfees.ui.components.InfoRow
import com.mayank.tuitionfees.ui.components.ItemRow
import com.mayank.tuitionfees.ui.components.ListCard
import com.mayank.tuitionfees.ui.components.MoneyField
import com.mayank.tuitionfees.ui.components.MonthSwitcher
import com.mayank.tuitionfees.ui.components.PrimaryButton
import com.mayank.tuitionfees.ui.components.SectionTitle
import com.mayank.tuitionfees.ui.components.SubScreen
import com.mayank.tuitionfees.ui.components.TextInput
import com.mayank.tuitionfees.ui.components.dial
import com.mayank.tuitionfees.ui.components.openWhatsApp
import com.mayank.tuitionfees.ui.components.shareText
import com.mayank.tuitionfees.ui.components.sms
import com.mayank.tuitionfees.ui.labelRes
import com.mayank.tuitionfees.ui.theme.LocalMoneyColors
import com.mayank.tuitionfees.util.Dates
import java.time.LocalDate
import java.time.YearMonth

private sealed interface SDialog {
    data object Message : SDialog
    data class Pay(val payment: Payment?) : SDialog
}

@Composable
fun StudentScreen(vm: StudentViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var dialog by remember { mutableStateOf<SDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var attMonth by remember { mutableStateOf<YearMonth?>(null) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.student?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_student")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        val st = c.student
        val month = attMonth ?: YearMonth.from(s.today)
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("student"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(listOfNotNull(c.batch?.name, if (c.feeNow > 0) stringResource(R.string.fee_per_month, Money.format(c.feeNow)) else null).joinToString(" · ").ifBlank { stringResource(R.string.no_batch) })
                    Text(if (c.due > 0) stringResource(R.string.fee_due, Money.format(c.due)) else stringResource(R.string.fee_clear), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    if (c.unpaidMonths.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.months_due, c.unpaidMonths.joinToString(", ") { Dates.shortMonth(it.month) }), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            PrimaryButton(stringResource(R.string.action_fee_received), { dialog = SDialog.Pay(null) }, Modifier.testTag("add_payment"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dialog = SDialog.Message }, modifier = Modifier.weight(1f).testTag("message")) { Text(stringResource(R.string.action_message)) }
                if (st.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, st.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            SectionTitle(stringResource(R.string.fee_months))
            val shown = c.months.takeLast(12).reversed()
            if (shown.isEmpty()) Text(stringResource(R.string.no_fee_months), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(shown) { m ->
                val (emoji, color) = when (m.status) { FeeStatus.PAID -> "✅" to 0xFF2E7D32; FeeStatus.PARTIAL -> "🟡" to 0xFFEF6C00; FeeStatus.NONE -> "➖" to 0xFF78909C; else -> "⏳" to 0xFFC62828 }
                ItemRow(emoji, color, Dates.month(m.month), stringResource(R.string.month_fee_line, Money.format(m.fee), Money.format(m.paid))) {
                    if (m.due > 0) Text(Money.format(m.due), style = MaterialTheme.typography.titleSmall, color = mc.expense)
                }
            }
            SectionTitle(stringResource(R.string.attendance))
            MonthSwitcher(month, { attMonth = it }, month < YearMonth.from(s.today))
            AttendanceCard(s, month)
            SectionTitle(stringResource(R.string.payments))
            if (s.payments.isEmpty()) Text(stringResource(R.string.no_payments), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.payments) { p ->
                ItemRow(p.mode.emoji, 0xFF2E7D32, stringResource(R.string.payment_for, Dates.month(p.month)), Dates.date(p.date) + " · " + stringResource(p.mode.labelRes()) + (if (p.note.isNotBlank()) " · " + p.note else ""),
                    onClick = { dialog = SDialog.Pay(p) }) { Text(Money.format(p.amountPaise), style = MaterialTheme.typography.titleSmall) }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (st.parent.isNotBlank()) InfoRow(stringResource(R.string.field_parent_short), st.parent)
                    if (st.phone.isNotBlank()) InfoRow(stringResource(R.string.field_phone_short), st.phone)
                    if (st.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), st.note)
                    InfoRow(stringResource(R.string.joined_on), Dates.date(st.joined))
                    st.left?.let { InfoRow(stringResource(R.string.left_label), Dates.date(it)) }
                }
            }
            OutlinedButton(onClick = { vm.setLeft(st.left == null) }, modifier = Modifier.fillMaxWidth().testTag("left")) {
                Text(stringResource(if (st.left == null) R.string.action_left else R.string.action_rejoin))
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        SDialog.Message -> c?.let { MessageDialog(it, s) { dialog = null } }
        is SDialog.Pay -> c?.let { card ->
            val first = Fees.nextMonthToPay(card, s.today)
            PaymentDialog(d.payment, card, d.payment?.month ?: first, s.today, { dialog = null }, onDelete = d.payment?.let { p -> { vm.deletePayment(p) } }) { m, a, date, md, n ->
                vm.savePayment(d.payment, m, a, date, md, n)
            }
        }
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_student_title), stringResource(R.string.delete_student_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteStudent() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun AttendanceCard(s: StudentState, m: YearMonth) {
    val present = s.presentIn(m); val absent = s.absentIn(m)
    CardBox {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            InfoRow(stringResource(R.string.present_days), present.toString())
            InfoRow(stringResource(R.string.absent_days), absent.size.toString())
            if (present + absent.size > 0) InfoRow(stringResource(R.string.attendance_pct), (present * 100 / (present + absent.size)).toString() + "%")
            if (absent.isNotEmpty()) Text(stringResource(R.string.absent_on, absent.joinToString(", ") { it.dayOfMonth.toString() }), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private enum class MsgKind { FEE, ATTENDANCE, RECEIPT }

@Composable
private fun MessageDialog(c: StudentCard, s: StudentState, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val st = c.student
    val greet = st.parent.ifBlank { st.name }.substringBefore(' ')
    val m = YearMonth.from(s.today)
    val absent = s.absentIn(m)
    val last = s.payments.firstOrNull()
    val templates = mapOf(
        MsgKind.FEE to stringResource(R.string.msg_fee, greet, st.name, Money.format(c.due), c.unpaidMonths.joinToString(", ") { Dates.month(it.month) }),
        MsgKind.ATTENDANCE to stringResource(R.string.msg_attendance, greet, st.name, Dates.month(m), s.presentIn(m), absent.size) +
            (if (absent.isNotEmpty()) " " + stringResource(R.string.msg_absent_on, absent.joinToString(", ") { Dates.shortDate(it) }) else ""),
        MsgKind.RECEIPT to (last?.let { stringResource(R.string.msg_receipt, greet, Money.format(it.amountPaise), st.name, Dates.month(it.month), Dates.date(it.date)) }.orEmpty()),
    )
    val kinds = listOfNotNull(if (c.due > 0) MsgKind.FEE else null, MsgKind.ATTENDANCE, if (last != null) MsgKind.RECEIPT else null)
    var kind by remember { mutableStateOf(kinds.first()) }
    var text by remember { mutableStateOf(templates[kinds.first()].orEmpty()) }
    val number = Phone.international(st.phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, st.parent.ifBlank { st.name })) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(kinds, kind, {
                    stringResource(when (it) { MsgKind.FEE -> R.string.msg_kind_fee; MsgKind.ATTENDANCE -> R.string.msg_kind_attendance; MsgKind.RECEIPT -> R.string.msg_kind_receipt })
                }, { kind = it; text = templates[it].orEmpty() }) { "mk_${it.name.lowercase()}" }
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).testTag("msg_text"))
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (st.phone.isNotBlank()) TextButton(onClick = { sms(ctx, st.phone, text); onDismiss() }) { Text(stringResource(R.string.action_sms)) }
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
private fun PaymentDialog(
    existing: Payment?, c: StudentCard, initialMonth: YearMonth, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?,
    onSave: (YearMonth, String, LocalDate, PayMode, String) -> Boolean,
) {
    var month by remember { mutableStateOf(initialMonth) }
    fun suggest(m: YearMonth): Long = c.inMonth(m)?.due?.takeIf { it > 0 } ?: c.feeNow
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) } ?: suggest(initialMonth).takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var mode by remember { mutableStateOf(existing?.mode ?: PayMode.CASH) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_fee_received else R.string.payment_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.field_for_month), style = MaterialTheme.typography.titleSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MonthSwitcher(month, {
                        month = it
                        if (existing == null) amount = suggest(it).takeIf { a -> a > 0 }?.let(Money::toEditable).orEmpty()
                    }, month < YearMonth.from(today).plusMonths(3))
                }
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("pay_amount"))
                ChoiceChips(PayMode.entries, mode, { it.emoji + " " + stringResource(it.labelRes()) }, { mode = it }) { "pm_${it.code}" }
                DateButton(date, today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_paid_on))
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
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
