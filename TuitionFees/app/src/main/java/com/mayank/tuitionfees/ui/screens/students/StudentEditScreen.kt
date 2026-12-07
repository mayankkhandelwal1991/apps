package com.mayank.tuitionfees.ui.screens.students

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
import androidx.compose.material3.OutlinedButton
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
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.domain.Batch
import com.mayank.tuitionfees.domain.Validation
import com.mayank.tuitionfees.ui.StudentEditViewModel
import com.mayank.tuitionfees.ui.components.ChoiceChips
import com.mayank.tuitionfees.ui.components.DateButton
import com.mayank.tuitionfees.ui.components.MoneyField
import com.mayank.tuitionfees.ui.components.MonthSwitcher
import com.mayank.tuitionfees.ui.components.PrimaryButton
import com.mayank.tuitionfees.ui.components.SubScreen
import com.mayank.tuitionfees.ui.components.TextInput
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun StudentEditScreen(vm: StudentEditViewModel, today: LocalDate, onBatches: () -> Unit, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.student_edit_title else R.string.student_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_student_name)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("student_name"),
            )
            TextInput(s.parent, vm::setParent, stringResource(R.string.field_parent), max = Validation.NAME_MAX, placeholder = stringResource(R.string.field_parent_hint))
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone)) },
                supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            Text(stringResource(R.string.field_batch), style = MaterialTheme.typography.titleSmall)
            if (s.batches.isEmpty()) {
                Text(stringResource(R.string.no_batches_yet), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = onBatches, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_setup_batches)) }
            } else {
                val options: List<Batch?> = s.batches + listOf(null)
                ChoiceChips(options, s.batches.firstOrNull { it.id == s.batchId }, { b -> b?.name ?: stringResource(R.string.no_batch) }, vm::setBatch) { "b_${it?.id ?: 0}" }
            }
            MoneyField(s.fee, vm::setFee, stringResource(R.string.field_monthly_fee), isError = s.feeError,
                supporting = if (s.feeError) stringResource(R.string.error_amount) else stringResource(R.string.field_monthly_fee_hint), modifier = Modifier.testTag("student_fee"))
            if (s.feeChanged) {
                Text(stringResource(R.string.field_fee_from), style = MaterialTheme.typography.titleSmall)
                MonthSwitcher(s.feeFrom, vm::setFeeFrom, s.feeFrom < YearMonth.from(today).plusMonths(2))
            }
            DateButton(s.joined, today, allowFuture = true, onPick = vm::setJoined, label = stringResource(R.string.field_joined))
            TextInput(s.note, vm::setNote, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_note_hint))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
