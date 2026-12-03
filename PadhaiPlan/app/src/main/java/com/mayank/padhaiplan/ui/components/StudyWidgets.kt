package com.mayank.padhaiplan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.data.RunningTimer
import com.mayank.padhaiplan.domain.Subject
import com.mayank.padhaiplan.domain.Topic
import com.mayank.padhaiplan.domain.Validation
import com.mayank.padhaiplan.ui.theme.LocalMoneyColors
import com.mayank.padhaiplan.ui.theme.AmountStyle
import com.mayank.padhaiplan.util.Dates
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

/** "1h 25m" from minutes. */
@Composable
fun minutesText(m: Int): String = when {
    m < 60 -> stringResource(R.string.min_value, m)
    m % 60 == 0 -> stringResource(R.string.hour_value, m / 60)
    else -> stringResource(R.string.hour_min_value, m / 60, m % 60)
}

/** Running timer: subject, live hh:mm:ss, Stop (save) and Discard. */
@Composable
fun TimerCard(timer: RunningTimer, subject: Subject?, onStop: () -> Unit, onDiscard: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(timer.startedAt) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val sec = ((now - timer.startedAt.toEpochMilli()) / 1000).coerceAtLeast(0)
    HeroCard {
        Column {
            HeroLabel(stringResource(R.string.timer_running, (subject?.emoji ?: "") + " " + (subject?.name ?: "")))
            Text("%d:%02d:%02d".format(sec / 3600, (sec / 60) % 60, sec % 60), style = MaterialTheme.typography.displayMedium.merge(AmountStyle), color = Color.White, modifier = Modifier.testTag("timer_time"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onStop, modifier = Modifier.testTag("timer_stop")) { Text(stringResource(R.string.action_stop_save)) }
                TextButton(onClick = onDiscard) { Text(stringResource(R.string.action_discard), color = Color.White) }
            }
        }
    }
}

/** A checkable topic: title, due date (red when overdue), revision count. */
@Composable
fun TopicRow(t: Topic, today: LocalDate, subject: Subject?, onToggle: () -> Unit, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(start = 4.dp, end = 16.dp, top = 2.dp, bottom = 2.dp).testTag("topic_${t.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = t.done, onCheckedChange = { onToggle() }, modifier = Modifier.testTag("check_${t.id}"))
        Column(Modifier.weight(1f)) {
            Text(t.title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis,
                textDecoration = if (t.done) TextDecoration.LineThrough else null,
                color = if (t.done) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified)
            val parts = listOfNotNull(
                subject?.let { it.emoji + " " + it.name },
                if (!t.done && t.dueDate != null) dueText(com.mayank.padhaiplan.domain.Study.daysUntil(t.dueDate, today)) else null,
                if (t.done) stringResource(R.string.topic_done_on, Dates.shortDate(t.doneOn!!)) else null,
                if (t.revisions > 0) pluralStringResource(R.plurals.revised_times, t.revisions, t.revisions) else null,
            )
            if (parts.isNotEmpty()) Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                color = if (!t.done && t.dueDate != null && t.dueDate < today) mc.expense else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Add / edit a topic: title and optional target date; edit mode also offers Revised and Delete. */
@Composable
fun TopicDialog(existing: Topic?, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onRevised: (() -> Unit)?, onSave: suspend (String, LocalDate?) -> Boolean) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var hasDue by remember { mutableStateOf(existing?.dueDate != null) }
    var due by remember { mutableStateOf(existing?.dueDate ?: today.plusDays(7)) }
    var invalid by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.topic_add_title else R.string.topic_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = title, onValueChange = { title = it.take(Validation.TOPIC_MAX); invalid = false }, isError = invalid,
                    label = { Text(stringResource(R.string.field_topic)) }, placeholder = { Text(stringResource(R.string.field_topic_hint)) },
                    modifier = Modifier.fillMaxWidth().testTag("topic_title"),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.field_target_date), modifier = Modifier.weight(1f))
                    Switch(checked = hasDue, onCheckedChange = { hasDue = it })
                }
                if (hasDue) DateButton(due, today, allowFuture = true, onPick = { due = it })
                if (onRevised != null) OutlinedButton(onClick = { onRevised(); onDismiss() }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_revised)) }
            }
        },
        confirmButton = { TextButton(onClick = { scope.launch { if (onSave(title, if (hasDue) due else null)) onDismiss() else invalid = true } }, modifier = Modifier.testTag("topic_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

/** Log study time by hand: hours, minutes, date, note. */
@Composable
fun LogTimeDialog(today: LocalDate, onDismiss: () -> Unit, onSave: suspend (String, String, LocalDate, String) -> Boolean) {
    var h by remember { mutableStateOf("") }
    var m by remember { mutableStateOf("30") }
    var date by remember { mutableStateOf(today) }
    var note by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_log_time)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(h, { h = it; invalid = false }, stringResource(R.string.field_hours), Modifier.weight(1f), maxDigits = 2, isError = invalid)
                    NumberField(m, { m = it; invalid = false }, stringResource(R.string.field_minutes), Modifier.weight(1f).testTag("log_minutes"), maxDigits = 2, isError = invalid)
                }
                if (invalid) Text(stringResource(R.string.error_time), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                DateButton(date, today, allowFuture = false, onPick = { date = it })
                TextInput(note, { note = it }, stringResource(R.string.note_optional), max = Validation.NOTE_MAX)
            }
        },
        confirmButton = { TextButton(onClick = { scope.launch { if (onSave(h, m, date, note)) onDismiss() else invalid = true } }, modifier = Modifier.testTag("log_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** Simple bar chart: one bar per value with a label underneath. */
@Composable
fun Bars(values: List<Pair<String, Int>>, color: Color, highlightLast: Boolean = true, height: Int = 120) {
    val max = (values.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        values.forEachIndexed { i, (label, v) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                if (v > 0) Text(if (v >= 60) "${v / 60}h" else "${v}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val hDp = (height * v / max).coerceAtLeast(if (v > 0) 4 else 2)
                androidx.compose.foundation.layout.Box(
                    Modifier.fillMaxWidth().padding(horizontal = 2.dp).height(hDp.dp)
                        .background(if (highlightLast && i == values.lastIndex) color else color.copy(alpha = 0.55f), MaterialTheme.shapes.extraSmall),
                )
                Spacer(Modifier.width(1.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
}

