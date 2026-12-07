package com.mayank.gymdesk.ui.screens.members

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
import androidx.compose.material3.Switch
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
import com.mayank.gymdesk.R
import com.mayank.gymdesk.domain.MemberCard
import com.mayank.gymdesk.domain.Members
import com.mayank.gymdesk.domain.Membership
import com.mayank.gymdesk.domain.Money
import com.mayank.gymdesk.domain.PayMode
import com.mayank.gymdesk.domain.Payment
import com.mayank.gymdesk.domain.Phone
import com.mayank.gymdesk.domain.Plan
import com.mayank.gymdesk.domain.Status
import com.mayank.gymdesk.domain.Validation
import com.mayank.gymdesk.ui.MemberViewModel
import com.mayank.gymdesk.ui.components.CardBox
import com.mayank.gymdesk.ui.components.ChoiceChips
import com.mayank.gymdesk.ui.components.ConfirmDialog
import com.mayank.gymdesk.ui.components.DateButton
import com.mayank.gymdesk.ui.components.HeroCard
import com.mayank.gymdesk.ui.components.HeroLabel
import com.mayank.gymdesk.ui.components.InfoRow
import com.mayank.gymdesk.ui.components.ItemRow
import com.mayank.gymdesk.ui.components.ListCard
import com.mayank.gymdesk.ui.components.MoneyField
import com.mayank.gymdesk.ui.components.PrimaryButton
import com.mayank.gymdesk.ui.components.SectionTitle
import com.mayank.gymdesk.ui.components.SubScreen
import com.mayank.gymdesk.ui.components.TextInput
import com.mayank.gymdesk.ui.components.dial
import com.mayank.gymdesk.ui.components.openWhatsApp
import com.mayank.gymdesk.ui.components.shareText
import com.mayank.gymdesk.ui.components.sms
import com.mayank.gymdesk.ui.endsText
import com.mayank.gymdesk.ui.labelRes
import com.mayank.gymdesk.ui.lengthText
import com.mayank.gymdesk.util.Dates
import java.time.LocalDate

private sealed interface MDialog {
    data object Renew : MDialog
    data object Message : MDialog
    data class Pay(val payment: Payment?) : MDialog
    data class Ship(val ship: Membership) : MDialog
}

