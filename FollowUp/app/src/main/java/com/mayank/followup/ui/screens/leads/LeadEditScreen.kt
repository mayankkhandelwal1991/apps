package com.mayank.followup.ui.screens.leads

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
import com.mayank.followup.R
import com.mayank.followup.domain.Stage
import com.mayank.followup.domain.Validation
import com.mayank.followup.ui.LeadEditViewModel
import com.mayank.followup.ui.components.ChoiceChips
import com.mayank.followup.ui.components.DateButton
import com.mayank.followup.ui.components.MoneyField
import com.mayank.followup.ui.components.PrimaryButton
import com.mayank.followup.ui.components.SubScreen
import com.mayank.followup.ui.components.TextInput
import com.mayank.followup.ui.labelRes
import java.time.LocalDate

@Composable
fun LeadEditScreen(vm: LeadEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.lead_edit_title else R.string.lead_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_name)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("lead_name"),
            )
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone)) },
                supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth().testTag("lead_phone"),
            )
            TextInput(s.tag, vm::setTag, stringResource(R.string.field_tag), placeholder = stringResource(R.string.field_tag_hint), max = Validation.TAG_MAX)
            Text(stringResource(R.string.field_stage), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(Stage.entries, s.stage, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setStage) { "st_${it.code}" }
            if (s.stage.open) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.field_has_next), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Switch(checked = s.hasNext, onCheckedChange = vm::setHasNext, modifier = Modifier.testTag("has_next"))
                }
                if (s.hasNext) DateButton(s.next, today, allowFuture = true, onPick = vm::setNext, label = stringResource(R.string.next_on))
            }
            MoneyField(s.value, vm::setValue, stringResource(R.string.field_value), isError = s.valueError,
                supporting = stringResource(if (s.valueError) R.string.error_amount else R.string.field_value_hint))
            TextInput(s.note, vm::setNote, stringResource(R.string.note_optional), max = Validation.NOTE_MAX, singleLine = false)
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
