package com.mayank.doodhhisaab.ui.screens.service

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.doodhhisaab.R
import com.mayank.doodhhisaab.domain.Mode
import com.mayank.doodhhisaab.domain.Money
import com.mayank.doodhhisaab.domain.MonthBill
import com.mayank.doodhhisaab.domain.Payment
import com.mayank.doodhhisaab.domain.Phone
import com.mayank.doodhhisaab.domain.Qty
import com.mayank.doodhhisaab.domain.Service
import com.mayank.doodhhisaab.domain.ServiceCard
import com.mayank.doodhhisaab.domain.Validation
import com.mayank.doodhhisaab.ui.ServiceState
import com.mayank.doodhhisaab.ui.ServiceViewModel
import com.mayank.doodhhisaab.ui.components.CardBox
import com.mayank.doodhhisaab.ui.components.ConfirmDialog
import com.mayank.doodhhisaab.ui.components.DateButton
import com.mayank.doodhhisaab.ui.components.HeroCard
import com.mayank.doodhhisaab.ui.components.HeroLabel
import com.mayank.doodhhisaab.ui.components.InfoRow
import com.mayank.doodhhisaab.ui.components.ItemRow
import com.mayank.doodhhisaab.ui.components.ListCard
import com.mayank.doodhhisaab.ui.components.MoneyField
import com.mayank.doodhhisaab.ui.components.MonthSwitcher
import com.mayank.doodhhisaab.ui.components.PrimaryButton
import com.mayank.doodhhisaab.ui.components.SectionTitle
import com.mayank.doodhhisaab.ui.components.SubScreen
import com.mayank.doodhhisaab.ui.components.TextInput
import com.mayank.doodhhisaab.ui.components.dial
import com.mayank.doodhhisaab.ui.components.openWhatsApp
import com.mayank.doodhhisaab.ui.components.shareText
import com.mayank.doodhhisaab.ui.labelRes
import com.mayank.doodhhisaab.ui.theme.LocalMoneyColors
import com.mayank.doodhhisaab.util.Dates
import java.time.LocalDate

private sealed interface SvcDialog {
    data class Day(val date: LocalDate) : SvcDialog
    data class Pay(val payment: Payment?) : SvcDialog
}

