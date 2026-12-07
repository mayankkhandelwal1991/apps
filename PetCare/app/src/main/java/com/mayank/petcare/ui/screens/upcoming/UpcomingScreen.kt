package com.mayank.petcare.ui.screens.upcoming

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.petcare.R
import com.mayank.petcare.domain.Due
import com.mayank.petcare.domain.Money
import com.mayank.petcare.ui.UpcomingViewModel
import com.mayank.petcare.ui.components.CardBox
import com.mayank.petcare.ui.components.EmptyState
import com.mayank.petcare.ui.components.InfoRow
import com.mayank.petcare.ui.components.ListCard
import com.mayank.petcare.ui.components.SectionTitle
import com.mayank.petcare.ui.components.TabScaffold
import com.mayank.petcare.ui.screens.pets.DueRow
import com.mayank.petcare.ui.screens.pets.RecordDialog

@Composable
fun UpcomingScreen(vm: UpcomingViewModel, outer: PaddingValues, onPet: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var doneFor by remember { mutableStateOf<Due?>(null) }
    TabScaffold(stringResource(R.string.tab_upcoming), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("upcoming"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.dues.isEmpty()) item {
                EmptyState("📅", stringResource(R.string.upcoming_empty_title), stringResource(if (s.hasPets) R.string.upcoming_empty_body else R.string.upcoming_no_pets))
            } else {
                val overdue = s.dues.filter { it.days(s.today) < 0 }
                val week = s.dues.filter { it.days(s.today) in 0..7 }
                val later = s.dues.filter { it.days(s.today) > 7 }
                listOf(R.string.section_overdue to overdue, R.string.section_week to week, R.string.section_later to later).forEach { (title, l) ->
                    if (l.isNotEmpty()) {
                        item { SectionTitle(stringResource(title)) }
                        item {
                            ListCard(l) { d ->
                                DueRow(d, s.today, trailing = { TextButton(onClick = { doneFor = d }, modifier = Modifier.testTag("done_${d.record.id}")) { Text(stringResource(R.string.action_done)) } }) { onPet(d.pet.id) }
                            }
                        }
                    }
                }
            }
            if (s.spentYear > 0) item {
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.spending), style = MaterialTheme.typography.titleMedium)
                        InfoRow(stringResource(R.string.this_month), Money.format(s.spentMonth))
                        InfoRow(stringResource(R.string.this_year), Money.format(s.spentYear))
                    }
                }
            }
        }
    }
    doneFor?.let { d ->
        RecordDialog(null, d.pet.species, s.today, s.titles, { doneFor = null }, null, prefillKind = d.record.kind, prefillTitle = d.record.title,
            heading = stringResource(R.string.mark_done_title, d.record.title)) { k, t, date, c, n, note -> vm.saveRecord(d.pet.id, k, t, date, c, n, note) }
    }
}
