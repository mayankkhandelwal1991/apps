package com.mayank.followup.ui.screens.leads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.followup.R
import com.mayank.followup.domain.FollowUps
import com.mayank.followup.domain.Money
import com.mayank.followup.domain.Stage
import com.mayank.followup.domain.Touch
import com.mayank.followup.domain.TouchKind
import com.mayank.followup.domain.Validation
import com.mayank.followup.ui.LeadViewModel
import com.mayank.followup.ui.components.CardBox
import com.mayank.followup.ui.components.ChoiceChips
import com.mayank.followup.ui.components.ConfirmDialog
import com.mayank.followup.ui.components.DateButton
import com.mayank.followup.ui.components.HeroCard
import com.mayank.followup.ui.components.HeroLabel
import com.mayank.followup.ui.components.ItemRow
import com.mayank.followup.ui.components.ListCard
import com.mayank.followup.ui.components.PrimaryButton
import com.mayank.followup.ui.components.SectionTitle
import com.mayank.followup.ui.components.SubScreen
import com.mayank.followup.ui.components.TextInput
import com.mayank.followup.ui.components.dial
import com.mayank.followup.ui.components.dueText
import com.mayank.followup.ui.labelRes
import com.mayank.followup.util.Dates
import java.time.LocalDate

private sealed interface LeadDialog {
    data object Message : LeadDialog
    data object Next : LeadDialog
    data class Log(val touch: Touch?) : LeadDialog
}

@Composable
fun LeadScreen(vm: LeadViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var dialog by remember { mutableStateOf<LeadDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.lead) { if (!s.loading && s.lead == null) onBack() }
    val l = s.lead

    SubScreen(
        l?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_lead")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (l == null) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("lead"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Column {
                    HeroLabel(l.stage.emoji + " " + stringResource(l.stage.labelRes()) + (if (l.tag.isNotBlank()) " · " + l.tag else ""))
                    val days = FollowUps.daysLeft(l, s.today)
                    Text(
                        when {
                            !l.stage.open -> stringResource(R.string.lead_closed)
                            days == null -> stringResource(R.string.lead_no_date)
                            else -> dueText(days)
                        },
                        style = MaterialTheme.typography.headlineSmall, color = Color.White,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(listOfNotNull(l.phone.ifBlank { null }, l.valuePaise?.let { stringResource(R.string.lead_value, Money.format(it)) }).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            PrimaryButton(stringResource(R.string.action_message), { dialog = LeadDialog.Message }, Modifier.testTag("message"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (l.phone.isNotBlank()) OutlinedButton(onClick = {
                    dial(ctx, l.phone); vm.logContact(TouchKind.CALL); if (l.stage.open) dialog = LeadDialog.Next
                }, modifier = Modifier.weight(1f).testTag("call")) { Text(stringResource(R.string.action_call)) }
                OutlinedButton(onClick = { dialog = LeadDialog.Log(null) }, modifier = Modifier.weight(1f).testTag("log")) { Text(stringResource(R.string.action_log)) }
            }
            if (l.stage.open) OutlinedButton(onClick = { dialog = LeadDialog.Next }, modifier = Modifier.fillMaxWidth().testTag("set_next")) {
                Text(stringResource(R.string.next_title) + ": " + (l.next?.let { Dates.dayLabel(it) } ?: stringResource(R.string.next_none)))
            }
            SectionTitle(stringResource(R.string.field_stage))
            ChoiceChips(Stage.entries, l.stage, { it.emoji + " " + stringResource(it.labelRes()) }, vm::setStage) { "set_${it.code}" }
            if (l.note.isNotBlank()) CardBox { Text(l.note, style = MaterialTheme.typography.bodyMedium) }
            SectionTitle(stringResource(R.string.lead_history))
            if (s.touches.isEmpty()) Text(stringResource(R.string.lead_no_history), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.touches) { t ->
                ItemRow(t.kind.emoji, t.kind.color, stringResource(t.kind.labelRes()) + " · " + Dates.date(t.date), t.note.ifBlank { null },
                    onClick = { dialog = LeadDialog.Log(t) })
            }
            Text(stringResource(R.string.lead_added_on, Dates.date(l.created)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        LeadDialog.Message -> if (l != null) MessageDialog(l, s.templates, onDismiss = { dialog = null }) { kind, note ->
            vm.logContact(kind, note)
            dialog = if (l.stage.open) LeadDialog.Next else null
        }
        LeadDialog.Next -> NextDialog(s.today, l?.next, askKind = false, onDismiss = { dialog = null }) { _, date -> vm.setNext(date) }
        is LeadDialog.Log -> LogDialog(d.touch, s.today, { dialog = null }, onDelete = d.touch?.let { t -> { vm.deleteTouch(t) } }) { k, date, note -> vm.saveTouch(d.touch, k, date, note) }
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_lead_title), stringResource(R.string.delete_lead_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteLead() }, onDismiss = { confirmDelete = false },
    )
}

@Composable
private fun LogDialog(existing: Touch?, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: (TouchKind, LocalDate, String) -> Unit) {
    var kind by remember { mutableStateOf(existing?.kind ?: TouchKind.NOTE) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.log_title else R.string.log_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(TouchKind.entries, kind, { it.emoji + " " + stringResource(it.labelRes()) }, { kind = it }) { "tk_${it.code}" }
                DateButton(date, today, allowFuture = false, onPick = { date = it })
                TextInput(note, { note = it }, stringResource(R.string.log_note), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.log_note_hint))
            }
        },
        confirmButton = { TextButton(onClick = { onSave(kind, date, note); onDismiss() }, modifier = Modifier.testTag("log_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

