package com.mayank.petcare.ui.screens.pets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mayank.petcare.R
import com.mayank.petcare.domain.Care
import com.mayank.petcare.domain.Kind
import com.mayank.petcare.domain.Money
import com.mayank.petcare.domain.Pet
import com.mayank.petcare.domain.Record
import com.mayank.petcare.domain.Sex
import com.mayank.petcare.domain.Species
import com.mayank.petcare.domain.Validation
import com.mayank.petcare.ui.components.ChoiceChips
import com.mayank.petcare.ui.components.DateButton
import com.mayank.petcare.ui.components.MoneyField
import com.mayank.petcare.ui.components.TextInput
import com.mayank.petcare.ui.labelRes
import java.time.LocalDate

/** A date that may be left empty: "Add …" until picked, then the date with a clear button. */
@Composable
fun OptionalDate(date: LocalDate?, today: LocalDate, label: String, allowFuture: Boolean, initial: LocalDate = today, onChange: (LocalDate?) -> Unit) {
    if (date == null) {
        OutlinedButton(onClick = { onChange(initial) }, modifier = Modifier.fillMaxWidth().testTag("add_date")) { Text(stringResource(R.string.action_add_date, label)) }
    } else Row(verticalAlignment = Alignment.CenterVertically) {
        DateButton(date, today, allowFuture = allowFuture, onPick = { onChange(it) }, modifier = Modifier.weight(1f), label = label)
        TextButton(onClick = { onChange(null) }) { Text(stringResource(R.string.action_clear)) }
    }
}

@Composable
fun PetDialog(
    existing: Pet?, today: LocalDate, onDismiss: () -> Unit,
    onSave: (String, Species, String, Sex, LocalDate?, String, String, String) -> Boolean,
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var species by remember { mutableStateOf(existing?.species ?: Species.DOG) }
    var breed by remember { mutableStateOf(existing?.breed.orEmpty()) }
    var sex by remember { mutableStateOf(existing?.sex ?: Sex.UNKNOWN) }
    var birth by remember { mutableStateOf(existing?.birth) }
    var vet by remember { mutableStateOf(existing?.vet.orEmpty()) }
    var vetPhone by remember { mutableStateOf(existing?.vetPhone.orEmpty()) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_pet else R.string.pet_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_pet_name), max = Validation.NAME_MAX,
                    placeholder = stringResource(R.string.field_pet_name_hint), modifier = Modifier.testTag("pet_name"))
                ChoiceChips(Species.entries, species, { it.emoji + " " + stringResource(it.labelRes()) }, { species = it }) { "sp_${it.code}" }
                TextInput(breed, { breed = it }, stringResource(R.string.field_breed), max = Validation.NAME_MAX, placeholder = stringResource(R.string.field_breed_hint))
                ChoiceChips(Sex.entries, sex, { stringResource(it.labelRes()) }, { sex = it }) { "sex_${it.code}" }
                OptionalDate(birth, today, stringResource(R.string.field_birth), allowFuture = false, initial = today.minusYears(1)) { birth = it }
                TextInput(vet, { vet = it }, stringResource(R.string.field_vet), max = Validation.NAME_MAX, placeholder = stringResource(R.string.field_vet_hint))
                OutlinedTextField(vetPhone, { vetPhone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18); invalid = false }, singleLine = true,
                    label = { Text(stringResource(R.string.field_vet_phone)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_pet_note_hint))
                if (invalid) Text(stringResource(R.string.error_pet), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(name, species, breed, sex, birth, vet, vetPhone, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("pet_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** Add or edit a care record. [prefillKind] / [prefillTitle] are used when marking a due as done. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordDialog(
    existing: Record?, species: Species, today: LocalDate, titles: Map<Kind, List<String>>, onDismiss: () -> Unit, onDelete: (() -> Unit)?,
    prefillKind: Kind? = null, prefillTitle: String? = null, heading: String? = null,
    onSave: (Kind, String, LocalDate, String, LocalDate?, String) -> Boolean,
) {
    val ctx = LocalContext.current
    var kind by remember { mutableStateOf(existing?.kind ?: prefillKind ?: Kind.VACCINE) }
    var title by remember { mutableStateOf(existing?.title ?: prefillTitle.orEmpty()) }
    var date by remember { mutableStateOf(existing?.date ?: today) }
    var cost by remember { mutableStateOf(existing?.costPaise?.takeIf { it > 0 }?.let(Money::toEditable).orEmpty()) }
    var next by remember { mutableStateOf(if (existing != null) existing.nextDue else Care.suggestedNext(kind, date)) }
    var nextTouched by remember { mutableStateOf(existing != null) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    val common = remember(kind, species) {
        val res = when {
            kind == Kind.VACCINE && species == Species.DOG -> R.array.vaccines_dog
            kind == Kind.VACCINE && species == Species.CAT -> R.array.vaccines_cat
            kind == Kind.DEWORM -> R.array.titles_deworm
            kind == Kind.TICK -> R.array.titles_tick
            kind == Kind.VET -> R.array.titles_vet
            kind == Kind.GROOMING -> R.array.titles_grooming
            kind == Kind.FOOD -> R.array.titles_food
            else -> 0
        }
        if (res == 0) emptyList() else ctx.resources.getStringArray(res).toList()
    }
    val suggestions = (titles[kind].orEmpty() + common).distinctBy { it.lowercase() }.take(8)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(heading ?: stringResource(if (existing == null) R.string.action_add_record else R.string.record_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChips(Kind.entries, kind, { it.emoji + " " + stringResource(it.labelRes()) }, {
                    kind = it
                    if (!nextTouched) next = Care.suggestedNext(it, date)
                }) { "kind_${it.code}" }
                TextInput(title, { title = it; invalid = false }, stringResource(R.string.field_record_title), max = Validation.TITLE_MAX,
                    placeholder = stringResource(R.string.field_record_title_hint), modifier = Modifier.testTag("record_title"))
                if (suggestions.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEach { s -> AssistChip(onClick = { title = s; invalid = false }, label = { Text(s) }) }
                }
                DateButton(date, today, allowFuture = false, onPick = { date = it; if (!nextTouched) next = Care.suggestedNext(kind, it) }, label = stringResource(R.string.field_date))
                MoneyField(cost, { cost = it; invalid = false }, stringResource(R.string.field_cost), modifier = Modifier.testTag("record_cost"))
                OptionalDate(next, today, stringResource(R.string.field_next_due), allowFuture = true, initial = Care.suggestedNext(kind, date) ?: date.plusMonths(1)) {
                    next = it; nextTouched = true
                }
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, singleLine = false, placeholder = stringResource(R.string.field_record_note_hint))
                if (invalid) Text(stringResource(R.string.error_record), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(kind, title, date, cost, next, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("record_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}
