package com.mayank.societybook.ui.screens.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.societybook.R
import com.mayank.societybook.domain.Validation
import com.mayank.societybook.ui.FlatEditViewModel
import com.mayank.societybook.ui.components.MoneyField
import com.mayank.societybook.ui.components.MonthSwitcher
import com.mayank.societybook.ui.components.PrimaryButton
import com.mayank.societybook.ui.components.SubScreen
import com.mayank.societybook.ui.components.TextInput

@Composable
fun FlatEditScreen(vm: FlatEditViewModel, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId, s.savedMany) { if (s.savedId != null) onDone(s.savedId) else if (s.savedMany > 0) onDone(null) }
    SubScreen(stringResource(if (s.isEdit) R.string.flat_edit_title else R.string.action_add_flats), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        val many = s.many.size > 1
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.number, onValueChange = vm::setNumber, singleLine = s.isEdit, isError = s.numberError || s.duplicate,
                label = { Text(stringResource(R.string.field_flat_number)) },
                placeholder = { Text(stringResource(if (s.isEdit) R.string.field_flat_number_hint else R.string.field_flat_numbers_hint)) },
                supportingText = {
                    Text(when {
                        s.numberError -> stringResource(R.string.error_required)
                        s.duplicate -> stringResource(R.string.error_duplicate)
                        many -> stringResource(R.string.adding_many, s.many.size)
                        !s.isEdit -> stringResource(R.string.field_flat_numbers_help)
                        else -> ""
                    })
                },
                modifier = Modifier.fillMaxWidth().testTag("flat_number"),
            )
            MoneyField(s.amount, vm::setAmount, stringResource(R.string.field_maintenance), isError = s.amountError,
                supporting = if (s.amountError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("flat_amount"))
            if (s.rateChanged) {
                Text(stringResource(R.string.field_rate_from), style = MaterialTheme.typography.titleSmall)
                MonthSwitcher(s.rateFrom, vm::setRateFrom, true)
            }
            Text(stringResource(R.string.field_billed_from), style = MaterialTheme.typography.titleSmall)
            MonthSwitcher(s.since, vm::setSince, true)
            if (!many) {
                TextInput(s.owner, vm::setOwner, stringResource(R.string.field_owner), max = Validation.NAME_MAX)
                OutlinedTextField(
                    value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                    label = { Text(stringResource(R.string.field_phone)) },
                    supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
                )
                TextInput(s.occupant, vm::setOccupant, stringResource(R.string.field_occupant), max = Validation.NAME_MAX, placeholder = stringResource(R.string.field_occupant_hint))
                TextInput(s.note, vm::setNote, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_flat_note_hint))
            } else Text(stringResource(R.string.many_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
