package com.mayank.medremind.ui.screens.meds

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.mayank.medremind.R
import com.mayank.medremind.domain.Food
import com.mayank.medremind.domain.Form
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.domain.Validation
import com.mayank.medremind.ui.MedEditViewModel
import com.mayank.medremind.ui.components.ChoiceChips
import com.mayank.medremind.ui.components.DateButton
import com.mayank.medremind.ui.components.NumberField
import com.mayank.medremind.ui.components.PrimaryButton
import com.mayank.medremind.ui.components.SubScreen
import com.mayank.medremind.ui.components.TextInput
import com.mayank.medremind.ui.labelRes
import com.mayank.medremind.util.Dates
import java.time.LocalDate
import java.time.LocalTime

/** Quick time sets: once (8 am), twice (8 am, 8 pm), three times (8 am, 2 pm, 9 pm). */
private val PRESETS = listOf(listOf(8 * 60), listOf(8 * 60, 20 * 60), listOf(8 * 60, 14 * 60, 21 * 60))

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MedEditScreen(vm: MedEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var pickTime by remember { mutableStateOf(false) }
    LaunchedEffect(s.saved) { if (s.saved) onDone(s.savedId) }
    SubScreen(stringResource(if (s.isEdit) R.string.med_edit_title else R.string.med_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.field_for_whom), style = MaterialTheme.typography.titleSmall)
            if (s.people.isNotEmpty()) ChoiceChips(s.people.map { it.id }, s.personId, { id -> s.people.first { it.id == id }.let { "${it.emoji} ${it.name}" } }, vm::setPerson) { "person_$it" }
            if (!s.isEdit) TextInput(s.newPerson, vm::setNewPerson, stringResource(if (s.people.isEmpty()) R.string.field_person_name else R.string.field_new_person),
                max = Validation.PERSON_MAX, placeholder = stringResource(R.string.field_person_name_hint), modifier = Modifier.testTag("new_person"))
            if (s.personError) Text(stringResource(R.string.error_person), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_med_name)) }, placeholder = { Text(stringResource(R.string.field_med_name_hint)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("med_name"),
            )
            ChoiceChips(Form.entries, s.form, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setForm) { "form_${it.code}" }
            OutlinedTextField(
                value = s.dose, onValueChange = vm::setDose, singleLine = true, isError = s.doseError,
                label = { Text(stringResource(if (s.form == Form.SYRUP) R.string.field_dose_ml else R.string.field_dose)) },
                supportingText = { Text(stringResource(if (s.doseError) R.string.error_dose else R.string.field_dose_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth().testTag("med_dose"),
            )
            Text(stringResource(R.string.field_times), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PRESETS.forEachIndexed { i, p ->
                    FilterChip(selected = s.times == p, onClick = { vm.setTimesPreset(p) }, label = {
                        Text(stringResource(when (i) { 0 -> R.string.preset_once; 1 -> R.string.preset_twice; else -> R.string.preset_thrice }))
                    }, modifier = Modifier.testTag("preset_$i"))
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                s.times.forEach { t ->
                    InputChip(selected = true, onClick = { vm.removeTime(t) }, label = { Text(Dates.time(LocalTime.of(t / 60, t % 60))) },
                        trailingIcon = { Icon(Icons.Filled.Close, stringResource(R.string.action_delete)) }, modifier = Modifier.testTag("time_$t"))
                }
                if (s.times.size < Validation.TIMES_MAX) AssistChip(onClick = { pickTime = true }, label = { Text(stringResource(R.string.action_add_time)) }, modifier = Modifier.testTag("add_time"))
            }
            if (s.timesError) Text(stringResource(R.string.error_times), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.field_days), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = s.days == Medicine.EVERY_DAY, onClick = vm::setEveryDay, label = { Text(stringResource(R.string.days_every)) }, modifier = Modifier.testTag("wd_all"))
                Dates.weekdays().forEachIndexed { i, label ->
                    FilterChip(selected = s.days != Medicine.EVERY_DAY && s.days and (1 shl i) != 0, onClick = {
                        if (s.days == Medicine.EVERY_DAY) { (0..6).filter { it != i }.forEach(vm::toggleDay) } else vm.toggleDay(i)
                    }, label = { Text(label) }, modifier = Modifier.testTag("wd_$i"))
                }
            }
            if (s.daysError) Text(stringResource(R.string.error_days), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.field_food), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(Food.entries, s.food, { stringResource(it.labelRes()) }, vm::setFood) { "food_${it.code}" }
            DateButton(s.start, today, allowFuture = true, onPick = vm::setStart, label = stringResource(R.string.field_start))
            Text(stringResource(R.string.field_course), style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = s.end == null, onClick = vm::setOngoing, label = { Text(stringResource(R.string.ongoing)) }, modifier = Modifier.testTag("ongoing"))
                NumberField(s.courseDays, vm::setCourseDays, stringResource(R.string.field_course_days), maxDigits = 3, modifier = Modifier.weight(1f).testTag("course_days"))
            }
            s.end?.let { e ->
                DateButton(e, today, allowFuture = true, onPick = vm::setEnd, label = stringResource(R.string.field_end))
                if (s.courseError) Text(stringResource(R.string.error_course), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.field_track_stock), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.field_track_stock_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(s.trackStock, vm::setTrackStock, modifier = Modifier.testTag("track_stock"))
            }
            if (s.trackStock) {
                OutlinedTextField(s.stock, vm::setStock, singleLine = true, isError = s.stockError, label = { Text(stringResource(R.string.field_stock)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth().testTag("med_stock"))
                OutlinedTextField(s.refillAt, vm::setRefillAt, singleLine = true, label = { Text(stringResource(R.string.field_refill_at)) },
                    supportingText = { Text(stringResource(R.string.field_refill_at_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                if (s.stockError) Text(stringResource(R.string.error_stock), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            TextInput(s.note, vm::setNote, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_note_hint))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Text(stringResource(R.string.disclaimer), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
        }
    }
    if (pickTime) {
        val st = rememberTimePickerState(9, 0, false)
        AlertDialog(
            onDismissRequest = { pickTime = false },
            text = { TimePicker(st) },
            confirmButton = { TextButton(onClick = { vm.addTime(st.hour * 60 + st.minute); pickTime = false }, modifier = Modifier.testTag("time_ok")) { Text(stringResource(R.string.action_ok)) } },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
