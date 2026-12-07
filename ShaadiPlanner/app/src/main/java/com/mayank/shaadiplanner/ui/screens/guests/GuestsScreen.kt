package com.mayank.shaadiplanner.ui.screens.guests

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.domain.Event
import com.mayank.shaadiplanner.domain.Guest
import com.mayank.shaadiplanner.domain.Phone
import com.mayank.shaadiplanner.domain.Rsvp
import com.mayank.shaadiplanner.domain.Side
import com.mayank.shaadiplanner.domain.Validation
import com.mayank.shaadiplanner.ui.GuestFilter
import com.mayank.shaadiplanner.ui.GuestsState
import com.mayank.shaadiplanner.ui.GuestsViewModel
import com.mayank.shaadiplanner.ui.components.CardBox
import com.mayank.shaadiplanner.ui.components.ChoiceChips
import com.mayank.shaadiplanner.ui.components.EmptyState
import com.mayank.shaadiplanner.ui.components.ItemRow
import com.mayank.shaadiplanner.ui.components.NumberField
import com.mayank.shaadiplanner.ui.components.PrimaryButton
import com.mayank.shaadiplanner.ui.components.TabScaffold
import com.mayank.shaadiplanner.ui.components.TextInput
import com.mayank.shaadiplanner.ui.components.openWhatsApp
import com.mayank.shaadiplanner.ui.components.shareText
import com.mayank.shaadiplanner.ui.components.sms
import com.mayank.shaadiplanner.ui.labelRes
import com.mayank.shaadiplanner.util.Dates

@Composable
fun GuestsScreen(vm: GuestsViewModel, outer: PaddingValues) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var edit by remember { mutableStateOf<Guest?>(null) }
    var adding by remember { mutableStateOf(false) }
    var invite by remember { mutableStateOf<Guest?>(null) }
    val listTitle = stringResource(R.string.share_list_title, s.event?.title.orEmpty())
    val rsvpNames = Rsvp.entries.associateWith { stringResource(it.labelRes()) }
    TabScaffold(
        stringResource(R.string.tab_guests), outer,
        actions = {
            if (s.all > 0) IconButton(onClick = { shareText(ctx, guestList(listTitle, s, rsvpNames)) }, modifier = Modifier.testTag("share_list")) {
                Icon(Icons.Filled.Share, stringResource(R.string.action_share))
            }
        },
        fab = { if (s.all > 0) ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_guest)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("guests"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.all == 0) {
                item {
                    EmptyState("👪", stringResource(R.string.guests_empty_title), stringResource(R.string.guests_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_guest), { adding = true }, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                OutlinedTextField(s.query, vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.search_guests)) }, modifier = Modifier.fillMaxWidth().testTag("search"))
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChips(listOf<Side?>(null) + Side.entries, s.side, { if (it == null) stringResource(R.string.filter_all) else it.emoji + " " + stringResource(it.labelRes()) }, vm::setSide) { "side_${it?.code ?: "all"}" }
                }
            }
            item {
                ChoiceChips(GuestFilter.entries, s.filter, {
                    when (it) {
                        GuestFilter.ALL -> stringResource(R.string.filter_all_persons, s.stats.persons)
                        GuestFilter.YES -> "✅ " + s.stats.yes; GuestFilter.PENDING -> "⏳ " + s.stats.pending
                        GuestFilter.MAYBE -> "🤔 " + s.stats.maybe; GuestFilter.NO -> "❌ " + s.stats.no
                        GuestFilter.NOT_INVITED -> stringResource(R.string.filter_not_invited)
                    }
                }, vm::setFilter) { "gf_${it.name.lowercase()}" }
            }
            if (s.list.isEmpty()) item { CardBox { Text(stringResource(R.string.nobody_here), style = MaterialTheme.typography.bodyLarge) } }
            items(s.list, key = { it.id }) { g ->
                CardBox {
                    ItemRow(g.rsvp.emoji, g.rsvp.color, g.name + if (g.persons > 1) " (${g.persons})" else "",
                        listOfNotNull(g.side.emoji + " " + stringResource(g.side.labelRes()), g.group.ifBlank { null },
                            if (g.invited) stringResource(R.string.invited) else stringResource(R.string.not_invited)).joinToString(" · "),
                        onClick = { edit = g }, modifier = Modifier.testTag("guest_${g.id}")) {
                        TextButton(onClick = { invite = g }) { Text(stringResource(R.string.action_invite)) }
                    }
                }
            }
        }
    }
    if (adding || edit != null) GuestDialog(edit, s, { adding = false; edit = null }, onDelete = edit?.let { g -> { vm.delete(g) } }) { n, sd, gr, ph, p, r, inv, note ->
        vm.save(edit, n, sd, gr, ph, p, r, inv, note)
    }
    invite?.let { g -> InviteDialog(g, s.event, onSent = { vm.markInvited(g) }) { invite = null } }
}

