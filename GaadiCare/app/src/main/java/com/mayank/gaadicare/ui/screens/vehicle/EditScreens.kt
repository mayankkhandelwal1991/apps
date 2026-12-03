package com.mayank.gaadicare.ui.screens.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.gaadicare.R
import com.mayank.gaadicare.domain.LogKind
import com.mayank.gaadicare.domain.RenewalKind
import com.mayank.gaadicare.domain.Validation
import com.mayank.gaadicare.domain.VehicleType
import com.mayank.gaadicare.ui.LogEditViewModel
import com.mayank.gaadicare.ui.RenewalEditViewModel
import com.mayank.gaadicare.ui.VehicleEditViewModel
import com.mayank.gaadicare.ui.components.ChoiceChips
import com.mayank.gaadicare.ui.components.ConfirmDialog
import com.mayank.gaadicare.ui.components.DateButton
import com.mayank.gaadicare.ui.components.EmojiTiles
import com.mayank.gaadicare.ui.components.MoneyField
import com.mayank.gaadicare.ui.components.NumberField
import com.mayank.gaadicare.ui.components.PrimaryButton
import com.mayank.gaadicare.ui.components.SubScreen
import com.mayank.gaadicare.ui.components.TextInput
import com.mayank.gaadicare.ui.labelRes
import java.time.LocalDate

@Composable
private fun Form(pad: androidx.compose.foundation.layout.PaddingValues, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content(); Spacer(Modifier.height(24.dp)) }
}

@Composable
private fun Label(res: Int) = Text(stringResource(res), style = MaterialTheme.typography.titleSmall)

@Composable
fun VehicleEditScreen(vm: VehicleEditViewModel, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.vehicle_edit_title else R.string.vehicle_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Form(pad) {
            Label(R.string.field_type)
            EmojiTiles(VehicleType.entries, s.type, { it.emoji }, { 0xFF1F4E9C }, { stringResource(it.labelRes()) }, vm::setType) { "vt_${it.code}" }
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_vehicle_name)) }, placeholder = { Text(stringResource(R.string.field_vehicle_name_hint)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("vehicle_name"),
            )
            TextInput(s.reg, vm::setReg, stringResource(R.string.field_reg), placeholder = "MH12AB1234", max = 18, modifier = Modifier.testTag("vehicle_reg"))
            NumberField(s.km, vm::setKm, stringResource(R.string.field_odometer), isError = s.kmError, modifier = Modifier.testTag("vehicle_km"))
            TextInput(s.note, vm::setNote, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
        }
    }
}

@Composable
fun RenewalEditScreen(vm: RenewalEditViewModel, today: LocalDate, onDone: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(s.done) { if (s.done) onDone() }
    SubScreen(stringResource(if (s.isEdit) R.string.renewal_edit_title else R.string.renewal_add_title), onDone, onDelete = if (s.isEdit) { { confirm = true } } else null) { pad ->
        if (s.loading) return@SubScreen
        Form(pad) {
            Label(R.string.field_what)
            EmojiTiles(RenewalKind.entries, s.kind, { it.emoji }, { it.color }, { stringResource(it.labelRes()) }, vm::setKind) { "rk_${it.code}" }
            DateButton(s.due, today, allowFuture = true, onPick = vm::setDue, label = stringResource(R.string.field_due_date), modifier = Modifier.testTag("due_date"))
            if (s.kind == RenewalKind.SERVICE) NumberField(s.dueKm, vm::setDueKm, stringResource(R.string.field_next_service_km), isError = s.kmError, supporting = stringResource(R.string.field_next_service_km_hint))
            Label(R.string.field_remind)
            ChoiceChips(Validation.REMIND_CHOICES, s.remind, { pluralStringResource(R.plurals.remind_days_before, it, it) }, vm::setRemind) { "remind_$it" }
            TextInput(s.note, vm::setNote, stringResource(R.string.note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.renewal_note_hint))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
        }
    }
    if (confirm) ConfirmDialog(stringResource(R.string.delete_renewal_title), stringResource(R.string.delete_renewal_body), stringResource(R.string.action_delete), vm::delete, { confirm = false })
}

@Composable
fun LogEditScreen(vm: LogEditViewModel, today: LocalDate, onDone: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(s.done) { if (s.done) onDone() }
    SubScreen(stringResource(if (s.isEdit) R.string.log_edit_title else R.string.log_add_title), onDone, onDelete = if (s.isEdit) { { confirm = true } } else null) { pad ->
        if (s.loading) return@SubScreen
        Form(pad) {
            if (s.vehicles.size > 1) {
                Label(R.string.field_vehicle)
                ChoiceChips(s.vehicles.map { it.id }, s.vehicleId, { id -> s.vehicles.first { it.id == id }.name }, vm::setVehicle) { "veh_$it" }
            }
            Label(R.string.field_type)
            EmojiTiles(LogKind.entries, s.kind, { it.emoji }, { it.color }, { stringResource(it.labelRes()) }, vm::setKind) { "lk_${it.code}" }
            MoneyField(s.amount, vm::setAmount, stringResource(R.string.field_amount), isError = s.amountError,
                supporting = if (s.amountError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("log_amount"))
            if (s.kind == LogKind.FUEL) OutlinedTextField(
                value = s.litres, onValueChange = vm::setLitres, singleLine = true, isError = s.litresError,
                label = { Text(stringResource(R.string.field_litres)) }, supportingText = { Text(stringResource(R.string.field_litres_hint)) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("log_litres"),
            )
            NumberField(s.km, vm::setKm, stringResource(R.string.field_odometer), isError = s.kmError)
            DateButton(s.date, today, allowFuture = false, onPick = vm::setDate, label = stringResource(R.string.field_date))
            TextInput(s.note, vm::setNote, stringResource(R.string.note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.log_note_hint))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
        }
    }
    if (confirm) ConfirmDialog(stringResource(R.string.delete_log_title), stringResource(R.string.delete_log_body), stringResource(R.string.action_delete), vm::delete, { confirm = false })
}
