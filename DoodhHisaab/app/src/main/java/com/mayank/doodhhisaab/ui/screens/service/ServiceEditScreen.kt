package com.mayank.doodhhisaab.ui.screens.service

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.doodhhisaab.R
import com.mayank.doodhhisaab.domain.Kind
import com.mayank.doodhhisaab.domain.Measure
import com.mayank.doodhhisaab.domain.Mode
import com.mayank.doodhhisaab.ui.ServiceEditViewModel
import com.mayank.doodhhisaab.ui.components.ChoiceChips
import com.mayank.doodhhisaab.ui.components.DateButton
import com.mayank.doodhhisaab.ui.components.EmojiTiles
import com.mayank.doodhhisaab.ui.components.MoneyField
import com.mayank.doodhhisaab.ui.components.PrimaryButton
import com.mayank.doodhhisaab.ui.components.SubScreen
import com.mayank.doodhhisaab.ui.labelRes
import com.mayank.doodhhisaab.util.Dates
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceEditScreen(vm: ServiceEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    LaunchedEffect(s.loading) { if (!s.loading && !s.isEdit && s.name.isEmpty()) vm.setKind(Kind.MILK, ctx.getString(Kind.MILK.labelRes())) }
    SubScreen(stringResource(if (s.isEdit) R.string.service_edit_title else R.string.service_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.field_kind), style = MaterialTheme.typography.titleSmall)
            EmojiTiles(Kind.entries, s.kind, { it.emoji }, { it.color }, { stringResource(it.labelRes()) }, { vm.setKind(it, ctx.getString(it.labelRes())) }) { "kind_${it.code}" }
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_name)) }, placeholder = { Text(stringResource(R.string.field_name_hint)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("svc_name"),
            )
            Text(stringResource(R.string.field_mode), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(Mode.entries, s.mode, { stringResource(it.labelRes()) }, vm::setMode) { "mode_${it.code}" }
            if (s.mode == Mode.PER_UNIT) {
                ChoiceChips(Measure.entries.filter { it != Measure.VISIT }, s.unit, { stringResource(it.labelRes()) }, vm::setUnit) { "unit_${it.code}" }
                OutlinedTextField(
                    value = s.usual, onValueChange = vm::setUsual, singleLine = true, isError = s.usualError,
                    label = { Text(stringResource(R.string.field_usual, stringResource(s.unit.labelRes()))) },
                    supportingText = { Text(stringResource(if (s.usualError) R.string.error_qty else R.string.field_usual_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth().testTag("svc_usual"),
                )
                MoneyField(s.rate, vm::setRate, stringResource(R.string.field_rate, stringResource(s.unit.labelRes())), isError = s.rateError,
                    supporting = if (s.rateError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("svc_rate"))
            } else {
                MoneyField(s.rate, vm::setRate, stringResource(R.string.field_monthly), isError = s.rateError,
                    supporting = if (s.rateError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("svc_rate"))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.field_deduct), style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.field_deduct_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(s.deductAbsence, vm::setDeduct)
                }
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
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone)) },
                supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
