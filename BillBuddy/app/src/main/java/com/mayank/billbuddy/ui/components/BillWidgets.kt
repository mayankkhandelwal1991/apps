package com.mayank.billbuddy.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mayank.billbuddy.R
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.Money
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.domain.Schedule
import com.mayank.billbuddy.domain.Validation
import com.mayank.billbuddy.ui.theme.AmountStyle
import com.mayank.billbuddy.util.Dates
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** One bill: badge, name, "Due in 3 days · 12 Dec", amount and an optional quick "Paid" button. */
@Composable
fun BillRow(bill: Bill, today: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier, onPay: (() -> Unit)? = null, dateOverride: LocalDate? = null) {
    val status = Schedule.status(bill, today)
    Row(
        modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("bill_${bill.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KindBadge(bill.kind)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(bill.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val date = dateOverride ?: bill.dueDate
            val sub = if (dateOverride != null) {
                listOfNotNull(stringResource(bill.repeat.labelRes()), if (bill.autopay) stringResource(R.string.bill_autopay_short) else null).joinToString(" · ")
            } else {
                listOfNotNull(dueText(bill, today), Dates.shortDate(date), if (bill.autopay) stringResource(R.string.bill_autopay_short) else null).joinToString(" · ")
            }
            Text(
                sub, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (dateOverride != null) MaterialTheme.colorScheme.onSurfaceVariant else statusColor(status),
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                bill.amountPaise?.let { Money.format(it) } ?: stringResource(R.string.bill_amount_varies),
                style = (if (bill.amountPaise != null) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium).merge(AmountStyle),
                maxLines = 1,
            )
            if (onPay != null && bill.active) {
                FilledTonalButton(
                    onClick = onPay, modifier = Modifier.padding(top = 4.dp).heightIn(min = 36.dp).testTag("pay_${bill.id}"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                ) { Text(stringResource(R.string.action_paid)) }
            }
        }
    }
}

/** Button showing a date that opens a date picker. [allowFuture] false blocks days after [today]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateButton(date: LocalDate, today: LocalDate, allowFuture: Boolean, onPick: (LocalDate) -> Unit, modifier: Modifier = Modifier, label: String? = null) {
    var open by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { open = true }, modifier = modifier.fillMaxWidth()) {
        Icon(Icons.Filled.DateRange, null)
        Spacer(Modifier.width(8.dp))
        Text((label?.let { "$it: " }.orEmpty()) + if (date == today) stringResource(R.string.date_today) else Dates.date(date))
    }
    if (open) {
        val todayUtc = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = allowFuture || utcTimeMillis <= todayUtc
            },
        )
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
                    open = false
                }, modifier = Modifier.testTag("date_ok")) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.action_cancel)) } },
        ) { DatePicker(state) }
    }
}

/**
 * "Mark as paid": amount (pre-filled), payment date (today by default, no future) and a note.
 * [onPay] returns false when the amount is invalid.
 */
@Composable
fun PayDialog(bill: Bill, today: LocalDate, onDismiss: () -> Unit, onPay: suspend (amount: String, paidOn: LocalDate, note: String) -> Boolean) {
    var amount by remember(bill.id) { mutableStateOf(bill.amountPaise?.let(Money::toEditable).orEmpty()) }
    var date by remember(bill.id) { mutableStateOf(today) }
    var note by remember(bill.id) { mutableStateOf("") }
    var invalid by remember(bill.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pay_title, bill.name)) },
        text = {
            Column {
                Text(
                    stringResource(R.string.pay_due_on, Dates.date(bill.dueDate)) +
                        if (bill.repeat != Repeat.ONCE) "\n" + stringResource(R.string.pay_next_hint) else "",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(13); invalid = false },
                    label = { Text(stringResource(R.string.pay_amount)) }, prefix = { Text("₹ ") }, singleLine = true, isError = invalid,
                    supportingText = if (invalid) { { Text(stringResource(R.string.error_amount)) } } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("pay_amount"),
                )
                Spacer(Modifier.height(8.dp))
                DateButton(date, today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.pay_paid_on))
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note, onValueChange = { note = it.take(Validation.NOTE_MAX) }, singleLine = true,
                    label = { Text(stringResource(R.string.pay_note)) }, modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { scope.launch { if (onPay(amount, date, note)) onDismiss() else invalid = true } }, modifier = Modifier.testTag("pay_confirm")) {
                Text(stringResource(R.string.action_mark_paid))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
