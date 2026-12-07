package com.mayank.petcare.ui.screens.pets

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
import androidx.compose.material.icons.filled.Share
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
import com.mayank.petcare.R
import com.mayank.petcare.domain.Care
import com.mayank.petcare.domain.Kind
import com.mayank.petcare.domain.Money
import com.mayank.petcare.domain.Record
import com.mayank.petcare.domain.Sex
import com.mayank.petcare.ui.PetState
import com.mayank.petcare.ui.PetViewModel
import com.mayank.petcare.ui.components.CardBox
import com.mayank.petcare.ui.components.ChoiceChips
import com.mayank.petcare.ui.components.ConfirmDialog
import com.mayank.petcare.ui.components.DateButton
import com.mayank.petcare.ui.components.HeroCard
import com.mayank.petcare.ui.components.HeroLabel
import com.mayank.petcare.ui.components.InfoRow
import com.mayank.petcare.ui.components.ItemRow
import com.mayank.petcare.ui.components.ListCard
import com.mayank.petcare.ui.components.PrimaryButton
import com.mayank.petcare.ui.components.SectionTitle
import com.mayank.petcare.ui.components.SubScreen
import com.mayank.petcare.ui.components.TextInput
import com.mayank.petcare.ui.components.dial
import com.mayank.petcare.ui.components.shareText
import com.mayank.petcare.ui.labelRes
import com.mayank.petcare.util.Dates

