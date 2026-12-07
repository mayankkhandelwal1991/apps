package com.mayank.medremind.ui.screens.family

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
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
import com.mayank.medremind.R
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.domain.Person
import com.mayank.medremind.domain.Validation
import com.mayank.medremind.ui.FamilyViewModel
import com.mayank.medremind.ui.components.ChoiceChips
import com.mayank.medremind.ui.components.ConfirmDialog
import com.mayank.medremind.ui.components.EmptyState
import com.mayank.medremind.ui.components.ItemRow
import com.mayank.medremind.ui.components.ListCard
import com.mayank.medremind.ui.components.SubScreen
import com.mayank.medremind.ui.components.TextInput
import com.mayank.medremind.ui.components.shareText
import com.mayank.medremind.ui.doseText
import com.mayank.medremind.util.Dates
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import java.time.LocalTime

val PERSON_EMOJIS = listOf("🙂", "👨", "👩", "👴", "👵", "👦", "👧", "👶", "🧑", "🐶")

@Composable
fun daysText(days: Int): String {
    if (days == Medicine.EVERY_DAY) return stringResource(R.string.days_every)
    return Dates.weekdays().filterIndexed { i, _ -> days and (1 shl i) != 0 }.joinToString(", ")
}

@Composable
fun FamilyScreen(vm: FamilyViewModel, onBack: () -> Unit) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var edit by remember { mutableStateOf<Person?>(null) }
    var adding by remember { mutableStateOf(false) }
    SubScreen(
        stringResource(R.string.family_title), onBack,
        fab = { ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_person)) }, modifier = Modifier.testTag("add_person")) },
    ) { pad ->
        val l = rows ?: return@SubScreen
        LazyColumn(
            Modifier.fillMaxSize().testTag("family_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (l.isEmpty()) item { EmptyState("👨‍👩‍👧", stringResource(R.string.family_empty_title), stringResource(R.string.family_empty_body)) }
            else item {
                ListCard(l) { r ->
                    ItemRow(r.person.emoji, 0xFF1565C0, r.person.name, LocalContext.current.resources.getQuantityString(R.plurals.active_meds, r.active, r.active),
                        onClick = { edit = r.person }, modifier = Modifier.testTag("person_${r.person.id}")) {
                        TextButton(onClick = {
                            scope.launch {
                                val meds = vm.medicinesOf(r.person).filter { !it.paused }
                                val text = ctx.getString(R.string.share_list_title, r.person.name) + "\n" + meds.joinToString("\n") { m ->
                                    "• " + m.name + " · " + doseText(ctx, m) + " · " + m.times.joinToString(", ") { Dates.time(LocalTime.of(it / 60, it % 60)) }
                                }
                                shareText(ctx, text)
                            }
                        }) { Text(stringResource(R.string.action_share)) }
                    }
                }
            }
            item { Text(stringResource(R.string.family_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
    if (adding || edit != null) PersonDialog(edit, { adding = false; edit = null }, vm)
}

@Composable
private fun PersonDialog(existing: Person?, onDismiss: () -> Unit, vm: FamilyViewModel) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var emoji by remember { mutableStateOf(existing?.emoji ?: PERSON_EMOJIS.first()) }
    var invalid by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_person else R.string.person_edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_person_name), max = Validation.PERSON_MAX,
                    placeholder = stringResource(R.string.field_person_name_hint), modifier = Modifier.testTag("person_name"))
                if (invalid) Text(stringResource(R.string.error_required), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                ChoiceChips(PERSON_EMOJIS, emoji, { it }, { emoji = it }) { "pe_$it" }
                if (existing != null) TextButton(onClick = { confirmDelete = true }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = { if (vm.save(existing, name, emoji)) onDismiss() else invalid = true }, modifier = Modifier.testTag("person_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
    if (confirmDelete && existing != null) ConfirmDialog(
        stringResource(R.string.delete_person_title, existing.name), stringResource(R.string.delete_person_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete(existing); onDismiss() }, onDismiss = { confirmDelete = false },
    )
}
