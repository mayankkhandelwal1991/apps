package com.mayank.gymdesk.ui.screens.members

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.gymdesk.R
import com.mayank.gymdesk.domain.PayMode
import com.mayank.gymdesk.domain.Validation
import com.mayank.gymdesk.ui.MemberEditViewModel
import com.mayank.gymdesk.ui.components.ChoiceChips
import com.mayank.gymdesk.ui.components.DateButton
import com.mayank.gymdesk.ui.components.MoneyField
import com.mayank.gymdesk.ui.components.PrimaryButton
import com.mayank.gymdesk.ui.components.SubScreen
import com.mayank.gymdesk.ui.components.TextInput
import com.mayank.gymdesk.ui.labelRes
import com.mayank.gymdesk.ui.lengthText
import com.mayank.gymdesk.util.Dates
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberEditScreen(vm: MemberEditViewModel, today: LocalDate, onPlans: () -> Unit, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.member_edit_title else R.string.member_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_name)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("member_name"),
            )
            OutlinedTextField(
                value = s.phone, onValueChange = vm::setPhone, singleLine = true, isError = s.phoneError,
                label = { Text(stringResource(R.string.field_phone)) },
                supportingText = { Text(stringResource(if (s.phoneError) R.string.error_phone else R.string.field_phone_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            TextInput(s.batch, vm::setBatch, stringResource(R.string.field_batch), max = Validation.BATCH_MAX, placeholder = stringResource(R.string.field_batch_hint))
            if (s.batches.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                s.batches.forEach { b -> AssistChip(onClick = { vm.setBatch(b) }, label = { Text(b) }) }
            }
            TextInput(s.note, vm::setNote, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_note_hint))
            DateButton(s.joined, today, allowFuture = false, onPick = vm::setJoined, label = stringResource(R.string.field_joined))
            if (!s.isEdit) {
                Text(stringResource(R.string.field_first_plan), style = MaterialTheme.typography.titleSmall)
                if (s.plans.isEmpty()) {
                    Text(stringResource(R.string.no_plans_yet), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = onPlans, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_setup_plans)) }
                } else {
                    ChoiceChips(listOf(null) + s.plans, s.plan, { p -> if (p == null) stringResource(R.string.plan_later) else p.name + " · " + p.lengthText() }, vm::setPlan) { "plan_${it?.id ?: 0}" }
                    s.plan?.let { p ->
                        DateButton(s.start, today, allowFuture = true, onPick = vm::setStart, label = stringResource(R.string.field_from))
                        Text(stringResource(R.string.renew_until, Dates.date(p.endFor(s.start))), style = MaterialTheme.typography.bodyMedium)
                        MoneyField(s.price, vm::setPrice, stringResource(R.string.field_fee), isError = s.priceError,
                            supporting = if (s.priceError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("member_fee"))
                        MoneyField(s.paid, vm::setPaid, stringResource(R.string.field_paid_now), isError = s.paidError,
                            supporting = if (s.paidError) stringResource(R.string.error_amount) else null, modifier = Modifier.testTag("member_paid"))
                        TextButton(onClick = vm::payFull, modifier = Modifier.testTag("pay_full")) { Text(stringResource(R.string.action_paid_full)) }
                        if (s.paid.isNotBlank()) ChoiceChips(PayMode.entries, s.mode, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setMode) { "pm_${it.code}" }
                    }
                }
            }
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
