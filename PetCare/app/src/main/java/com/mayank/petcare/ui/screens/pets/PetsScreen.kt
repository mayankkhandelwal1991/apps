package com.mayank.petcare.ui.screens.pets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.petcare.R
import com.mayank.petcare.domain.Care
import com.mayank.petcare.domain.Due
import com.mayank.petcare.domain.Pet
import com.mayank.petcare.domain.PetCard
import com.mayank.petcare.ui.PetsViewModel
import com.mayank.petcare.ui.components.EmptyState
import com.mayank.petcare.ui.components.ItemRow
import com.mayank.petcare.ui.components.ListCard
import com.mayank.petcare.ui.components.NotificationNudge
import com.mayank.petcare.ui.components.PrimaryButton
import com.mayank.petcare.ui.components.SectionTitle
import com.mayank.petcare.ui.components.TabScaffold
import com.mayank.petcare.ui.components.dueColor
import com.mayank.petcare.ui.components.dueText
import com.mayank.petcare.ui.labelRes
import com.mayank.petcare.util.Dates
import java.time.LocalDate

@Composable
fun PetsScreen(vm: PetsViewModel, outer: PaddingValues, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }
    TabScaffold(
        stringResource(R.string.tab_pets), outer,
        fab = { if (s.cards.isNotEmpty()) ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_pet)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("pets"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.cards.isEmpty()) {
                item {
                    EmptyState("🐾", stringResource(R.string.pets_empty_title), stringResource(R.string.pets_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_pet), { adding = true }, Modifier.testTag("add_first"))
                    }
                }
            } else {
                item { NotificationNudge(s.remindersOn) }
                item { ListCard(s.cards) { c -> PetRow(c, s.today) { onOpen(c.pet.id) } } }
                if (s.soon.isNotEmpty()) {
                    item { SectionTitle(stringResource(R.string.coming_up)) }
                    item { ListCard(s.soon) { d -> DueRow(d, s.today) { onOpen(d.pet.id) } } }
                }
            }
            if (s.archived.isNotEmpty()) {
                item { TextButton(onClick = { showArchived = !showArchived }) { Text(stringResource(R.string.archived_count, s.archived.size)) } }
                if (showArchived) item { ListCard(s.archived) { c -> PetRow(c, s.today) { onOpen(c.pet.id) } } }
            }
        }
    }
    if (adding) PetDialog(null, s.today, { adding = false }) { n, sp, b, sx, bd, v, vp, note -> vm.add(n, sp, b, sx, bd, v, vp, note, onOpen) }
}

@Composable
fun petLine(p: Pet, today: LocalDate): String = listOfNotNull(
    p.breed.ifBlank { stringResource(p.species.labelRes()) },
    p.birth?.let { ageText(it, today) },
).joinToString(" · ")

@Composable
fun ageText(birth: LocalDate, today: LocalDate): String {
    val a = Care.age(birth, today)
    return when {
        a.years > 0 && a.months > 0 -> pluralStringResource(R.plurals.age_years, a.years, a.years) + " " + pluralStringResource(R.plurals.age_months, a.months, a.months)
        a.years > 0 -> pluralStringResource(R.plurals.age_years, a.years, a.years)
        a.months > 0 -> pluralStringResource(R.plurals.age_months, a.months, a.months)
        else -> pluralStringResource(R.plurals.age_days, a.days, a.days)
    }
}

@Composable
private fun PetRow(c: PetCard, today: LocalDate, onClick: () -> Unit) {
    val d = c.nextDue
    val sub = petLine(c.pet, today) + (d?.let { "\n" + it.record.title + " · " + dueText(it.days(today)) } ?: "")
    ItemRow(c.pet.species.emoji, 0xFF00796B, c.pet.name, sub, onClick = onClick, modifier = Modifier.testTag("pet_${c.pet.id}"),
        subtitleColor = if (d != null && d.days(today) <= 7) dueColor(d.days(today)) else androidx.compose.ui.graphics.Color.Unspecified) {
        if (c.overdue > 0) Text("⚠️ ${c.overdue}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
fun DueRow(d: Due, today: LocalDate, trailing: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val days = d.days(today)
    ItemRow(d.record.kind.emoji, d.record.kind.color, d.pet.name + " · " + d.record.title, Dates.date(d.date) + " · " + dueText(days),
        subtitleColor = dueColor(days), onClick = onClick, trailing = trailing)
}
