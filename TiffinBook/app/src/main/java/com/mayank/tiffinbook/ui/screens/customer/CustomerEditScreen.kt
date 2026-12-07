package com.mayank.tiffinbook.ui.screens.customer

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
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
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
import com.mayank.tiffinbook.R
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.domain.Plan
import com.mayank.tiffinbook.domain.Validation
import com.mayank.tiffinbook.ui.CustomerEditViewModel
import com.mayank.tiffinbook.ui.components.ChoiceChips
import com.mayank.tiffinbook.ui.components.DateButton
import com.mayank.tiffinbook.ui.components.MoneyField
import com.mayank.tiffinbook.ui.components.PrimaryButton
import com.mayank.tiffinbook.ui.components.SubScreen
import com.mayank.tiffinbook.ui.components.TextInput
import com.mayank.tiffinbook.ui.labelRes
import com.mayank.tiffinbook.util.Dates
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerEditScreen(vm: CustomerEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.customer_edit_title else R.string.customer_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_name)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("cust_name"),
            )
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone)) },
                supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            TextInput(s.note, vm::setNote, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.field_note_hint))
            Text(stringResource(R.string.field_meals), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Meal.entries.forEach { m ->
                    FilterChip(selected = s.meals and (1 shl m.bit) != 0, onClick = { vm.toggleMeal(m) }, label = { Text(m.emoji + " " + stringResource(m.labelRes())) }, modifier = Modifier.testTag("m_${m.code}"))
                }
            }
            if (s.mealsError) Text(stringResource(R.string.error_meals), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.field_tiffins), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                FilledTonalIconButton(onClick = { vm.setTiffins(s.tiffins - 1) }, enabled = s.tiffins > 1) { Text("−") }
                Text(s.tiffins.toString(), style = MaterialTheme.typography.titleMedium)
                FilledTonalIconButton(onClick = { vm.setTiffins(s.tiffins + 1) }) { Text("+") }
            }
            Text(stringResource(R.string.field_plan), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(Plan.entries, s.plan, { stringResource(it.labelRes()) }, vm::setPlan) { "plan_${it.code}" }
            MoneyField(s.rate, vm::setRate, stringResource(if (s.plan == Plan.MONTHLY) R.string.field_rate_month else R.string.field_rate_tiffin), isError = s.rateError,
                supporting = if (s.rateError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("cust_rate"))
            if (s.plan == Plan.MONTHLY) Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.field_deduct), style = MaterialTheme.typography.bodyLarge)
                    Text(stringResource(R.string.field_deduct_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(s.deductSkips, vm::setDeduct)
            }
            if (s.rateChanged) DateButton(s.rateFrom, today, allowFuture = true, onPick = vm::setRateFrom, label = stringResource(R.string.field_rate_from))
            Text(stringResource(R.string.field_days), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Dates.weekdays().forEachIndexed { i, label ->
                    FilterChip(selected = s.days and (1 shl i) != 0, onClick = { vm.toggleDay(i) }, label = { Text(label) }, modifier = Modifier.testTag("wd_$i"))
                }
            }
            if (s.daysError) Text(stringResource(R.string.error_days), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            DateButton(s.start, today, allowFuture = true, onPick = vm::setStart, label = stringResource(R.string.field_start))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
