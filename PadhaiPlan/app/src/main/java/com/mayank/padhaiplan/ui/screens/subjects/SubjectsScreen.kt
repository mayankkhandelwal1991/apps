package com.mayank.padhaiplan.ui.screens.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.domain.SubjectProgress
import com.mayank.padhaiplan.ui.SubjectsViewModel
import com.mayank.padhaiplan.ui.components.EmptyState
import com.mayank.padhaiplan.ui.components.ItemRow
import com.mayank.padhaiplan.ui.components.ListCard
import com.mayank.padhaiplan.ui.components.PrimaryButton
import com.mayank.padhaiplan.ui.components.ShareBar
import com.mayank.padhaiplan.ui.components.TabScaffold
import com.mayank.padhaiplan.ui.components.minutesText

@Composable
fun SubjectsScreen(vm: SubjectsViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_subjects), outer,
        fab = {
            if (s.list.isNotEmpty()) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(stringResource(R.string.action_add_subject)) }, modifier = Modifier.testTag("fab_add"))
        },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("subjects"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.list.isEmpty()) {
                item {
                    EmptyState("📘", stringResource(R.string.today_empty_title), stringResource(R.string.today_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_subject), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            items(s.list, key = { it.subject.id }) { p -> ListCard(listOf(p)) { SubjectCard(p) { onOpen(p.subject.id) } } }
        }
    }
}

@Composable
fun subjectSummary(p: SubjectProgress): String = listOfNotNull(
    if (p.topics > 0) stringResource(R.string.topics_done, p.done, p.topics) else stringResource(R.string.topics_none),
    stringResource(R.string.week_time, minutesText(p.weekMinutes)) + if (p.subject.weeklyGoalMinutes > 0) " / " + minutesText(p.subject.weeklyGoalMinutes) else "",
    p.examInDays?.let { if (it == 0) stringResource(R.string.exam_today) else pluralStringResource(R.plurals.exam_in, it, it) },
).joinToString(" · ")

@Composable
private fun SubjectCard(p: SubjectProgress, onClick: () -> Unit) {
    Column {
        ItemRow(p.subject.emoji, p.subject.color, p.subject.name, subjectSummary(p), onClick = onClick, modifier = Modifier.testTag("subject_${p.subject.id}"))
        if (p.topics > 0) {
            ShareBar(p.fraction, Color(p.subject.color), Modifier.padding(start = 70.dp, end = 16.dp, bottom = 12.dp), height = 6)
        }
    }
}
