package com.mayank.staffbook.ui.screens.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.staffbook.R
import com.mayank.staffbook.domain.Entry
import com.mayank.staffbook.domain.EntryKind
import com.mayank.staffbook.domain.Mark
import com.mayank.staffbook.domain.Money
import com.mayank.staffbook.domain.MonthSummary
import com.mayank.staffbook.domain.Staff
import com.mayank.staffbook.domain.Validation
import com.mayank.staffbook.ui.StaffViewModel
import com.mayank.staffbook.ui.components.AmountText
import com.mayank.staffbook.ui.components.CardBox
import com.mayank.staffbook.ui.components.ChoiceChips
import com.mayank.staffbook.ui.components.ConfirmDialog
import com.mayank.staffbook.ui.components.DateButton
import com.mayank.staffbook.ui.components.HeroCard
import com.mayank.staffbook.ui.components.HeroLabel
import com.mayank.staffbook.ui.components.InfoRow
import com.mayank.staffbook.ui.components.ItemRow
import com.mayank.staffbook.ui.components.ListCard
import com.mayank.staffbook.ui.components.MoneyField
import com.mayank.staffbook.ui.components.MonthSwitcher
import com.mayank.staffbook.ui.components.PrimaryButton
import com.mayank.staffbook.ui.components.SectionTitle
import com.mayank.staffbook.ui.components.SubScreen
import com.mayank.staffbook.ui.components.TextInput
import com.mayank.staffbook.ui.components.dial
import com.mayank.staffbook.ui.components.shareText
import com.mayank.staffbook.ui.labelRes
import com.mayank.staffbook.ui.rateRes
import com.mayank.staffbook.util.Dates
import kotlinx.coroutines.launch
import java.time.LocalDate

private sealed interface StaffDialog {
    data class AddEntry(val kind: EntryKind, val entry: Entry?) : StaffDialog
    data class Day(val date: LocalDate) : StaffDialog
}

