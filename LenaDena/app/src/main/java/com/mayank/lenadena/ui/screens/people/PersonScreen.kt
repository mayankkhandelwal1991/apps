package com.mayank.lenadena.ui.screens.people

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
import androidx.compose.material3.ButtonDefaults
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
import com.mayank.lenadena.R
import com.mayank.lenadena.domain.Dir
import com.mayank.lenadena.domain.Entry
import com.mayank.lenadena.domain.Money
import com.mayank.lenadena.domain.Phone
import com.mayank.lenadena.domain.Validation
import com.mayank.lenadena.ui.PersonState
import com.mayank.lenadena.ui.PersonViewModel
import com.mayank.lenadena.ui.components.ConfirmDialog
import com.mayank.lenadena.ui.components.DateButton
import com.mayank.lenadena.ui.components.HeroCard
import com.mayank.lenadena.ui.components.HeroLabel
import com.mayank.lenadena.ui.components.ItemRow
import com.mayank.lenadena.ui.components.ListCard
import com.mayank.lenadena.ui.components.MoneyField
import com.mayank.lenadena.ui.components.PrimaryButton
import com.mayank.lenadena.ui.components.SectionTitle
import com.mayank.lenadena.ui.components.SubScreen
import com.mayank.lenadena.ui.components.TextInput
import com.mayank.lenadena.ui.components.dial
import com.mayank.lenadena.ui.components.openWhatsApp
import com.mayank.lenadena.ui.components.shareText
import com.mayank.lenadena.ui.components.sms
import com.mayank.lenadena.ui.theme.LocalMoneyColors
import com.mayank.lenadena.util.Dates
import java.time.LocalDate

