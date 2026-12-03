package com.mayank.orderbook.ui.screens.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.orderbook.R
import com.mayank.orderbook.domain.PayMode
import com.mayank.orderbook.domain.Status
import com.mayank.orderbook.domain.Validation
import com.mayank.orderbook.ui.OrderEditViewModel
import com.mayank.orderbook.ui.components.ChoiceChips
import com.mayank.orderbook.ui.components.DateButton
import com.mayank.orderbook.ui.components.MoneyField
import com.mayank.orderbook.ui.components.PrimaryButton
import com.mayank.orderbook.ui.components.SubScreen
import com.mayank.orderbook.ui.components.TextInput
import com.mayank.orderbook.ui.labelRes
import com.mayank.orderbook.util.Dates
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderEditScreen(vm: OrderEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var pickTime by remember { mutableStateOf(false) }
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.order_edit_title else R.string.order_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.customer, onValueChange = vm::setCustomer, singleLine = true, isError = s.customerError,
                label = { Text(stringResource(R.string.field_customer)) },
                supportingText = if (s.customerError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("order_customer"),
            )
            if (s.matches.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                s.matches.forEach { c -> AssistChip(onClick = { vm.pick(c) }, label = { Text(c.name + (if (c.phone.isNotBlank()) " · " + c.phone else "")) }) }
            }
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone)) },
                supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = s.title, onValueChange = vm::setTitle, singleLine = true, isError = s.titleError,
                label = { Text(stringResource(R.string.field_title)) }, placeholder = { Text(stringResource(R.string.field_title_hint)) },
                supportingText = if (s.titleError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("order_title"),
            )
            TextInput(s.details, vm::setDetails, stringResource(R.string.field_details_optional), max = Validation.DETAILS_MAX, singleLine = false,
                placeholder = stringResource(R.string.field_details_hint))
            DateButton(s.due, today, allowFuture = true, onPick = vm::setDue, label = stringResource(R.string.field_due))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = s.time == null, onClick = { vm.setTime(null) }, label = { Text(stringResource(R.string.time_any)) })
                FilterChip(selected = s.time != null, onClick = { pickTime = true }, label = { Text(s.time?.let { Dates.time(it) } ?: stringResource(R.string.time_pick)) },
                    modifier = Modifier.testTag("pick_time"))
            }
            MoneyField(s.amount, vm::setAmount, stringResource(R.string.field_amount_total), isError = s.amountError,
                supporting = stringResource(if (s.amountError) R.string.error_amount else R.string.field_amount_hint), modifier = Modifier.testTag("order_amount"))
            if (!s.isEdit) {
                MoneyField(s.advance, vm::setAdvance, stringResource(R.string.field_advance), isError = s.advanceError,
                    supporting = if (s.advanceError) stringResource(R.string.error_amount) else null)
                if (s.advance.isNotBlank()) ChoiceChips(PayMode.entries, s.advanceMode, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setAdvanceMode) { "am_${it.code}" }
            } else {
                Text(stringResource(R.string.field_status), style = MaterialTheme.typography.titleSmall)
                ChoiceChips(Status.entries, s.status, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setStatus) { "st_${it.code}" }
            }
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
    if (pickTime) TimeDialog(s.time ?: LocalTime.of(17, 0), { pickTime = false }) { vm.setTime(it) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initial: LocalTime, onDismiss: () -> Unit, onPick: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(initial.hour, initial.minute, is24Hour = false)
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { TimePicker(state) },
        confirmButton = { TextButton(onClick = { onPick(LocalTime.of(state.hour, state.minute)); onDismiss() }, modifier = Modifier.testTag("time_ok")) { Text(stringResource(R.string.action_ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