@Composable
fun ServiceScreen(vm: ServiceViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<SvcDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val c = s.card
    SubScreen(
        c?.service?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_service")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        val bill = s.bill
        if (c == null || bill == null) return@SubScreen
        val sv = c.service
        val shareTextValue = billText(sv, bill, s, c)
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("service"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(sv.kind.emoji + " " + stringResource(R.string.bills_total, Dates.month(s.month)))
                    Text(Money.format(bill.amountPaise), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (c.balance > 0) stringResource(R.string.balance_due, Money.format(c.balance))
                        else if (c.balance < 0) stringResource(R.string.paid_ahead, Money.format(-c.balance)) else stringResource(R.string.settled),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White,
                    )
                }
            }
            MonthSwitcher(s.month, vm::setMonth, s.canGoNext)
            Text(stringResource(R.string.calendar_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            MonthGrid(s, sv) { dialog = SvcDialog.Day(it) }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (sv.mode == Mode.MONTHLY) {
                        InfoRow(stringResource(R.string.days_came), bill.deliveredDays.toString())
                        InfoRow(stringResource(R.string.days_absent), bill.missedDays.toString())
                        InfoRow(stringResource(R.string.monthly_pay), bill.rates.joinToString(" / ") { Money.format(it) })
                        if (sv.deductAbsence) Text(stringResource(R.string.deduct_on), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        InfoRow(stringResource(R.string.days_delivered), bill.deliveredDays.toString())
                        InfoRow(stringResource(R.string.total_qty), Qty.format(bill.totalMilli) + " " + stringResource(sv.unit.labelRes()))
                        InfoRow(stringResource(R.string.rate), bill.rates.joinToString(" / ") { Money.format(it) } + " / " + stringResource(sv.unit.labelRes()))
                        if (bill.missedDays > 0) InfoRow(stringResource(R.string.days_missed), bill.missed.joinToString(", ") { it.dayOfMonth.toString() })
                    }
                    InfoRow(stringResource(R.string.bill_amount), Money.format(bill.amountPaise))
                    InfoRow(stringResource(R.string.paid_in_month), Money.format(s.paidInMonth))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PrimaryButton(stringResource(R.string.action_paid), { dialog = SvcDialog.Pay(null) }, Modifier.weight(1f).testTag("add_payment"))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                val number = Phone.international(sv.phone)
                OutlinedButton(onClick = { if (number == null || !openWhatsApp(ctx, number, shareTextValue)) shareText(ctx, shareTextValue) }, modifier = Modifier.weight(1f).testTag("share_bill")) {
                    Text(stringResource(R.string.action_share_bill))
                }
                if (sv.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, sv.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            SectionTitle(stringResource(R.string.payments))
            if (s.payments.isEmpty()) Text(stringResource(R.string.no_payments), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.payments) { p ->
                ItemRow("💵", 0xFF2E7D32, Dates.date(p.date), p.note.ifBlank { null }, onClick = { dialog = SvcDialog.Pay(p) }) {
                    Text(Money.format(p.amountPaise), style = MaterialTheme.typography.titleSmall)
                }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(stringResource(R.string.started_on), Dates.date(sv.start))
                    sv.end?.let { InfoRow(stringResource(R.string.stopped_on), Dates.date(it)) }
                    InfoRow(stringResource(R.string.total_billed), Money.format(c.billed))
                    InfoRow(stringResource(R.string.total_paid), Money.format(c.paid))
                }
            }
            OutlinedButton(onClick = { vm.setStopped(!sv.stopped) }, modifier = Modifier.fillMaxWidth().testTag("stop")) {
                Text(stringResource(if (sv.stopped) R.string.action_restart else R.string.action_stop))
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        is SvcDialog.Day -> c?.let { DayDialog(it.service, d.date, s.qty[d.date] ?: 0, { dialog = null }) { q -> vm.setDay(d.date, q) } }
        is SvcDialog.Pay -> PaymentDialog(d.payment, if (d.payment == null && c != null) c.balance.coerceAtLeast(0) else 0, s.today, { dialog = null },
            onDelete = d.payment?.let { p -> { vm.deletePayment(p) } }) { a, date, n -> vm.savePayment(d.payment, a, date, n) }
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_service_title), stringResource(R.string.delete_service_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteService() }, onDismiss = { confirmDelete = false },
    )
}

/** Days of the month in weeks (Monday first), each showing that day's quantity. */
@Composable
private fun MonthGrid(s: ServiceState, sv: Service, onDay: (LocalDate) -> Unit) {
    val mc = LocalMoneyColors.current
    val first = s.month.atDay(1)
    val lead = first.dayOfWeek.value - 1
    val cells = List(lead) { null } + (1..s.month.lengthOfMonth()).map { s.month.atDay(it) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row { Dates.weekdays().forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall) } }
        cells.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (0 until 7).forEach { i ->
                    val d = week.getOrNull(i)
                    Box(Modifier.weight(1f).aspectRatio(0.85f)) {
                        if (d != null) {
                            val q = s.qty[d]
                            val future = d > s.today || !sv.activeOn(d)
                            val usual = if (sv.comesOn(d.dayOfWeek)) sv.usualMilli else 0
                            val bg = when {
                                future || q == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                q == 0 && usual > 0 -> mc.expenseContainer
                                q == 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                else -> mc.incomeContainer
                            }
                            Column(
                                Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)).background(bg)
                                    .then(if (d in s.changed) Modifier.border(2.dp, mc.warning, RoundedCornerShape(8.dp)) else Modifier)
                                    .then(if (!future) Modifier.clickable { onDay(d) } else Modifier)
                                    .testTag("day_${d.dayOfMonth}"),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                            ) {
                                Text(d.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (!future && q != null) Text(
                                    if (sv.mode == Mode.MONTHLY) (if (q > 0) "✓" else "✗") else if (q == 0) "–" else Qty.format(q),
                                    style = MaterialTheme.typography.labelLarge, maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun billText(sv: Service, bill: MonthBill, s: ServiceState, c: ServiceCard): String {
    val unit = stringResource(sv.unit.labelRes())
    val lines = ArrayList<String>()
    lines += stringResource(R.string.share_title, sv.name, Dates.month(s.month))
    if (sv.mode == Mode.MONTHLY) {
        lines += stringResource(R.string.share_month_line, bill.deliveredDays, bill.missedDays)
    } else {
        lines += stringResource(R.string.share_unit_line, bill.deliveredDays, Qty.format(bill.totalMilli), unit, bill.rates.joinToString(" / ") { Money.format(it) })
        if (bill.missed.isNotEmpty()) lines += stringResource(R.string.share_missed, bill.missed.joinToString(", ") { it.dayOfMonth.toString() })
    }
    lines += stringResource(R.string.share_amount, Money.format(bill.amountPaise))
    if (s.paidInMonth > 0) lines += stringResource(R.string.share_paid, Money.format(s.paidInMonth))
    lines += stringResource(R.string.share_balance, Money.format(c.balance.coerceAtLeast(0)))
    lines += stringResource(R.string.share_footer)
    return lines.joinToString("\n")
}

@Composable
private fun DayDialog(sv: Service, date: LocalDate, current: Int, onDismiss: () -> Unit, onSet: (Int?) -> Unit) {
    var q by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Dates.dayLabel(date)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (sv.mode == Mode.MONTHLY) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = q > 0, onClick = { q = 1000 }, label = { Text("✅ " + stringResource(R.string.came)) })
                    FilterChip(selected = q == 0, onClick = { q = 0 }, label = { Text("❌ " + stringResource(R.string.absent)) })
                } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilledTonalIconButton(onClick = { q = (q - sv.unit.step).coerceAtLeast(0) }, enabled = q > 0) { Text("−", style = MaterialTheme.typography.titleLarge) }
                    Text(if (q == 0) stringResource(R.string.not_delivered) else Qty.format(q) + " " + stringResource(sv.unit.labelRes()),
                        style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("dlg_qty"))
                    FilledTonalIconButton(onClick = { q = (q + sv.unit.step).coerceAtMost(Validation.QTY_MAX) }, modifier = Modifier.testTag("dlg_plus")) { Text("+", style = MaterialTheme.typography.titleLarge) }
                }
                TextButton(onClick = { onSet(null); onDismiss() }) { Text(stringResource(R.string.action_back_to_usual)) }
            }
        },
        confirmButton = { TextButton(onClick = { onSet(q); onDismiss() }, modifier = Modifier.testTag("dlg_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun PaymentDialog(existing: Payment?, suggested: Long, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: (String, LocalDate, String) -> Boolean) {
    var amount by remember { mutableStateOf(existing?.let { Money.toEditable(it.amountPaise) } ?: if (suggested > 0) Money.toEditable(suggested) else "") }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_paid else R.string.payment_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MoneyField(amount, { amount = it; invalid = false }, stringResource(R.string.field_amount), isError = invalid,
                    supporting = if (invalid) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("pay_amount"))
                DateButton(date, today, allowFuture = false, onPick = { date = it })
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(amount, date, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("pay_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
