package com.mayank.tiffinbook.ui.screens.customer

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.mayank.tiffinbook.R
import com.mayank.tiffinbook.domain.Bills
import com.mayank.tiffinbook.domain.Customer
import com.mayank.tiffinbook.domain.CustomerCard
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.domain.Money
import com.mayank.tiffinbook.domain.MonthBill
import com.mayank.tiffinbook.domain.PayMode
import com.mayank.tiffinbook.domain.Payment
import com.mayank.tiffinbook.domain.Phone
import com.mayank.tiffinbook.domain.Plan
import com.mayank.tiffinbook.domain.Validation
import com.mayank.tiffinbook.ui.CustomerState
import com.mayank.tiffinbook.ui.CustomerViewModel
import com.mayank.tiffinbook.ui.components.CardBox
import com.mayank.tiffinbook.ui.components.ChoiceChips
import com.mayank.tiffinbook.ui.components.ConfirmDialog
import com.mayank.tiffinbook.ui.components.DateButton
import com.mayank.tiffinbook.ui.components.HeroCard
import com.mayank.tiffinbook.ui.components.HeroLabel
import com.mayank.tiffinbook.ui.components.InfoRow
import com.mayank.tiffinbook.ui.components.ItemRow
import com.mayank.tiffinbook.ui.components.ListCard
import com.mayank.tiffinbook.ui.components.MoneyField
import com.mayank.tiffinbook.ui.components.MonthSwitcher
import com.mayank.tiffinbook.ui.components.PrimaryButton
import com.mayank.tiffinbook.ui.components.SectionTitle
import com.mayank.tiffinbook.ui.components.SubScreen
import com.mayank.tiffinbook.ui.components.TextInput
import com.mayank.tiffinbook.ui.components.dial
import com.mayank.tiffinbook.ui.components.openWhatsApp
import com.mayank.tiffinbook.ui.components.shareText
import com.mayank.tiffinbook.ui.labelRes
import com.mayank.tiffinbook.ui.theme.LocalMoneyColors
import com.mayank.tiffinbook.util.Dates
import java.time.LocalDate

private sealed interface CDialog {
    data class Day(val date: LocalDate) : CDialog
    data class Pay(val payment: Payment?) : CDialog
}