@Composable
fun MemberScreen(vm: MemberViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<MDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.member?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_member")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        val m = c.member
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("member"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(c.latest?.planName ?: stringResource(R.string.no_plan))
                    Text(c.daysLeft?.let { endsText(it) } ?: stringResource(R.string.no_plan_body), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    c.latest?.let { Text(stringResource(R.string.period_line, Dates.date(it.start), Dates.date(it.end)), style = MaterialTheme.typography.bodyMedium, color = Color.White) }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        when {
                            c.due > 0 -> stringResource(R.string.fee_due, Money.format(c.due))
                            c.advance > 0 -> stringResource(R.string.fee_advance, Money.format(c.advance))
                            else -> stringResource(R.string.fee_clear)
                        }, style = MaterialTheme.typography.bodyMedium, color = Color.White,
                    )
                }
            }
            PrimaryButton(stringResource(R.string.action_renew), { dialog = MDialog.Renew }, Modifier.testTag("renew"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dialog = MDialog.Pay(null) }, modifier = Modifier.weight(1f).testTag("add_payment")) { Text(stringResource(R.string.action_fee_received)) }
                OutlinedButton(onClick = { dialog = MDialog.Message }, modifier = Modifier.weight(1f).testTag("message")) { Text(stringResource(R.string.action_message)) }
            }
            if (c.status == Status.ACTIVE || c.status == Status.ENDING) CardBox {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.checkin_today), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.visits_month, s.visitsThisMonth), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(c.checkedInToday, vm::toggleCheckIn, modifier = Modifier.testTag("checkin"))
                }
            }
            if (s.checkIns.isNotEmpty()) Text(stringResource(R.string.last_visits, s.checkIns.take(6).joinToString(", ") { Dates.shortDate(it.date) }),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SectionTitle(stringResource(R.string.memberships))
            if (s.ships.isEmpty()) Text(stringResource(R.string.no_memberships), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.ships) { sh ->
                ItemRow("🗓️", 0xFF283593, sh.planName, Dates.date(sh.start) + " – " + Dates.date(sh.end), onClick = { dialog = MDialog.Ship(sh) }) {
                    Text(Money.format(sh.pricePaise), style = MaterialTheme.typography.titleSmall)
                }
            }
            SectionTitle(stringResource(R.string.payments))
            if (s.payments.isEmpty()) Text(stringResource(R.string.no_payments), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.payments) { p ->
                ItemRow(p.mode.emoji, 0xFF2E7D32, stringResource(p.mode.labelRes()) + " · " + Dates.date(p.date), p.note.ifBlank { null }, onClick = { dialog = MDialog.Pay(p) }) {
                    Text(Money.format(p.amountPaise), style = MaterialTheme.typography.titleSmall)
                }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(stringResource(R.string.joined_on), Dates.date(m.joined))
                    if (m.phone.isNotBlank()) InfoRow(stringResource(R.string.field_phone_short), m.phone)
                    if (m.batch.isNotBlank()) InfoRow(stringResource(R.string.field_batch_short), m.batch)
                    if (m.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), m.note)
                    InfoRow(stringResource(R.string.total_fees), Money.format(c.charged))
                    InfoRow(stringResource(R.string.total_paid), Money.format(c.paid))
                }
            }
            if (m.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, m.phone) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_call)) }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        MDialog.Renew -> c?.let { RenewDialog(it, s.plans, s.today, { dialog = null }) { n, st, en, pr, pd, md -> vm.renew(n, st, en, pr, pd, md) } }
        MDialog.Message -> c?.let { MessageDialog(it) { dialog = null } }
        is MDialog.Pay -> PaymentDialog(d.payment, if (d.payment == null) c?.due ?: 0 else 0, s.today, { dialog = null },
            onDelete = d.payment?.let { p -> { vm.deletePayment(p) } }) { a, date, md, n -> vm.savePayment(d.payment, a, date, md, n) }
        is MDialog.Ship -> ConfirmDialog(stringResource(R.string.delete_ship_title), stringResource(R.string.delete_ship_body, d.ship.planName, Dates.date(d.ship.start)),
            stringResource(R.string.action_delete), onConfirm = { vm.deleteMembership(d.ship) }, onDismiss = { dialog = null })
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_member_title), stringResource(R.string.delete_member_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteMember() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun RenewDialog(c: MemberCard, plans: List<Plan>, today: LocalDate, onDismiss: () -> Unit, onSave: (String, LocalDate, LocalDate, String, String, PayMode) -> Boolean) {
    val last = plans.firstOrNull { it.name == c.latest?.planName } ?: plans.firstOrNull()
    var plan by remember { mutableStateOf(last) }
    var start by remember { mutableStateOf(Members.renewStart(c.latest, today)) }
    var price by remember { mutableStateOf(last?.let { if (it.pricePaise > 0) Money.toEditable(it.pricePaise) else "" }.orEmpty()) }
    var paid by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(PayMode.CASH) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_renew)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (plans.isEmpty()) Text(stringResource(R.string.renew_no_plans), color = MaterialTheme.colorScheme.error)
                else ChoiceChips(plans, plan, { it.name + " · " + it.lengthText() }, { plan = it; price = if (it.pricePaise > 0) Money.toEditable(it.pricePaise) else ""; invalid = false }) { "rp_${it.id}" }
                DateButton(start, today, allowFuture = true, onPick = { start = it }, label = stringResource(R.string.field_from))
                plan?.let { Text(stringResource(R.string.renew_until, Dates.date(it.endFor(start))), style = MaterialTheme.typography.bodyMedium) }
                MoneyField(price, { price = it; invalid = false }, stringResource(R.string.field_fee), isError = invalid, modifier = Modifier.testTag("renew_price"))
                MoneyField(paid, { paid = it; invalid = false }, stringResource(R.string.field_paid_now), modifier = Modifier.testTag("renew_paid"))
                TextButton(onClick = { paid = price }) { Text(stringResource(R.string.action_paid_full)) }
                if (paid.isNotBlank()) ChoiceChips(PayMode.entries, mode, { it.emoji + " " + stringResource(it.labelRes()) }, { mode = it }) { "rm_${it.code}" }
                if (invalid) Text(stringResource(R.string.error_amount), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(enabled = plan != null, onClick = {
                val p = plan ?: return@TextButton
                if (onSave(p.name, start, p.endFor(start), price, paid, mode)) onDismiss() else invalid = true
            }, modifier = Modifier.testTag("renew_save")) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

private enum class MsgKind { RENEW, FEE, WELCOME }

@Composable
private fun MessageDialog(c: MemberCard, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val name = c.member.name.substringBefore(' ')
    val end = c.latest?.end
    val templates = mapOf(
        MsgKind.RENEW to when {
            end == null -> stringResource(R.string.msg_join, name)
            end < c.today -> stringResource(R.string.msg_expired, name, Dates.date(end))
            else -> stringResource(R.string.msg_ending, name, Dates.date(end))
        },
        MsgKind.FEE to stringResource(R.string.msg_fee, name, Money.format(c.due)),
        MsgKind.WELCOME to stringResource(R.string.msg_welcome, name, c.latest?.planName.orEmpty(), end?.let { Dates.date(it) }.orEmpty()),
    )
    val kinds = listOfNotNull(MsgKind.RENEW, if (c.due > 0) MsgKind.FEE else null, if (c.latest != null) MsgKind.WELCOME else null)
    val initial = if (c.due > 0 && c.status == Status.ACTIVE) MsgKind.FEE else MsgKind.RENEW
    var kind by remember { mutableStateOf(initial) }
    var text by remember { mutableStateOf(templates[initial].orEmpty()) }
    val number = Phone.international(c.member.phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, c.member.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(kinds, kind, {
                    stringResource(when (it) { MsgKind.RENEW -> R.string.msg_kind_renew; MsgKind.FEE -> R.string.msg_kind_fee; MsgKind.WELCOME -> R.string.msg_kind_welcome })
                }, { kind = it; text = templates[it].orEmpty() }) { "mk_${it.name.lowercase()}" }
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).testTag("msg_text"))
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (c.member.phone.isNotBlank()) TextButton(onClick = { sms(ctx, c.member.phone, text); onDismiss() }) { Text(stringResource(R.string.action_sms)) }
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
        title = { Text(stringResource(if (existing == null) R.string.action_fee_received else R.string.payment_edit)) },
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
