package com.mayank.salonbook.ui.screens.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.Money
import com.mayank.salonbook.domain.Validation
import com.mayank.salonbook.ui.VisitEditViewModel
import com.mayank.salonbook.ui.components.DateButton
import com.mayank.salonbook.ui.components.InfoRow
import com.mayank.salonbook.ui.components.PrimaryButton
import com.mayank.salonbook.ui.components.SubScreen
import com.mayank.salonbook.ui.components.TextInput
import com.mayank.salonbook.util.Dates
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VisitEditScreen(vm: VisitEditViewModel, today: LocalDate, onServices: () -> Unit, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var pickTime by remember { mutableStateOf(false) }
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    val title = when { s.isEdit -> R.string.visit_edit_title; s.walkIn -> R.string.action_walk_in; else -> R.string.action_book }
    SubScreen(stringResource(title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.query, onValueChange = vm::setQuery, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_customer)) }, placeholder = { Text(stringResource(R.string.field_customer_hint)) },
                supportingText = {
                    Text(when { s.nameError -> stringResource(R.string.error_required); s.customer != null -> stringResource(R.string.customer_saved_pick); else -> "" })
                },
                modifier = Modifier.fillMaxWidth().testTag("customer"),
            )
            if (s.matches.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                s.matches.forEach { c -> AssistChip(onClick = { vm.pickCustomer(c) }, label = { Text(c.name + if (c.phone.isNotBlank()) " · " + c.phone.takeLast(4) else "") }, modifier = Modifier.testTag("pick_${c.id}")) }
            }
            if (s.customer == null && !s.isEdit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(s.saveCustomer, vm::setSaveCustomer, modifier = Modifier.testTag("save_customer"))
                    Text(stringResource(R.string.save_as_customer), style = MaterialTheme.typography.bodyMedium)
                }
                if (s.saveCustomer) OutlinedTextField(
                    value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                    label = { Text(stringResource(R.string.field_phone)) },
                    supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(stringResource(R.string.field_services), style = MaterialTheme.typography.titleSmall)
            val active = s.services.filter { !it.archived || it.name in s.picked }
            if (active.isEmpty()) OutlinedButton(onClick = onServices, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_setup_services)) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                active.forEach { sv ->
                    FilterChip(selected = sv.name in s.picked, onClick = { vm.toggle(sv) }, label = { Text(sv.name + " · " + Money.format(sv.pricePaise)) }, modifier = Modifier.testTag("sv_${sv.id}"))
                }
            }
            if (s.servicesError) Text(stringResource(R.string.error_services), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (s.picked.isNotEmpty()) InfoRow(stringResource(R.string.total_time, s.minutes), Money.format(s.items.sumOf { it.pricePaise }))
            if (!s.walkIn || s.isEdit) {
                DateButton(s.date, today, allowFuture = true, onPick = vm::setDate, label = stringResource(R.string.field_date))
                OutlinedButton(onClick = { pickTime = true }, modifier = Modifier.fillMaxWidth().testTag("time")) {
                    Text(stringResource(R.string.field_time_value, Dates.time(LocalTime.of(s.minute / 60, s.minute % 60))))
                }
            }
            TextInput(s.staff, vm::setStaff, stringResource(R.string.field_staff), max = Validation.STAFF_MAX, placeholder = stringResource(R.string.field_staff_hint))
            if (s.staffNames.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                s.staffNames.forEach { n -> AssistChip(onClick = { vm.setStaff(n) }, label = { Text(n) }) }
            }
            TextInput(s.note, vm::setNote, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_note_hint))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
    if (pickTime) {
        val st = rememberTimePickerState(s.minute / 60, s.minute % 60, false)
        AlertDialog(
            onDismissRequest = { pickTime = false },
            text = { TimePicker(st) },
            confirmButton = { TextButton(onClick = { vm.setTime(LocalTime.of(st.hour, st.minute)); pickTime = false }, modifier = Modifier.testTag("time_ok")) { Text(stringResource(R.string.action_ok)) } },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
