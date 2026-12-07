package com.mayank.tuitionfees.ui.screens.batches

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.domain.Batch
import com.mayank.tuitionfees.domain.Money
import com.mayank.tuitionfees.domain.Validation
import com.mayank.tuitionfees.ui.BatchesViewModel
import com.mayank.tuitionfees.ui.components.ConfirmDialog
import com.mayank.tuitionfees.ui.components.EmptyState
import com.mayank.tuitionfees.ui.components.ItemRow
import com.mayank.tuitionfees.ui.components.ListCard
import com.mayank.tuitionfees.ui.components.MoneyField
import com.mayank.tuitionfees.ui.components.SubScreen
import com.mayank.tuitionfees.ui.components.TextInput
import com.mayank.tuitionfees.util.Dates
import java.time.LocalTime

@Composable
fun BatchesScreen(vm: BatchesViewModel, onBack: () -> Unit) {
    val batches by vm.batches.collectAsStateWithLifecycle()
    var edit by remember { mutableStateOf<Batch?>(null) }
    var adding by remember { mutableStateOf(false) }
    SubScreen(
        stringResource(R.string.batches_title), onBack,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_batch)) }, modifier = Modifier.testTag("add_batch")) },
    ) { pad ->
        val l = batches ?: return@SubScreen
        LazyColumn(
            Modifier.fillMaxSize().testTag("batches_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (l.isEmpty()) item { EmptyState("🗓️", stringResource(R.string.batches_empty_title), stringResource(R.string.batches_empty_body)) }
            else item { ListCard(l) { b -> BatchRow(b) { edit = b } } }
            item { Text(stringResource(R.string.batches_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
    if (adding || edit != null) BatchDialog(edit, { adding = false; edit = null }, vm)
}

@Composable
fun daysText(days: Int): String {
    if (days == 0b1111111) return stringResource(R.string.days_every)
    if (days == Batch.MON_TO_SAT) return stringResource(R.string.days_mon_sat)
    val names = Dates.weekdays()
    return names.filterIndexed { i, _ -> days and (1 shl i) != 0 }.joinToString(", ")
}

@Composable
private fun BatchRow(b: Batch, onClick: () -> Unit) {
    ItemRow("🗓️", 0xFF00695C, b.name, listOfNotNull(b.time?.let(Dates::time), daysText(b.days)).joinToString(" · "), onClick = onClick, modifier = Modifier.testTag("batch_${b.id}")) {
        if (b.feePaise > 0) Text(Money.format(b.feePaise), style = MaterialTheme.typography.titleSmall)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun BatchDialog(existing: Batch?, onDismiss: () -> Unit, vm: BatchesViewModel) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var days by remember { mutableIntStateOf(existing?.days ?: Batch.MON_TO_SAT) }
    var time by remember { mutableStateOf(existing?.time) }
    var fee by remember { mutableStateOf(existing?.feePaise?.takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_batch else R.string.batch_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_batch_name), max = Validation.BATCH_MAX,
                    placeholder = stringResource(R.string.field_batch_name_hint), modifier = Modifier.testTag("batch_name"))
                Text(stringResource(R.string.field_days), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Dates.weekdays().forEachIndexed { i, label ->
                        FilterChip(selected = days and (1 shl i) != 0, onClick = { days = days xor (1 shl i); invalid = false }, label = { Text(label) }, modifier = Modifier.testTag("wd_$i"))
                    }
                }
                Row {
                    OutlinedButton(onClick = { pickTime = true }, modifier = Modifier.testTag("batch_time")) {
                        Text(time?.let { stringResource(R.string.field_time_value, Dates.time(it)) } ?: stringResource(R.string.field_time_add))
                    }
                    if (time != null) TextButton(onClick = { time = null }) { Text(stringResource(R.string.action_clear)) }
                }
                MoneyField(fee, { fee = it; invalid = false }, stringResource(R.string.field_batch_fee), supporting = stringResource(R.string.field_batch_fee_hint), modifier = Modifier.testTag("batch_fee"))
                if (invalid) Text(stringResource(R.string.error_batch), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (existing != null) TextButton(onClick = { confirmDelete = true }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (vm.save(existing, name, days, time, fee)) onDismiss() else invalid = true }, modifier = Modifier.testTag("batch_save")) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
    if (pickTime) {
        val st = rememberTimePickerState(time?.hour ?: 16, time?.minute ?: 0, false)
        AlertDialog(
            onDismissRequest = { pickTime = false },
            text = { TimePicker(st) },
            confirmButton = { TextButton(onClick = { time = LocalTime.of(st.hour, st.minute); pickTime = false }) { Text(stringResource(R.string.action_ok)) } },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    if (confirmDelete && existing != null) ConfirmDialog(
        stringResource(R.string.delete_batch_title), stringResource(R.string.delete_batch_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete(existing); onDismiss() }, onDismiss = { confirmDelete = false },
    )
}