@Composable
fun CustomerScreen(vm: CustomerViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<CDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.card) { if (!s.loading && s.card == null) onBack() }
    val card = s.card
    SubScreen(
        card?.customer?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_customer")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        val bill = s.bill
        if (card == null || bill == null) return@SubScreen
        val c = card.customer
        val text = billText(c, bill, s, card)
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("customer"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(stringResource(R.string.bill_for, Dates.month(s.month)))
                    Text(Money.format(bill.amountPaise), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        when {
                            card.balance > 0 -> stringResource(R.string.balance_due, Money.format(card.balance))
                            card.balance < 0 -> stringResource(R.string.paid_ahead, Money.format(-card.balance))
                            else -> stringResource(R.string.settled)
                        }, style = MaterialTheme.typography.bodyMedium, color = Color.White,
                    )
                }
            }
            Text(planLine(c, card.rate), style = MaterialTheme.typography.bodyMedium)
            MonthSwitcher(s.month, vm::setMonth, s.canGoNext)
            Text(stringResource(R.string.calendar_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            MonthGrid(s, c) { dialog = CDialog.Day(it) }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoRow(stringResource(R.string.tiffins_given), bill.tiffins.toString())
                    InfoRow(stringResource(R.string.tiffins_skipped), bill.skipped.toString())
                    if (bill.extra > 0) InfoRow(stringResource(R.string.tiffins_extra), bill.extra.toString())
                    InfoRow(stringResource(if (c.plan == Plan.MONTHLY) R.string.plan_price_month else R.string.plan_price_tiffin), bill.rates.joinToString(" / ") { Money.format(it) })
                    InfoRow(stringResource(R.string.bill_amount), Money.format(bill.amountPaise))
                    InfoRow(stringResource(R.string.paid_in_month), Money.format(s.paidInMonth))
                }
            }
            PrimaryButton(stringResource(R.string.action_paid), { dialog = CDialog.Pay(null) }, Modifier.testTag("add_payment"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                val number = Phone.international(c.phone)
                OutlinedButton(onClick = { if (number == null || !openWhatsApp(ctx, number, text)) shareText(ctx, text) }, modifier = Modifier.weight(1f).testTag("share_bill")) {
                    Text(stringResource(R.string.action_share_bill))
                }
                if (c.phone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, c.phone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call)) }
            }
            SectionTitle(stringResource(R.string.payments))
            if (s.payments.isEmpty()) Text(stringResource(R.string.no_payments), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.payments) { p ->
                ItemRow(p.mode.emoji, 0xFF2E7D32, stringResource(p.mode.labelRes()) + " · " + Dates.date(p.date), p.note.ifBlank { null }, onClick = { dialog = CDialog.Pay(p) }) {
                    Text(Money.format(p.amountPaise), style = MaterialTheme.typography.titleSmall)
                }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (c.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), c.note)
                    InfoRow(stringResource(R.string.started_on), Dates.date(c.start))
                    c.end?.let { InfoRow(stringResource(R.string.stopped_on), Dates.date(it)) }
                    InfoRow(stringResource(R.string.total_billed), Money.format(card.billed))
                    InfoRow(stringResource(R.string.total_paid), Money.format(card.paid))
                }
            }
            OutlinedButton(onClick = { vm.setStopped(!c.stopped) }, modifier = Modifier.fillMaxWidth().testTag("stop")) {
                Text(stringResource(if (c.stopped) R.string.action_restart else R.string.action_stop))
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        is CDialog.Day -> card?.let { DayDialog(it.customer, d.date, s.counts[d.date].orEmpty(), { dialog = null }) { m -> vm.setDay(d.date, m) } }
        is CDialog.Pay -> PaymentDialog(d.payment, if (d.payment == null && card != null) card.balance.coerceAtLeast(0) else 0, s.today, { dialog = null },
            onDelete = d.payment?.let { p -> { vm.deletePayment(p) } }) { a, date, m, n -> vm.savePayment(d.payment, a, date, m, n) }
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_customer_title), stringResource(R.string.delete_customer_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteCustomer() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun planLine(c: Customer, rate: Long): String {
    val labels = Meal.entries.associateWith { stringResource(it.labelRes()) }
    val meals = Meal.of(c.meals).joinToString(" + ") { it.emoji + " " + labels.getValue(it) }
    val price = if (c.plan == Plan.MONTHLY) stringResource(R.string.price_month, Money.format(rate)) else stringResource(R.string.price_tiffin, Money.format(rate))
    return meals + (if (c.tiffins > 1) " ×" + c.tiffins else "") + " · " + price
}

@Composable
private fun MonthGrid(s: CustomerState, c: Customer, onDay: (LocalDate) -> Unit) {
    val mc = LocalMoneyColors.current
    val first = s.month.atDay(1)
    val cells = List(first.dayOfWeek.value - 1) { null } + (1..s.month.lengthOfMonth()).map { s.month.atDay(it) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row { Dates.weekdays().forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall) } }
        cells.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (0 until 7).forEach { i ->
                    val d = week.getOrNull(i)
                    Box(Modifier.weight(1f).aspectRatio(0.85f)) {
                        if (d != null) {
                            val counts = s.counts[d]
                            val inactive = d > s.today || !c.activeOn(d)
                            val total = counts?.values?.sum() ?: 0
                            val usual = Meal.entries.sumOf { Bills.usual(c, d, it) }
                            val bg = when {
                                inactive || counts == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                total < usual -> mc.expenseContainer
                                total == 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                else -> mc.incomeContainer
                            }
                            Column(
                                Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)).background(bg)
                                    .then(if (d in s.changed) Modifier.border(2.dp, mc.warning, RoundedCornerShape(8.dp)) else Modifier)
                                    .then(if (!inactive) Modifier.clickable { onDay(d) } else Modifier)
                                    .testTag("day_${d.dayOfMonth}"),
                                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                            ) {
                                Text(d.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (!inactive && counts != null) Text(if (total == 0) "–" else total.toString(), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun billText(c: Customer, bill: MonthBill, s: CustomerState, card: CustomerCard): String {
    val lines = ArrayList<String>()
    lines += stringResource(R.string.share_title, c.name.substringBefore(' '), Dates.month(s.month))
    lines += stringResource(R.string.share_tiffins, bill.tiffins) + if (bill.skipped > 0) " · " + stringResource(R.string.share_skipped, bill.skipped) else ""
    lines += if (c.plan == Plan.MONTHLY) stringResource(R.string.price_month, bill.rates.joinToString(" / ") { Money.format(it) })
        else stringResource(R.string.price_tiffin, bill.rates.joinToString(" / ") { Money.format(it) })
    lines += stringResource(R.string.share_amount, Money.format(bill.amountPaise))
    if (s.paidInMonth > 0) lines += stringResource(R.string.share_paid, Money.format(s.paidInMonth))
    lines += stringResource(R.string.share_balance, Money.format(card.balance.coerceAtLeast(0)))
    lines += stringResource(R.string.share_thanks)
    return lines.joinToString("\n")
}

@Composable
private fun DayDialog(c: Customer, date: LocalDate, current: Map<Meal, Int>, onDismiss: () -> Unit, onSet: (Map<Meal, Int>) -> Unit) {
    val counts = remember { mutableStateMapOf<Meal, Int>().apply { putAll(Meal.entries.associateWith { current[it] ?: 0 }) } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Dates.dayLabel(date)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Meal.entries.forEach { m ->
                    val n = counts[m] ?: 0
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(m.emoji + " " + stringResource(m.labelRes()), modifier = Modifier.weight(1f))
                        FilledTonalIconButton(onClick = { counts[m] = (n - 1).coerceAtLeast(0) }, enabled = n > 0) { Text("−") }
                        Text(n.toString(), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("dlg_${m.code}"))
                        FilledTonalIconButton(onClick = { counts[m] = (n + 1).coerceAtMost(Customer.MAX_TIFFINS) }, modifier = Modifier.testTag("dlg_plus_${m.code}")) { Text("+") }
                    }
                }
                TextButton(onClick = { onSet(Meal.entries.associateWith { Bills.usual(c, date, it) }); onDismiss() }) { Text(stringResource(R.string.action_back_to_usual)) }
            }
        },
        confirmButton = { TextButton(onClick = { onSet(counts.toMap()); onDismiss() }, modifier = Modifier.testTag("dlg_save")) { Text(stringResource(R.string.action_save)) } },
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
        title = { Text(stringResource(if (existing == null) R.string.action_paid else R.string.payment_edit)) },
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
