package com.mayank.tuitionfees.ui.screens.classes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.ui.BatchClass
import com.mayank.tuitionfees.ui.ClassesViewModel
import com.mayank.tuitionfees.ui.Mark
import com.mayank.tuitionfees.ui.components.CardBox
import com.mayank.tuitionfees.ui.components.DateButton
import com.mayank.tuitionfees.ui.components.EmptyState
import com.mayank.tuitionfees.ui.components.NotificationNudge
import com.mayank.tuitionfees.ui.components.PrimaryButton
import com.mayank.tuitionfees.ui.components.TabScaffold
import com.mayank.tuitionfees.ui.theme.LocalMoneyColors
import com.mayank.tuitionfees.util.Dates

@Composable
fun ClassesScreen(vm: ClassesViewModel, outer: PaddingValues, onAddStudent: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_classes), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("classes"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasStudents) {
                item {
                    EmptyState("📚", stringResource(R.string.classes_empty_title), stringResource(R.string.classes_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_student), onAddStudent, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(s.remindersOn) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.setDate(s.date.minusDays(1)) }, modifier = Modifier.testTag("day_prev")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.day_previous)) }
                    DateButton(s.date, s.today, allowFuture = false, onPick = vm::setDate, modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.setDate(s.date.plusDays(1)) }, enabled = s.date < s.today, modifier = Modifier.testTag("day_next")) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.day_next))
                    }
                }
            }
            item { Text(stringResource(R.string.classes_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (s.classes.isEmpty()) item { CardBox { Text(stringResource(R.string.classes_none, Dates.dayLabel(s.date)), style = MaterialTheme.typography.bodyLarge) } }
            s.classes.forEach { c -> item(key = c.batch?.id ?: -1L) { ClassCard(c, vm, onOpen) } }
            if (s.hiddenCount > 0 || s.showAll) item {
                TextButton(onClick = { vm.setShowAll(!s.showAll) }, modifier = Modifier.testTag("show_all")) {
                    Text(if (s.showAll) stringResource(R.string.classes_show_today) else stringResource(R.string.classes_show_all, s.hiddenCount))
                }
            }
        }
    }
}

@Composable
private fun ClassCard(c: BatchClass, vm: ClassesViewModel, onOpen: (Long) -> Unit) {
    CardBox(Modifier.testTag("batch_${c.batch?.id ?: 0}")) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text((c.batch?.name ?: stringResource(R.string.no_batch)) + (c.batch?.time?.let { " · " + Dates.time(it) } ?: ""), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.class_count, c.present, c.absent, c.marks.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (c.marks.any { it.present == null }) TextButton(onClick = { vm.markAll(c, true) }, modifier = Modifier.testTag("all_present_${c.batch?.id ?: 0}")) {
                    Text(stringResource(R.string.action_rest_present))
                }
            }
            c.marks.forEachIndexed { i, m ->
                if (i > 0) HorizontalDivider()
                MarkRow(m, { vm.mark(m, it) }) { onOpen(m.student.id) }
            }
        }
    }
}

@Composable
private fun MarkRow(m: Mark, onMark: (Boolean?) -> Unit, onOpen: () -> Unit) {
    val mc = LocalMoneyColors.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        TextButton(onClick = onOpen, modifier = Modifier.weight(1f)) {
            Text(m.student.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
        }
        FilterChip(selected = m.present == true, onClick = { onMark(if (m.present == true) null else true) },
            label = { Text("P", color = if (m.present == true) mc.income else MaterialTheme.colorScheme.onSurfaceVariant) }, modifier = Modifier.testTag("p_${m.student.id}"))
        FilterChip(selected = m.present == false, onClick = { onMark(if (m.present == false) null else false) },
            label = { Text("A", color = if (m.present == false) mc.expense else MaterialTheme.colorScheme.onSurfaceVariant) }, modifier = Modifier.padding(start = 6.dp).testTag("a_${m.student.id}"))
    }
}
