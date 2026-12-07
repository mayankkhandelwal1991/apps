package com.mayank.shaadiplanner.ui.screens.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.domain.Task
import com.mayank.shaadiplanner.domain.Validation
import com.mayank.shaadiplanner.ui.TasksViewModel
import com.mayank.shaadiplanner.ui.components.CardBox
import com.mayank.shaadiplanner.ui.components.ChoiceChips
import com.mayank.shaadiplanner.ui.components.EmptyState
import com.mayank.shaadiplanner.ui.components.ItemRow
import com.mayank.shaadiplanner.ui.components.ListCard
import com.mayank.shaadiplanner.ui.components.PrimaryButton
import com.mayank.shaadiplanner.ui.components.TabScaffold
import com.mayank.shaadiplanner.ui.components.TextInput
import com.mayank.shaadiplanner.ui.components.dueColor
import com.mayank.shaadiplanner.ui.screens.OptionalDate
import com.mayank.shaadiplanner.ui.screens.dueLine
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun TasksScreen(vm: TasksViewModel, outer: PaddingValues) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var edit by remember { mutableStateOf<Task?>(null) }
    var adding by remember { mutableStateOf(false) }
    val starter: () -> Unit = { vm.addStarter(ctx.resources.getStringArray(R.array.starter_tasks).toList()) }
    TabScaffold(
        stringResource(R.string.tab_tasks), outer,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_task)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("tasks"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.left + s.done == 0) {
                item {
                    EmptyState("📝", stringResource(R.string.tasks_empty_title), stringResource(if (s.event?.date != null) R.string.tasks_empty_body_dated else R.string.tasks_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_starter_tasks), starter, Modifier.testTag("starter"))
                    }
                }
                return@LazyColumn
            }
            item {
                ChoiceChips(listOf(false, true), s.showDone, { if (it) stringResource(R.string.filter_done, s.done) else stringResource(R.string.filter_todo, s.left) }, vm::setShowDone) { "td_$it" }
            }
            if (s.list.isEmpty()) item { CardBox { Text(stringResource(if (s.showDone) R.string.tasks_none_done else R.string.tasks_all_done), style = MaterialTheme.typography.bodyLarge) } }
            else item {
                ListCard(s.list) { t ->
                    val days = t.due?.let { ChronoUnit.DAYS.between(s.today, it).toInt() }
                    ItemRow(if (t.done) "✅" else "📝", if (t.done) 0xFF2E7D32 else 0xFFF9A825, t.title,
                        listOfNotNull(t.due?.let { if (t.done) com.mayank.shaadiplanner.util.Dates.shortDate(it) else dueLine(it, s.today) }, t.note.ifBlank { null }).joinToString(" · ").ifBlank { null },
                        subtitleColor = if (!t.done && days != null) dueColor(days) else androidx.compose.ui.graphics.Color.Unspecified,
                        onClick = { edit = t }, modifier = Modifier.testTag("task_${t.id}")) {
                        Checkbox(t.done, { vm.toggle(t) }, modifier = Modifier.testTag("check_${t.id}"))
                    }
                }
            }
        }
    }
    if (adding || edit != null) TaskDialog(edit, s.today, { adding = false; edit = null }, onDelete = edit?.let { t -> { vm.delete(t) } }) { title, due, note -> vm.save(edit, title, due, note) }
}

@Composable
private fun TaskDialog(existing: Task?, today: LocalDate, onDismiss: () -> Unit, onDelete: (() -> Unit)?, onSave: (String, LocalDate?, String) -> Boolean) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var due by remember { mutableStateOf(existing?.due) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_task else R.string.task_edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(title, { title = it; invalid = false }, stringResource(R.string.field_task), max = Validation.TITLE_MAX,
                    placeholder = stringResource(R.string.field_task_hint), modifier = Modifier.testTag("task_title"))
                OptionalDate(due, today, stringResource(R.string.field_due)) { due = it }
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false)
                if (invalid) Text(stringResource(R.string.error_required), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(title, due, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("task_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