@Composable
fun PersonScreen(vm: PersonViewModel, onBack: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    var entry by remember { mutableStateOf<Entry?>(null) }
    var newDir by remember { mutableStateOf<Dir?>(null) }
    var edit by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf(false) }
    var confirmSettle by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    val gaveLabel = stringResource(R.string.entry_gave); val gotLabel = stringResource(R.string.entry_got)
    val statementTitle = c?.let { stringResource(R.string.statement_title, it.person.name) }.orEmpty()
    val statementEnd = c?.let {
        when {
            it.balance > 0 -> stringResource(R.string.statement_they_owe, Money.format(it.balance))
            it.balance < 0 -> stringResource(R.string.statement_i_owe, Money.format(-it.balance))
            else -> stringResource(R.string.settled)
        }
    }.orEmpty()
    SubScreen(
        c?.person?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = { edit = true }, modifier = Modifier.testTag("edit_person")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (c == null) return@SubScreen
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroCard {
                Column {
                    HeroLabel(stringResource(when { c.balance > 0 -> R.string.they_owe; c.balance < 0 -> R.string.you_owe; else -> R.string.settled }))
                    Text(Money.format(kotlin.math.abs(c.balance)), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    c.dueDate?.takeIf { c.balance != 0L }?.let { Text(stringResource(R.string.due_on, Dates.date(it)), style = MaterialTheme.typography.bodyMedium, color = Color.White) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(stringResource(R.string.action_gave), { newDir = Dir.GAVE }, Modifier.weight(1f).testTag("gave"), container = mc.expense)
                PrimaryButton(stringResource(R.string.action_got), { newDir = Dir.GOT }, Modifier.weight(1f).testTag("got"), container = mc.income)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (c.balance != 0L) OutlinedButton(onClick = { message = true }, modifier = Modifier.weight(1f).testTag("remind")) { Text(stringResource(R.string.action_remind)) }
                OutlinedButton(onClick = { shareText(ctx, statement(statementTitle, statementEnd, s, gaveLabel, gotLabel)) }, modifier = Modifier.weight(1f).testTag("share")) { Text(stringResource(R.string.action_share)) }
                if (c.person.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, c.person.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            if (c.balance != 0L) TextButton(onClick = { confirmSettle = true }, modifier = Modifier.testTag("settle")) { Text(stringResource(R.string.action_settle)) }
            SectionTitle(stringResource(R.string.entries))
            if (s.rows.isEmpty()) Text(stringResource(R.string.no_entries_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.rows) { (e, bal) ->
                val gave = e.dir == Dir.GAVE
                ItemRow(if (gave) "↗" else "↙", if (gave) 0xFFC62828 else 0xFF2E7D32, (if (gave) gaveLabel else gotLabel) + (if (e.note.isNotBlank()) " · " + e.note else ""),
                    Dates.date(e.date) + " · " + stringResource(R.string.balance_after, balanceText(bal)) + (e.dueDate?.let { " · " + stringResource(R.string.due_on, Dates.shortDate(it)) } ?: ""),
                    onClick = { entry = e }, modifier = Modifier.testTag("entry_${e.id}")) {
                    Text(Money.format(e.amountPaise), style = MaterialTheme.typography.titleSmall, color = if (gave) mc.expense else mc.income)
                }
            }
            if (c.person.note.isNotBlank()) Text(c.person.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
        }
    }
    if (c != null && (newDir != null || entry != null)) {
        val e = entry
        EntryDialog(e, e?.dir ?: newDir!!, s.today, { newDir = null; entry = null }, onDelete = e?.let { { vm.deleteEntry(it) } }) { d, a, date, n, due -> vm.saveEntry(e, d, a, date, n, due) }
    }
    if (c != null && edit) PersonDialog(c.person, { edit = false }, vm::savePerson)
    if (c != null && message) MessageDialog(c.person.name, c.person.phone, c.balance, c.dueDate) { message = false }
    if (c != null && confirmSettle) ConfirmDialog(
        stringResource(R.string.settle_title), stringResource(if (c.balance > 0) R.string.settle_body_get else R.string.settle_body_give, Money.format(kotlin.math.abs(c.balance))),
        stringResource(R.string.action_settle), onConfirm = { vm.settle(s.today) }, onDismiss = { confirmSettle = false }, destructive = false,
    )
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_person_title), stringResource(R.string.delete_person_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun balanceText(b: Long): String = when {
    b > 0 -> stringResource(R.string.bal_get, Money.format(b))
    b < 0 -> stringResource(R.string.bal_give, Money.format(-b))
    else -> stringResource(R.string.bal_zero)
}

private fun statement(title: String, end: String, s: PersonState, gave: String, got: String): String = buildString {
    append(title).append('\n')
    s.rows.reversed().forEach { (e, _) ->
        append(Dates.date(e.date)).append(" – ").append(if (e.dir == Dir.GAVE) gave else got).append(' ').append(Money.format(e.amountPaise))
        if (e.note.isNotBlank()) append(" (").append(e.note).append(')')
        append('\n')
    }
    append(end)
}

@Composable
private fun EntryDialog(existing: Entry?, dir: Dir, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: (Dir, String, LocalDate, String, LocalDate?) -> Boolean) {
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) }.orEmpty()) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var due by remember { mutableStateOf(existing?.dueDate) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (dir == Dir.GAVE) R.string.action_gave else R.string.action_got)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(if (dir == Dir.GAVE) R.string.gave_help else R.string.got_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("entry_amount"))
                DateButton(date, today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_date))
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.field_entry_note_hint))
                if (due == null) OutlinedButton(onClick = { due = today.plusDays(30) }, modifier = Modifier.fillMaxWidth().testTag("add_due")) {
                    Text(stringResource(if (dir == Dir.GAVE) R.string.action_add_return_date else R.string.action_add_repay_date))
                } else Row(verticalAlignment = Alignment.CenterVertically) {
                    DateButton(due!!, today, allowFuture = true, onPick = { due = it }, modifier = Modifier.weight(1f), label = stringResource(R.string.field_due))
                    TextButton(onClick = { due = null }) { Text(stringResource(R.string.action_clear)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(dir, amount, date, note, due)) onDismiss() else invalid = true }, modifier = Modifier.testTag("entry_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun MessageDialog(name: String, phone: String, balance: Long, due: LocalDate?, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val greet = name.substringBefore(' ')
    val amt = Money.format(kotlin.math.abs(balance))
    val initial = if (balance > 0) {
        if (due != null) stringResource(R.string.msg_get_due, greet, amt, Dates.date(due)) else stringResource(R.string.msg_get, greet, amt)
    } else stringResource(R.string.msg_give, greet, amt)
    var text by remember { mutableStateOf(initial) }
    val number = Phone.international(phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp).testTag("msg_text"))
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
