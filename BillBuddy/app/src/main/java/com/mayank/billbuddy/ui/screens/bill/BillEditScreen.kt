package com.mayank.billbuddy.ui.screens.bill

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.billbuddy.R
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.domain.Validation
import com.mayank.billbuddy.ui.BillEditViewModel
import com.mayank.billbuddy.ui.EditError
import com.mayank.billbuddy.ui.components.DateButton
import com.mayank.billbuddy.ui.components.PrimaryButton
import com.mayank.billbuddy.ui.components.labelRes
import com.mayank.billbuddy.ui.theme.AmountStyle
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BillEditScreen(vm: BillEditViewModel, today: LocalDate, onDone: (saved: Boolean, deleted: Boolean) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(s.saved, s.deleted) { if (s.saved || s.deleted) onDone(s.saved, s.deleted) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (s.isEdit) R.string.edit_title else R.string.add_title)) },
                navigationIcon = { IconButton(onClick = { onDone(false, false) }, modifier = Modifier.testTag("nav_back")) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) } },
                actions = {
                    if (s.isEdit) IconButton(onClick = { confirmDelete = true }, modifier = Modifier.testTag("edit_delete")) { Icon(Icons.Filled.Delete, stringResource(R.string.action_delete)) }
                },
            )
        },
    ) { pad ->
        if (s.loading) return@Scaffold
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.edit_kind), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BillKind.entries.forEach { k -> KindChip(k, s.kind == k) { vm.setKind(k) } }
            }
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true,
                label = { Text(stringResource(R.string.edit_name)) },
                placeholder = { Text(stringResource(s.kind.labelRes())) },
                supportingText = { Text(stringResource(R.string.edit_name_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("edit_name"),
            )
            OutlinedTextField(
                value = s.amount, onValueChange = vm::setAmount, singleLine = true,
                label = { Text(stringResource(R.string.edit_amount)) },
                prefix = { Text("₹ ") },
                textStyle = MaterialTheme.typography.titleLarge.merge(AmountStyle),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = s.error == EditError.AMOUNT,
                supportingText = { Text(stringResource(if (s.error == EditError.AMOUNT) R.string.error_amount else R.string.edit_amount_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("edit_amount"),
            )
            DateButton(s.dueDate, today, allowFuture = true, onPick = vm::setDueDate, label = stringResource(R.string.edit_due_date), modifier = Modifier.testTag("edit_date"))

            Text(stringResource(R.string.edit_repeat), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Repeat.entries.forEach { r ->
                    FilterChip(selected = s.repeat == r, onClick = { vm.setRepeat(r) }, label = { Text(stringResource(r.labelRes())) }, modifier = Modifier.testTag("repeat_${r.name}"))
                }
            }
            if (s.kind == BillKind.LOAN_EMI && s.repeat != Repeat.ONCE) OutlinedTextField(
                value = s.installments, onValueChange = vm::setInstallments, singleLine = true,
                label = { Text(stringResource(R.string.edit_installments)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = s.error == EditError.INSTALLMENTS,
                supportingText = { Text(stringResource(if (s.error == EditError.INSTALLMENTS) R.string.error_installments else R.string.edit_installments_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("edit_installments"),
            )

            Text(stringResource(R.string.edit_remind), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Validation.REMIND_CHOICES.forEach { d ->
                    FilterChip(
                        selected = s.remindDays == d, onClick = { vm.setRemindDays(d) },
                        label = { Text(if (d == 0) stringResource(R.string.remind_on_day) else pluralStringResource(R.plurals.remind_days_before, d, d)) },
                        modifier = Modifier.testTag("remind_$d"),
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.edit_autopay), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.edit_autopay_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Switch(checked = s.autopay, onCheckedChange = vm::setAutopay, modifier = Modifier.testTag("edit_autopay"))
            }
            OutlinedTextField(
                value = s.note, onValueChange = vm::setNote, singleLine = true,
                label = { Text(stringResource(R.string.edit_note)) },
                placeholder = { Text(stringResource(R.string.edit_note_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("edit_note"),
            )
            PrimaryButton(stringResource(R.string.action_save_bill), vm::save, Modifier.testTag("edit_save"))
            Spacer(Modifier.height(16.dp))
        }
    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(stringResource(R.string.delete_bill_title)) },
        text = { Text(stringResource(R.string.delete_bill_body)) },
        confirmButton = {
            TextButton(onClick = { confirmDelete = false; vm.delete() }, modifier = Modifier.testTag("confirm_delete")) {
                Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun KindChip(k: BillKind, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = MaterialTheme.shapes.small,
        color = if (selected) Color(k.color).copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Color(k.color) else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.width(104.dp).testTag("kind_${k.code}"),
    ) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(k.emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(k.labelRes()), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}