@Composable
fun StaffScreen(vm: StaffViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<StaffDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.staff) { if (!s.loading && s.staff == null) onBack() }
    val st = s.staff
    val slip = if (st != null && s.summary != null) salarySlip(st, s.summary!!, s.balance) else ""

    SubScreen(
        st?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_staff")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (st == null) return@SubScreen
        val sum = s.summary
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("staff"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(if (s.balance >= 0) stringResource(R.string.staff_to_pay) else stringResource(R.string.staff_advance_out))
                    AmountText(if (s.balance >= 0) s.balance else -s.balance, MaterialTheme.typography.displaySmall, Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(st.payType.rateRes(), Money.format(st.ratePaise)) + (if (st.role.isNotBlank()) " · " + st.role else ""),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            PrimaryButton(stringResource(R.string.action_pay_salary), { dialog = StaffDialog.AddEntry(EntryKind.SALARY, null) }, Modifier.testTag("pay_salary"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { dialog = StaffDialog.AddEntry(EntryKind.ADVANCE, null) }, modifier = Modifier.weight(1f).testTag("give_advance")) { Text(stringResource(R.string.action_give_advance)) }
                OutlinedButton(onClick = { dialog = StaffDialog.AddEntry(EntryKind.BONUS, null) }, modifier = Modifier.weight(1f).testTag("add_other")) { Text(stringResource(R.string.action_bonus_deduction)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { shareText(ctx, slip) }, modifier = Modifier.weight(1f).testTag("share_slip")) { Text(stringResource(R.string.action_share_slip)) }
                if (st.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, st.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            MonthSwitcher(s.month, vm::setMonth, s.canGoNext)
            if (sum != null) {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoRow(stringResource(R.string.sum_days), stringResource(R.string.sum_days_value, sum.present, sum.half, sum.absent, sum.leave))
                        if (sum.unmarked > 0) InfoRow(stringResource(R.string.sum_unmarked), sum.unmarked.toString())
                        InfoRow(stringResource(R.string.sum_payable), "%.1f".format(sum.payableDays))
                        InfoRow(stringResource(R.string.sum_earned), Money.format(sum.earnedPaise))
                        if (sum.addedPaise > 0) InfoRow(stringResource(R.string.sum_added), Money.format(sum.addedPaise))
                        InfoRow(stringResource(R.string.sum_given), Money.format(sum.givenPaise))
                    }
                }
                Text(stringResource(if (st.payType == com.mayank.staffbook.domain.PayType.MONTHLY) R.string.cal_hint_monthly else R.string.cal_hint_daily),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MonthGrid(s.month, s.marks, s.today, st) { dialog = StaffDialog.Day(it) }
            }
            SectionTitle(stringResource(R.string.staff_entries))
            if (s.entries.isEmpty()) Text(stringResource(R.string.staff_no_entries), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.entries) { e ->
                ItemRow(e.kind.emoji, e.kind.color, stringResource(e.kind.labelRes()), listOfNotNull(Dates.date(e.date), e.note.ifBlank { null }).joinToString(" · "),
                    onClick = { dialog = StaffDialog.AddEntry(e.kind, e) }) {
                    Text((if (e.kind.sign > 0) "+ " else "− ") + Money.format(e.amountPaise), style = MaterialTheme.typography.titleSmall)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        is StaffDialog.AddEntry -> EntryDialog(d.kind, d.entry, s.today, { dialog = null }, onDelete = d.entry?.let { e -> { vm.deleteEntry(e) } }) { k, amt, date, note -> vm.saveEntry(d.entry, k, amt, date, note) }
        is StaffDialog.Day -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(Dates.dayLabel(d.date)) },
            text = {
                Column {
                    Mark.entries.forEach { m ->
                        TextButton(onClick = { vm.mark(d.date, m); dialog = null }, modifier = Modifier.fillMaxWidth().testTag("day_${m.code}")) {
                            Text(m.short + "  " + stringResource(m.labelRes()), modifier = Modifier.fillMaxWidth(), color = Color(m.color))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { vm.mark(d.date, null); dialog = null }) { Text(stringResource(R.string.action_clear_mark)) } },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_staff_title), stringResource(R.string.delete_staff_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteStaff() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun salarySlip(st: Staff, m: MonthSummary, balance: Long): String = stringResource(
    R.string.msg_slip, Dates.month(m.month), st.name, m.present, m.half, m.absent, m.leave, "%.1f".format(m.payableDays),
    Money.format(m.earnedPaise + m.addedPaise), Money.format(m.givenPaise), Money.format(balance),
)

/** Month calendar: each day shows its mark (or a dot for unmarked days); tap to change. */
@Composable
private fun MonthGrid(month: java.time.YearMonth, marks: Map<LocalDate, Mark>, today: LocalDate, st: Staff, onDay: (LocalDate) -> Unit) {
    val first = month.atDay(1)
    val lead = first.dayOfWeek.value - 1
    val cells = List(lead) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row { Dates.weekdays().forEach { Text(it.take(2), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall) } }
        cells.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (0 until 7).forEach { i ->
                    val d = week.getOrNull(i)
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (d != null) {
                            val employed = d >= st.joinDate && (st.leftDate == null || d <= st.leftDate) && d <= today
                            val m = marks[d]
                            Box(
                                Modifier.fillMaxSize().background(
                                    if (m != null) Color(m.color).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (employed) 1f else 0.4f),
                                    MaterialTheme.shapes.small,
                                ).then(if (employed) Modifier.clickable { onDay(d) } else Modifier),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(d.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall,
                                        color = if (employed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                                    if (m != null) Text(m.short, style = MaterialTheme.typography.labelMedium, color = Color(m.color))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryDialog(initialKind: EntryKind, existing: Entry?, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: suspend (EntryKind, String, LocalDate, String) -> Boolean) {
    var kind by remember { mutableStateOf(existing?.kind ?: initialKind) }
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) }.orEmpty()) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val options = if (initialKind == EntryKind.SALARY || initialKind == EntryKind.ADVANCE) listOf(EntryKind.SALARY, EntryKind.ADVANCE)
        else listOf(EntryKind.BONUS, EntryKind.OVERTIME, EntryKind.DEDUCTION)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(kind.labelRes())) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(if (existing != null) EntryKind.entries else options, kind, { it.emoji + " " + stringResource(it.labelRes()) }, { kind = it }) { "ek_${it.code}" }
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("entry_amount"))
                DateButton(date, today, allowFuture = false, onPick = { date = it })
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            }
        },
        confirmButton = { TextButton(onClick = { scope.launch { if (onSave(kind, amount, date, note)) onDismiss() else invalid = true } }, modifier = Modifier.testTag("entry_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
