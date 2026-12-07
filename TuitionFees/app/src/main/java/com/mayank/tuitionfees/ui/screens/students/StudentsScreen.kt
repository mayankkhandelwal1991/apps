package com.mayank.tuitionfees.ui.screens.students

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.domain.Money
import com.mayank.tuitionfees.domain.StudentCard
import com.mayank.tuitionfees.ui.StudentsViewModel
import com.mayank.tuitionfees.ui.components.EmptyState
import com.mayank.tuitionfees.ui.components.ItemRow
import com.mayank.tuitionfees.ui.components.ListCard
import com.mayank.tuitionfees.ui.components.PrimaryButton
import com.mayank.tuitionfees.ui.components.SectionTitle
import com.mayank.tuitionfees.ui.components.TabScaffold
import com.mayank.tuitionfees.ui.theme.LocalMoneyColors
import com.mayank.tuitionfees.util.Dates

@Composable
fun StudentsScreen(vm: StudentsViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit, onBatches: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_students), outer,
        actions = { TextButton(onClick = onBatches, modifier = Modifier.testTag("batches")) { Text(stringResource(R.string.action_batches)) } },
        fab = { if (s.hasStudents) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_student)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("students"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasStudents) {
                item {
                    EmptyState("🎒", stringResource(R.string.students_empty_title), stringResource(R.string.students_empty_body)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!s.hasBatches) OutlinedButton(onClick = onBatches, modifier = Modifier.fillMaxWidth().testTag("setup_batches")) { Text(stringResource(R.string.action_setup_batches)) }
                            PrimaryButton(stringResource(R.string.action_add_student), onAdd, Modifier.testTag("add_first"))
                        }
                    }
                }
                return@LazyColumn
            }
            item {
                OutlinedTextField(
                    value = s.query, onValueChange = vm::setQuery, singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text(stringResource(R.string.students_search)) }, modifier = Modifier.fillMaxWidth().testTag("search"),
                )
            }
            if (s.totalDue > 0) item { Text(stringResource(R.string.students_total_due, Money.format(s.totalDue)), style = MaterialTheme.typography.bodyMedium) }
            s.groups.forEach { (b, list) ->
                item { SectionTitle((b?.name ?: stringResource(R.string.no_batch)) + " · " + list.size) }
                item { ListCard(list) { c -> StudentRow(c) { onOpen(c.student.id) } } }
            }
            if (s.left.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.students_left) + " · " + s.left.size) }
                item { ListCard(s.left) { c -> StudentRow(c) { onOpen(c.student.id) } } }
            }
        }
    }
}

@Composable
fun StudentRow(c: StudentCard, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    val sub = listOfNotNull(c.student.parent.ifBlank { null }, if (c.feeNow > 0) stringResource(R.string.fee_per_month, Money.format(c.feeNow)) else null,
        c.student.left?.let { stringResource(R.string.left_on, Dates.date(it)) }).joinToString(" · ")
    ItemRow("🎒", if (c.student.left != null) 0xFF78909C else 0xFF00695C, c.student.name, sub.ifBlank { null }, onClick = onClick, modifier = Modifier.testTag("student_${c.student.id}")) {
        if (c.due > 0) Text(Money.format(c.due), style = MaterialTheme.typography.titleSmall, color = mc.expense)
        else Text("✓", style = MaterialTheme.typography.titleSmall, color = if (c.months.isEmpty()) Color.Unspecified else mc.income)
    }
}
