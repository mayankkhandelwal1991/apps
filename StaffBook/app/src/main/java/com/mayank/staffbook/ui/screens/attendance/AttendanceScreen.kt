package com.mayank.staffbook.ui.screens.attendance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.staffbook.R
import com.mayank.staffbook.domain.Mark
import com.mayank.staffbook.domain.PayType
import com.mayank.staffbook.ui.AttendanceViewModel
import com.mayank.staffbook.ui.MarkRow
import com.mayank.staffbook.ui.labelRes
import com.mayank.staffbook.ui.components.CardBox
import com.mayank.staffbook.ui.components.EmptyState
import com.mayank.staffbook.ui.components.HeroCard
import com.mayank.staffbook.ui.components.HeroLabel
import com.mayank.staffbook.ui.components.NotificationNudge
import com.mayank.staffbook.ui.components.PrimaryButton
import com.mayank.staffbook.ui.components.TabScaffold
import com.mayank.staffbook.util.Dates

private val QUICK = listOf(Mark.PRESENT, Mark.HALF, Mark.ABSENT, Mark.LEAVE)

@Composable
fun AttendanceScreen(vm: AttendanceViewModel, outer: PaddingValues, onAddStaff: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_attendance), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("attendance"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasStaff) {
                item {
                    EmptyState("👷", stringResource(R.string.staff_empty_title), stringResource(R.string.staff_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_staff), onAddStaff, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.setDay(s.day.minusDays(1)) }, modifier = Modifier.testTag("day_prev")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null) }
                    Text(if (s.day == s.today) stringResource(R.string.date_today) + " · " + Dates.dayLabel(s.day) else Dates.dayLabel(s.day),
                        style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.setDay(s.day.plusDays(1)) }, enabled = s.day < s.today, modifier = Modifier.testTag("day_next")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) }
                }
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.att_summary))
                        Text(stringResource(R.string.att_counts, s.count(Mark.PRESENT), s.count(Mark.HALF), s.count(Mark.ABSENT), s.count(Mark.LEAVE)),
                            style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(R.string.att_hint), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
            item { NotificationNudge(s.remindersOn) }
            if (s.rows.any { it.mark == null }) item {
                TextButton(onClick = vm::markAllPresent, modifier = Modifier.testTag("all_present")) { Text("✅ " + stringResource(R.string.action_all_present)) }
            }
            if (s.rows.isEmpty()) item { Text(stringResource(R.string.att_nobody), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(s.rows, key = { it.staff.id }) { r -> MarkCard(r, onMark = { vm.mark(r, it) }, onOpen = { onOpen(r.staff.id) }) }
        }
    }
}

@Composable
private fun MarkCard(r: MarkRow, onMark: (Mark) -> Unit, onOpen: () -> Unit) {
    CardBox(Modifier.testTag("mark_${r.staff.id}")) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(r.staff.name, style = MaterialTheme.typography.titleSmall)
                    val sub = listOfNotNull(r.staff.role.ifBlank { null },
                        if (r.mark == null && r.staff.payType == PayType.MONTHLY) stringResource(R.string.att_unmarked_monthly) else null,
                        if (r.mark == null && r.staff.payType == PayType.DAILY) stringResource(R.string.att_unmarked_daily) else null).joinToString(" · ")
                    if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onOpen) { Text(stringResource(R.string.action_open)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QUICK.forEach { m ->
                    FilterChip(
                        selected = r.mark == m, onClick = { onMark(m) },
                        label = { Text(stringResource(m.labelRes()), maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(m.color).copy(alpha = 0.25f)),
                        modifier = Modifier.testTag("m_${r.staff.id}_${m.code}"),
                    )
                }
            }
        }
    }
}
