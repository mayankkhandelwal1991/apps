package com.mayank.lenadena.ui.screens.people

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.lenadena.R
import com.mayank.lenadena.domain.Money
import com.mayank.lenadena.domain.Person
import com.mayank.lenadena.domain.PersonCard
import com.mayank.lenadena.domain.Validation
import com.mayank.lenadena.ui.PeopleFilter
import com.mayank.lenadena.ui.PeopleViewModel
import com.mayank.lenadena.ui.components.AmountText
import com.mayank.lenadena.ui.components.CardBox
import com.mayank.lenadena.ui.components.ChoiceChips
import com.mayank.lenadena.ui.components.EmptyState
import com.mayank.lenadena.ui.components.HeroCard
import com.mayank.lenadena.ui.components.HeroLabel
import com.mayank.lenadena.ui.components.ItemRow
import com.mayank.lenadena.ui.components.ListCard
import com.mayank.lenadena.ui.components.NotificationNudge
import com.mayank.lenadena.ui.components.PrimaryButton
import com.mayank.lenadena.ui.components.TabScaffold
import com.mayank.lenadena.ui.components.TextInput
import com.mayank.lenadena.ui.components.dueColor
import com.mayank.lenadena.ui.components.dueText
import com.mayank.lenadena.ui.theme.LocalMoneyColors
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun PeopleScreen(vm: PeopleViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    var adding by remember { mutableStateOf(false) }
    TabScaffold(
        stringResource(R.string.app_name), outer,
        fab = { if (s.all > 0) ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_person)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("people"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item {
                HeroCard {
                    Row {
                        Column(Modifier.weight(1f)) {
                            HeroLabel(stringResource(R.string.you_will_get))
                            AmountText(s.toGet, MaterialTheme.typography.headlineSmall, Color.White)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            HeroLabel(stringResource(R.string.you_will_give))
                            AmountText(s.toGive, MaterialTheme.typography.headlineSmall, Color.White)
                        }
                    }
                }
            }
            if (s.all == 0) {
                item {
                    EmptyState("🤝", stringResource(R.string.people_empty_title), stringResource(R.string.people_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_person), { adding = true }, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            if (s.all > 6) item {
                OutlinedTextField(s.query, vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.search_people)) }, modifier = Modifier.fillMaxWidth().testTag("search"))
            }
            item {
                ChoiceChips(PeopleFilter.entries, s.filter, {
                    stringResource(when (it) { PeopleFilter.OPEN -> R.string.filter_open; PeopleFilter.GET -> R.string.filter_get; PeopleFilter.GIVE -> R.string.filter_give; PeopleFilter.SETTLED -> R.string.filter_settled })
                }, vm::setFilter) { "pf_${it.name.lowercase()}" }
            }
            if (s.list.isEmpty()) item { CardBox { Text(stringResource(R.string.nobody_here), style = MaterialTheme.typography.bodyLarge) } }
            else item { ListCard(s.list) { c -> PersonRow(c, s.today) { onOpen(c.person.id) } } }
        }
    }
    if (adding) PersonDialog(null, { adding = false }) { n, p, note -> vm.add(n, p, note, onOpen) }
}

@Composable
private fun PersonRow(c: PersonCard, today: LocalDate, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val days = c.dueDate?.let { ChronoUnit.DAYS.between(today, it).toInt() }
    val sub = when {
        c.balance == 0L && c.count > 0 -> stringResource(R.string.settled)
        c.count == 0 -> stringResource(R.string.no_entries)
        days != null -> stringResource(if (c.balance > 0) R.string.return_by else R.string.repay_by, dueText(days))
        else -> stringResource(if (c.balance > 0) R.string.they_owe else R.string.you_owe)
    }
    ItemRow(c.person.name.take(1).uppercase(), if (c.balance >= 0) 0xFF2E7D32 else 0xFFC62828, c.person.name, sub,
        subtitleColor = if (days != null && c.balance != 0L) dueColor(days, 2) else Color.Unspecified, onClick = onClick, modifier = Modifier.testTag("person_${c.person.id}")) {
        if (c.balance != 0L) Text(Money.format(kotlin.math.abs(c.balance)), style = MaterialTheme.typography.titleMedium, color = if (c.balance > 0) mc.income else mc.expense)
    }
}

@Composable
fun PersonDialog(existing: Person?, onDismiss: () -> Unit, onSave: (String, String, String) -> Boolean) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var phone by remember { mutableStateOf(existing?.phone.orEmpty()) }
    var note by remember { mutableStateOf(existing?.note.orEmpty()) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (existing == null) R.string.action_add_person else R.string.person_edit)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextInput(name, { name = it; invalid = false }, stringResource(R.string.field_name), max = Validation.NAME_MAX,
                    placeholder = stringResource(R.string.field_name_hint), modifier = Modifier.testTag("person_name"))
                OutlinedTextField(phone, { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(18); invalid = false }, singleLine = true,
                    label = { Text(stringResource(R.string.field_phone)) }, supportingText = { Text(stringResource(R.string.field_phone_hint)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth().testTag("person_phone"))
                TextInput(note, { note = it }, stringResource(R.string.field_note_optional), max = Validation.NOTE_MAX, placeholder = stringResource(R.string.field_person_note_hint))
                if (invalid) Text(stringResource(R.string.error_person), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = { if (onSave(name, phone, note)) onDismiss() else invalid = true }, modifier = Modifier.testTag("person_save")) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
