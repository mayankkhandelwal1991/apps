package com.mayank.kiraayabook.ui.screens.tenant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.kiraayabook.R
import com.mayank.kiraayabook.domain.Validation
import com.mayank.kiraayabook.ui.TenantEditViewModel
import com.mayank.kiraayabook.ui.components.DateButton
import com.mayank.kiraayabook.ui.components.MoneyField
import com.mayank.kiraayabook.ui.components.PrimaryButton
import com.mayank.kiraayabook.ui.components.SubScreen
import com.mayank.kiraayabook.ui.components.TextInput
import java.time.LocalDate

@Composable
fun TenantEditScreen(vm: TenantEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.tenant_edit_title else R.string.tenant_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_tenant_name)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("tenant_name"),
            )
            TextInput(s.unit, vm::setUnit, stringResource(R.string.field_unit), placeholder = stringResource(R.string.field_unit_hint), max = Validation.UNIT_MAX, modifier = Modifier.testTag("tenant_unit"))
            MoneyField(s.rent, vm::setRent, stringResource(R.string.field_rent), isError = s.rentError,
                supporting = if (s.rentError) stringResource(R.string.error_amount) else stringResource(R.string.field_rent_hint), modifier = Modifier.testTag("tenant_rent"))
            Text(stringResource(R.string.field_due_day) + ": " + stringResource(R.string.due_day_value, s.dueDay), style = MaterialTheme.typography.titleSmall)
            Slider(value = s.dueDay.toFloat(), onValueChange = { vm.setDueDay(it.toInt()) }, valueRange = 1f..28f, steps = 26, modifier = Modifier.testTag("due_day"))
            DateButton(s.start, today, allowFuture = true, onPick = vm::setStart, label = stringResource(R.string.field_start))
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone_optional)) },
                supportingText = if (s.phoneError) { { Text(stringResource(R.string.error_phone)) } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            MoneyField(s.deposit, vm::setDeposit, stringResource(R.string.field_deposit_optional), isError = s.depositError)
            TextInput(s.note, vm::setNote, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            if (s.isEdit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.field_moved_out), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.field_moved_out_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = s.movedOut, onCheckedChange = vm::setMovedOut, modifier = Modifier.testTag("moved_out"))
                }
                if (s.movedOut) DateButton(s.end, today, allowFuture = true, onPick = vm::setEnd, label = stringResource(R.string.field_end))
            }
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