@Composable
fun PetScreen(vm: PetViewModel, onBack: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var edit by remember { mutableStateOf(false) }
    var record by remember { mutableStateOf<Record?>(null) }
    var adding by remember { mutableStateOf(false) }
    var doneFor by remember { mutableStateOf<Record?>(null) }
    var weighing by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.pet) { if (!s.loading && s.pet == null) onBack() }
    val p = s.pet
    val kindNames = Kind.entries.associateWith { stringResource(it.labelRes()) }
    val summaryTitle = p?.let { stringResource(R.string.summary_title, it.name) }.orEmpty()
    val ageLine = p?.birth?.let { ageText(it, s.today) }
    SubScreen(
        p?.name.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = {
            IconButton(onClick = { shareText(ctx, summary(ctx, summaryTitle, ageLine, s, kindNames)) }, modifier = Modifier.testTag("share_summary")) { Icon(Icons.Filled.Share, stringResource(R.string.action_share)) }
            IconButton(onClick = { edit = true }, modifier = Modifier.testTag("edit_pet")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) }
        },
    ) { pad ->
        if (p == null) return@SubScreen
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroCard {
                Column {
                    HeroLabel(p.species.emoji + " " + listOfNotNull(petLine(p, s.today), if (p.sex != Sex.UNKNOWN) stringResource(p.sex.labelRes()) else null).joinToString(" · "))
                    val w = s.weights.firstOrNull()
                    Text(w?.let { stringResource(R.string.weight_kg, Care.kg(it.grams)) } ?: p.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    if (w != null) Text(stringResource(R.string.weighed_on, Dates.date(w.date)), style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.spent_line, Money.format(s.spentYear), Money.format(s.spentAll)), style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
            }
            PrimaryButton(stringResource(R.string.action_add_record), { adding = true }, Modifier.testTag("add_record"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { weighing = true }, modifier = Modifier.weight(1f).testTag("add_weight")) { Text(stringResource(R.string.action_add_weight)) }
                if (p.vetPhone.isNotBlank()) OutlinedButton(onClick = { dial(ctx, p.vetPhone) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_call_vet)) }
            }
            if (s.dues.isNotEmpty()) {
                SectionTitle(stringResource(R.string.due_next))
                ListCard(s.dues) { d -> DueRow(d, s.today, trailing = { TextButton(onClick = { doneFor = d.record }) { Text(stringResource(R.string.action_done)) } }) { doneFor = d.record } }
            }
            SectionTitle(stringResource(R.string.history))
            if (s.kinds.size > 1) ChoiceChips(listOf<Kind?>(null) + s.kinds, s.kind, { if (it == null) stringResource(R.string.filter_all) else it.emoji + " " + stringResource(it.labelRes()) }, vm::setKind) { "hk_${it?.code ?: "all"}" }
            if (s.records.isEmpty()) Text(stringResource(R.string.no_records), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.records) { r ->
                ItemRow(r.kind.emoji, r.kind.color, r.title, listOfNotNull(Dates.date(r.date), r.nextDue?.let { stringResource(R.string.next_on, Dates.date(it)) }, r.note.ifBlank { null }).joinToString(" · "),
                    onClick = { record = r }, modifier = Modifier.testTag("record_${r.id}")) {
                    if (r.costPaise > 0) Text(Money.format(r.costPaise), style = MaterialTheme.typography.titleSmall)
                }
            }
            if (s.weights.isNotEmpty()) {
                SectionTitle(stringResource(R.string.weights))
                ListCard(s.weights.take(10)) { w ->
                    ItemRow("⚖️", 0xFF546E7A, stringResource(R.string.weight_kg, Care.kg(w.grams)), Dates.date(w.date)) {
                        TextButton(onClick = { vm.deleteWeight(w) }) { Text(stringResource(R.string.action_delete)) }
                    }
                }
            }
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    p.birth?.let { InfoRow(stringResource(R.string.field_birth), Dates.date(it)) }
                    if (p.vet.isNotBlank()) InfoRow(stringResource(R.string.field_vet), p.vet)
                    if (p.vetPhone.isNotBlank()) InfoRow(stringResource(R.string.field_vet_phone), p.vetPhone)
                    if (p.note.isNotBlank()) InfoRow(stringResource(R.string.field_note), p.note)
                    TextButton(onClick = { vm.setArchived(!p.archived) }, modifier = Modifier.testTag("archive")) {
                        Text(stringResource(if (p.archived) R.string.action_unarchive else R.string.action_archive))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (p != null && edit) PetDialog(p, s.today, { edit = false }) { n, sp, b, sx, bd, v, vp, note -> vm.save(n, sp, b, sx, bd, v, vp, note) }
    if (p != null && (adding || record != null)) {
        val r = record
        RecordDialog(r, p.species, s.today, s.titles, { adding = false; record = null }, onDelete = r?.let { { vm.deleteRecord(it) } }) { k, t, d, c, n, note -> vm.saveRecord(r, k, t, d, c, n, note) }
    }
    doneFor?.let { r ->
        if (p != null) RecordDialog(null, p.species, s.today, s.titles, { doneFor = null }, null, prefillKind = r.kind, prefillTitle = r.title,
            heading = stringResource(R.string.mark_done_title, r.title)) { k, t, d, c, n, note -> vm.saveRecord(null, k, t, d, c, n, note) }
    }
    if (weighing) {
        var kg by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(s.today) }
        var invalid by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { weighing = false },
            title = { Text(stringResource(R.string.action_add_weight)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextInput(kg, { kg = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(6); invalid = false }, stringResource(R.string.field_weight),
                        keyboard = androidx.compose.ui.text.input.KeyboardType.Decimal, modifier = Modifier.testTag("weight_kg"))
                    DateButton(date, s.today, allowFuture = false, onPick = { date = it }, label = stringResource(R.string.field_date))
                    if (invalid) Text(stringResource(R.string.error_weight), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { if (vm.saveWeight(kg, date)) weighing = false else invalid = true }, modifier = Modifier.testTag("weight_save")) { Text(stringResource(R.string.action_save)) } },
            dismissButton = { TextButton(onClick = { weighing = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_pet_title), stringResource(R.string.delete_pet_body), stringResource(R.string.action_delete),
        onConfirm = { vm.delete() }, onDismiss = { confirmDelete = false },
    )
}

/** Plain-text health summary to share with a vet or pet sitter. */
private fun summary(ctx: android.content.Context, title: String, age: String?, s: PetState, kinds: Map<Kind, String>): String = buildString {
    val p = s.pet ?: return@buildString
    append(title).append('\n')
    append(listOfNotNull(p.breed.ifBlank { null }, age, s.weights.firstOrNull()?.let { ctx.getString(R.string.weight_kg, Care.kg(it.grams)) }).joinToString(" · ")).append('\n')
    val recs = s.records.filter { it.kind != Kind.FOOD }
    listOf(Kind.VACCINE, Kind.DEWORM, Kind.TICK, Kind.VET, Kind.MEDICINE).forEach { k ->
        val l = recs.filter { it.kind == k }.take(6)
        if (l.isNotEmpty()) {
            append('\n').append(k.emoji).append(' ').append(kinds.getValue(k)).append('\n')
            l.forEach { r -> append("• ").append(r.title).append(" – ").append(Dates.date(r.date)); r.nextDue?.let { append(" (").append(ctx.getString(R.string.next_on, Dates.date(it))).append(')') }; append('\n') }
        }
    }
    if (p.note.isNotBlank()) append('\n').append(p.note)
}
