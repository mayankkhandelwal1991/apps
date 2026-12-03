package com.mayank.followup.ui.screens.leads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mayank.followup.R
import com.mayank.followup.domain.FollowUps
import com.mayank.followup.domain.Lead
import com.mayank.followup.domain.Phone
import com.mayank.followup.domain.Template
import com.mayank.followup.domain.Templates
import com.mayank.followup.domain.TouchKind
import com.mayank.followup.domain.Validation
import com.mayank.followup.ui.components.ChoiceChips
import com.mayank.followup.ui.components.DateButton
import com.mayank.followup.ui.components.openWhatsApp
import com.mayank.followup.ui.components.shareText
import com.mayank.followup.ui.components.sms
import com.mayank.followup.ui.labelRes
import com.mayank.followup.util.Dates
import java.time.LocalDate

/** Ready-made messages offered until the user saves their own (Settings-free: from the app's language). */
@Composable
fun suggestedTemplates(): List<Template> = listOf(
    Template(-1, stringResource(R.string.tpl1_title), stringResource(R.string.tpl1_body)),
    Template(-2, stringResource(R.string.tpl2_title), stringResource(R.string.tpl2_body)),
    Template(-3, stringResource(R.string.tpl3_title), stringResource(R.string.tpl3_body)),
    Template(-4, stringResource(R.string.tpl4_title), stringResource(R.string.tpl4_body)),
)

@Composable
fun quickLabel(days: Long): String = when (days) {
    1L -> stringResource(R.string.next_1d); 3L -> stringResource(R.string.next_3d); 7L -> stringResource(R.string.next_7d)
    14L -> stringResource(R.string.next_14d); else -> stringResource(R.string.next_30d)
}

/**
 * Write a message from a template and send it on WhatsApp (or SMS / another app).
 * [onSent] is called with how it was sent, so the contact can be logged.
 */
@Composable
fun MessageDialog(lead: Lead, saved: List<Template>, onDismiss: () -> Unit, onSent: (TouchKind, String) -> Unit) {
    val ctx = LocalContext.current
    val options = saved.ifEmpty { suggestedTemplates() }
    var picked by remember { mutableStateOf<Template?>(null) }
    var text by remember { mutableStateOf("") }
    val number = Phone.international(lead.phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_title, lead.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(options, picked, { it.title }, { picked = it; text = Templates.fill(it.body, lead) }) { "tpl_${it.id}" }
                OutlinedTextField(
                    value = text, onValueChange = { text = it.take(Validation.BODY_MAX) }, label = { Text(stringResource(R.string.msg_text)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp).testTag("msg_text"),
                )
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (lead.phone.isNotBlank()) TextButton(onClick = { sms(ctx, lead.phone, text); onSent(TouchKind.NOTE, ctx.getString(R.string.msg_sent_sms)) }) { Text(stringResource(R.string.action_sms)) }
                    TextButton(onClick = { shareText(ctx, text); onSent(TouchKind.NOTE, ctx.getString(R.string.msg_sent_other)) }) { Text(stringResource(R.string.action_other_app)) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = number != null,
                onClick = { if (openWhatsApp(ctx, number!!, text)) onSent(TouchKind.WHATSAPP, "") else noWhatsApp = true },
                modifier = Modifier.testTag("send_whatsapp"),
            ) { Text(stringResource(R.string.action_open_whatsapp)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/**
 * "When to follow up next?" With [askKind], also asks how the contact was made (for "done" from a list)
 * and logs it. onSave(kind, date): date null = no follow-up planned.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NextDialog(today: LocalDate, current: LocalDate?, askKind: Boolean, onDismiss: () -> Unit, onSave: (TouchKind, LocalDate?) -> Unit) {
    var kind by remember { mutableStateOf(TouchKind.CALL) }
    var date by remember { mutableStateOf<LocalDate?>(if (current != null && current > today) current else today.plusDays(3)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (askKind) R.string.done_title else R.string.next_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (askKind) {
                    ChoiceChips(listOf(TouchKind.CALL, TouchKind.WHATSAPP, TouchKind.MEETING), kind, { it.emoji + " " + stringResource(it.labelRes()) }, { kind = it }) { "dk_${it.code}" }
                    Text(stringResource(R.string.next_title), style = MaterialTheme.typography.titleSmall)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FollowUps.QUICK_DAYS.forEach { d ->
                        val day = today.plusDays(d)
                        FilterChip(selected = date == day, onClick = { date = day }, label = { Text(quickLabel(d)) }, modifier = Modifier.testTag("next_$d"))
                    }
                    FilterChip(selected = date == null, onClick = { date = null }, label = { Text(stringResource(R.string.next_none)) }, modifier = Modifier.testTag("next_none"))
                }
                DateButton(date ?: today.plusDays(1), today, allowFuture = true, onPick = { date = maxOf(it, today) }, label = stringResource(R.string.next_on))
                Text(date?.let { Dates.dayLabel(it) } ?: stringResource(R.string.next_none_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(kind, date); onDismiss() }, modifier = Modifier.testTag("next_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
