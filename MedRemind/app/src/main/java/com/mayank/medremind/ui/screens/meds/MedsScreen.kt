package com.mayank.medremind.ui.screens.meds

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.medremind.R
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.ui.MedsViewModel
import com.mayank.medremind.ui.components.EmptyState
import com.mayank.medremind.ui.components.ItemRow
import com.mayank.medremind.ui.components.ListCard
import com.mayank.medremind.ui.components.PrimaryButton
import com.mayank.medremind.ui.components.SectionTitle
import com.mayank.medremind.ui.components.TabScaffold
import com.mayank.medremind.ui.doseText
import com.mayank.medremind.ui.qtyText
import com.mayank.medremind.ui.theme.LocalMoneyColors
import com.mayank.medremind.util.Dates
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun MedsScreen(vm: MedsViewModel, outer: PaddingValues, onAdd: (Long) -> Unit, onOpen: (Long) -> Unit, onFamily: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(
        stringResource(R.string.tab_medicines), outer,
        actions = { TextButton(onClick = onFamily, modifier = Modifier.testTag("family")) { Text(stringResource(R.string.action_family)) } },
        fab = { if (s.groups.isNotEmpty()) ExtendedFloatingActionButton(onClick = { onAdd(0) }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_medicine)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("medicines"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.groups.isEmpty()) {
                item {
                    EmptyState("💊", stringResource(R.string.meds_empty_title), stringResource(R.string.meds_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_medicine), { onAdd(0) }, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            if (s.lowCount > 0) item { Text(stringResource(R.string.meds_low_count, s.lowCount), style = MaterialTheme.typography.bodyMedium, color = LocalMoneyColors.current.expense) }
            s.groups.forEach { (p, list) ->
                item(key = "p_${p.id}") { SectionTitle("${p.emoji} ${p.name} · ${list.count { !it.paused && !it.finished(s.today) }}") }
                item(key = "l_${p.id}") { ListCard(list) { m -> MedRow(m, s.today) { onOpen(m.id) } } }
                item(key = "a_${p.id}") {
                    TextButton(onClick = { onAdd(p.id) }, modifier = Modifier.testTag("add_for_${p.id}")) { Text(stringResource(R.string.action_add_for, p.name)) }
                }
            }
        }
    }
}

@Composable
fun timesText(m: Medicine): String = m.times.joinToString(", ") { Dates.time(LocalTime.of(it / 60, it % 60)) }

@Composable
private fun MedRow(m: Medicine, today: LocalDate, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    val off = m.paused || m.finished(today)
    val status = when {
        m.paused -> stringResource(R.string.paused)
        m.finished(today) -> stringResource(R.string.course_done)
        else -> null
    }
    ItemRow(m.form.emoji, if (off) 0xFF78909C else 0xFF1565C0, m.name, listOfNotNull(status, doseText(ctx, m), timesText(m)).joinToString(" · "),
        onClick = onClick, modifier = Modifier.testTag("med_${m.id}")) {
        m.stock?.let { st ->
            Text(qtyText(ctx, m.form, st), style = MaterialTheme.typography.labelMedium, color = if (m.lowStock && !off) mc.expense else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
