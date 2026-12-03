package com.mayank.staffbook.ui.screens.staff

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
import com.mayank.staffbook.R
import com.mayank.staffbook.domain.PayType
import com.mayank.staffbook.domain.Validation
import com.mayank.staffbook.ui.StaffEditViewModel
import com.mayank.staffbook.ui.components.ChoiceChips
import com.mayank.staffbook.ui.components.DateButton
import com.mayank.staffbook.ui.components.MoneyField
import com.mayank.staffbook.ui.components.PrimaryButton
import com.mayank.staffbook.ui.components.SubScreen
import com.mayank.staffbook.ui.components.TextInput
import com.mayank.staffbook.ui.labelRes
import java.time.LocalDate

@Composable
fun StaffEditScreen(vm: StaffEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.staff_edit_title else R.string.staff_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_name)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("staff_name"),
            )
            TextInput(s.role, vm::setRole, stringResource(R.string.field_role), placeholder = stringResource(R.string.field_role_hint), max = Validation.ROLE_MAX)
            Text(stringResource(R.string.field_pay_type), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(PayType.entries, s.payType, { stringResource(it.labelRes()) }, vm::setPayType) { "pt_${it.code}" }
            MoneyField(s.rate, vm::setRate, stringResource(if (s.payType == PayType.MONTHLY) R.string.field_salary else R.string.field_wage), isError = s.rateError,
                supporting = if (s.rateError) stringResource(R.string.error_amount) else stringResource(if (s.payType == PayType.MONTHLY) R.string.field_salary_hint else R.string.field_wage_hint),
                modifier = Modifier.testTag("staff_rate"))
            DateButton(s.joined, today, allowFuture = true, onPick = vm::setJoined, label = stringResource(R.string.field_joined))
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone_optional)) },
                supportingText = if (s.phoneError) { { Text(stringResource(R.string.error_phone)) } } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            TextInput(s.note, vm::setNote, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            if (s.isEdit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.field_left), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Switch(checked = s.left, onCheckedChange = vm::setLeft)
                }
                if (s.left) DateButton(s.leftOn, today, allowFuture = true, onPick = vm::setLeftOn, label = stringResource(R.string.field_left_on))
            }
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
