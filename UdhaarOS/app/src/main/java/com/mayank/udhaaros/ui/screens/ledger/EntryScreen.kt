package com.mayank.udhaaros.ui.screens.ledger

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.udhaaros.R
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.domain.ReportCalculator
import com.mayank.udhaaros.domain.TxnType
import com.mayank.udhaaros.ui.components.LoadingState
import com.mayank.udhaaros.ui.components.PrimaryButton
import com.mayank.udhaaros.ui.screens.auth.ErrorText
import com.mayank.udhaaros.ui.theme.AmountStyle
import com.mayank.udhaaros.ui.theme.LocalLedgerColors
import com.mayank.udhaaros.util.Dates
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(vm: EntryViewModel, onSaved: () -> Unit, onAddCustomer: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val lc = LocalLedgerColors.current
    val color = if (s.type == TxnType.CREDIT) lc.credit else lc.payment
    var pickCustomer by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    LaunchedEffect(s.saved) { if (s.saved) onSaved() }

    if (!s.customersLoaded) { LoadingState(); return }
    if (s.customers.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.entry_no_customers), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            PrimaryButton(stringResource(R.string.qa_add_customer), onAddCustomer)
        }
        return
    }

    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
        if (s.isEdit) {
            Text(stringResource(R.string.entry_edit_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
        }
        Text(stringResource(R.string.entry_customer), style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = { pickCustomer = true }, enabled = !s.isEdit, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("entry_customer")) {
            Text(s.selected?.name ?: stringResource(R.string.entry_choose_customer), modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            s.selected?.let { Text(Money.format(it.balancePaise), style = MaterialTheme.typography.bodyMedium) }
            Icon(Icons.Filled.ArrowDropDown, null)
        }
        s.customerErrorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = s.amount, onValueChange = vm::onAmount,
            label = { Text(stringResource(R.string.entry_amount)) },
            prefix = { Text("₹ ", style = MaterialTheme.typography.headlineSmall, color = color) },
            singleLine = true,
            isError = s.amountErrorRes != null,
            supportingText = s.amountErrorRes?.let { { Text(stringResource(it)) } },
            textStyle = MaterialTheme.typography.headlineMedium.merge(AmountStyle).copy(color = color),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("entry_amount"),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.note, onValueChange = vm::onNote,
            label = { Text(stringResource(R.string.entry_note)) },
            placeholder = { Text(stringResource(R.string.entry_note_hint)) },
            maxLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().testTag("entry_note"),
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { pickDate = true }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                Icon(Icons.Filled.DateRange, null); Text(" " + Dates.date(s.occurredAtMillis))
            }
            OutlinedButton(onClick = { pickTime = true }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                Text(Dates.time(s.occurredAtMillis))
            }
        }
        s.dateErrorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        s.balanceAfterPaise?.let {
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.entry_balance_after, Money.format(it)), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        ErrorText(s.errorRes)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            stringResource(if (s.type == TxnType.CREDIT) R.string.entry_save_credit else R.string.entry_save_payment),
            vm::save, Modifier.testTag("entry_save"), loading = s.saving, container = color,
        )
    }

    if (pickCustomer) CustomerPickerDialog(s.customers, onPick = { vm.onCustomer(it); pickCustomer = false }, onDismiss = { pickCustomer = false })

    if (pickDate) {
        val cal = Calendar.getInstance().apply { timeInMillis = s.occurredAtMillis }
        val utcMidnight = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear(); set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
        val dp = rememberDatePickerState(initialSelectedDateMillis = utcMidnight)
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dp.selectedDateMillis?.let { sel ->
                        val u = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = sel }
                        cal.set(u.get(Calendar.YEAR), u.get(Calendar.MONTH), u.get(Calendar.DAY_OF_MONTH))
                        vm.onDateTime(cal.timeInMillis)
                    }
                    pickDate = false
                }) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.action_cancel)) } },
        ) { DatePicker(dp) }
    }

    if (pickTime) {
        val cal = Calendar.getInstance().apply { timeInMillis = s.occurredAtMillis }
        val tp = rememberTimePickerState(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false)
        AlertDialog(
            onDismissRequest = { pickTime = false },
            confirmButton = {
                TextButton(onClick = {
                    cal.set(Calendar.HOUR_OF_DAY, tp.hour); cal.set(Calendar.MINUTE, tp.minute)
                    vm.onDateTime(cal.timeInMillis); pickTime = false
                }) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(stringResource(R.string.action_cancel)) } },
            text = { TimePicker(tp) },
        )
    }
}

@Composable
private fun CustomerPickerDialog(
    customers: List<com.mayank.udhaaros.domain.Customer>,
    onPick: (com.mayank.udhaaros.domain.Customer) -> Unit,
    onDismiss: () -> Unit,
) {
    var q by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.entry_choose_customer)) },
        text = {
            Column {
                OutlinedTextField(q, { q = it }, singleLine = true, placeholder = { Text(stringResource(R.string.customers_search_hint)) }, modifier = Modifier.fillMaxWidth().testTag("picker_search"))
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(ReportCalculator.search(customers, q), key = { it.id }) { c ->
                        ListItem(
                            headlineContent = { Text(c.name) },
                            supportingContent = { if (c.phone.isNotEmpty()) Text(c.phone) },
                            trailingContent = { Text(Money.format(c.balancePaise)) },
                            modifier = Modifier.testTag("picker_item").clickable { onPick(c) },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