private fun guestList(title: String, s: GuestsState, rsvp: Map<Rsvp, String>): String = buildString {
    append(title).append('\n')
    s.list.forEachIndexed { i, g ->
        append("${i + 1}. ${g.name}").append(if (g.persons > 1) " (${g.persons})" else "").append(" – ").append(rsvp.getValue(g.rsvp))
        if (g.group.isNotBlank()) append(" · ").append(g.group)
        append('\n')
    }
    append("= ${s.list.sumOf { it.persons }}")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuestDialog(
    existing: Guest?, s: GuestsState, onDismiss: () -> Unit, onDelete: (() -> Unit)?,
    onSave: (String, Side, String, String, String, Rsvp, Boolean, String) -> Boolean,
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var side by remember { mutableStateOf(existing?.side ?: s.side ?: Side.BOTH) }
    var group by remember { mutableStateOf(existing?.group.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var persons by remember { mutableStateOf((existing?.persons ?: 1).toString()) }
    var rsvp by remember { mutableStateOf(existing?.rsvp ?: Rsvp.PENDING) }
    var invited by remember { mutableStateOf(existing?.invited ?: false) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_guest else R.string.guest_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_guest_name), max = Validation.NAME_MAX,
                    placeholder = stringResource(R.string.field_guest_name_hint), modifier = Modifier.testTag("guest_name"))
                NumberField(persons, { persons = it; invalid = false }, stringResource(R.string.field_persons), maxDigits = 2, modifier = Modifier.testTag("guest_persons"))
                ChoiceChips(Side.entries, side, { it.emoji + " " + stringResource(it.labelRes()) }, { side = it }) { "gs_${it.code}" }
                TextInput(group, { group = it }, stringResource(R.string.field_group), max = Validation.GROUP_MAX, placeholder = stringResource(R.string.field_group_hint))
                if (s.groups.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { s.groups.forEach { g -> AssistChip(onClick = { group = g }, label = { Text(g) }) } }
                OutlinedTextField(phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18); invalid = false }, singleLine = true,
                    label = { Text(stringResource(R.string.field_phone)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.field_rsvp), style = MaterialTheme.typography.titleSmall)
                ChoiceChips(Rsvp.entries, rsvp, { it.emoji + " " + stringResource(it.labelRes()) }, { rsvp = it }) { "gr_${it.code}" }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(invited, { invited = it }, modifier = Modifier.testTag("guest_invited"))
                    Text(stringResource(R.string.field_invited))
                }
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.field_guest_note_hint))
                if (invalid) Text(stringResource(R.string.error_guest), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(name, side, group, phone, persons, rsvp, invited, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("guest_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

@Composable
private fun InviteDialog(g: Guest, e: Event?, onSent: () -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val greet = g.name.substringBefore(' ')
    var text by remember {
        mutableStateOf(ctx.getString(R.string.msg_invite, greet, e?.title.orEmpty(), e?.date?.let(Dates::dayLabel) ?: "", e?.venue.orEmpty()).replace(" ,", ",").replace("  ", " "))
    }
    val number = Phone.international(g.phone)
    var noWhatsApp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.invite_title, g.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(text, { text = it.take(1000) }, modifier = Modifier.fillMaxWidth().testTag("msg_text"))
                if (number == null) Text(stringResource(R.string.msg_no_number), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (noWhatsApp) Text(stringResource(R.string.msg_no_whatsapp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                Row {
                    if (g.phone.isNotBlank()) TextButton(onClick = { sms(ctx, g.phone, text); onSent(); onDismiss() }) { Text(stringResource(R.string.action_sms)) }
                    TextButton(onClick = { shareText(ctx, text); onSent(); onDismiss() }) { Text(stringResource(R.string.action_other_app)) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = number != null, onClick = { if (openWhatsApp(ctx, number!!, text)) { onSent(); onDismiss() } else noWhatsApp = true }, modifier = Modifier.testTag("send_whatsapp")) {
                Text(stringResource(R.string.action_open_whatsapp))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
