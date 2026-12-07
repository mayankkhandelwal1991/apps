package com.mayank.kittybook.ui.screens.groups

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.mayank.kittybook.R
import com.mayank.kittybook.domain.Money
import com.mayank.kittybook.domain.Validation
import com.mayank.kittybook.ui.GroupEditViewModel
import com.mayank.kittybook.ui.components.InfoRow
import com.mayank.kittybook.ui.components.MoneyField
import com.mayank.kittybook.ui.components.MonthSwitcher
import com.mayank.kittybook.ui.components.NumberField
import com.mayank.kittybook.ui.components.PrimaryButton
import com.mayank.kittybook.ui.components.SubScreen
import com.mayank.kittybook.ui.components.TextInput
import com.mayank.kittybook.util.Dates

@Composable
fun GroupEditScreen(vm: GroupEditViewModel, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.group_edit_title else R.string.action_new_group), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_group_name)) }, placeholder = { Text(stringResource(R.string.field_group_name_hint)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("group_name"),
            )
            MoneyField(s.amount, vm::setAmount, stringResource(R.string.field_share), isError = s.amountError,
                supporting = if (s.amountError) stringResource(R.string.error_amount) else stringResource(R.string.field_share_hint), modifier = Modifier.testTag("group_amount"))
            Text(stringResource(R.string.field_start_month), style = MaterialTheme.typography.titleSmall)
            MonthSwitcher(s.start, vm::setStart, true)
            NumberField(s.dueDay.toString(), { vm.setDueDay(it.toIntOrNull() ?: 1) }, stringResource(R.string.field_due_day), maxDigits = 2, modifier = Modifier.testTag("due_day"))
            val count = s.members.count { it.name.isNotBlank() }
            Money.parseToPaise(s.amount)?.takeIf { count >= 2 }?.let { a ->
                InfoRow(stringResource(R.string.pot_each_month), Money.format(a * count))
                InfoRow(stringResource(R.string.runs_till), Dates.month(s.start.plusMonths(count - 1L)))
            }
            Text(stringResource(R.string.field_members, count), style = MaterialTheme.typography.titleSmall)
            if (s.isEdit) Text(stringResource(R.string.members_order_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            s.members.forEachIndexed { i, m ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${i + 1}.", modifier = Modifier.padding(end = 4.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextInput(m.name, { vm.setMemberName(m.key, it) }, stringResource(R.string.field_member_name), max = Validation.NAME_MAX, modifier = Modifier.testTag("m_name_$i"))
                        OutlinedTextField(m.phone, { vm.setMemberPhone(m.key, it) }, singleLine = true, label = { Text(stringResource(R.string.field_phone)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth().testTag("m_phone_$i"))
                    }
                    Column {
                        if (i > 0) IconButton(onClick = { vm.moveUp(m.key) }) { Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.move_up)) }
                        IconButton(onClick = { vm.removeMember(m.key) }) { Icon(Icons.Filled.Close, stringResource(R.string.action_delete)) }
                    }
                }
            }
            if (s.membersError) Text(stringResource(R.string.error_members), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (s.phoneError) Text(stringResource(R.string.error_phone), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            if (s.removedWithData) Text(stringResource(R.string.member_removed_warning), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = vm::addMember, modifier = Modifier.fillMaxWidth().testTag("add_member")) { Text(stringResource(R.string.action_add_member)) }
            TextInput(s.note, vm::setNote, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_group_note_hint))
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}

