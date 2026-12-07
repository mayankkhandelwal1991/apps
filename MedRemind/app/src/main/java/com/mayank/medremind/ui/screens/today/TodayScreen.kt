package com.mayank.medremind.ui.screens.today

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.medremind.R
import com.mayank.medremind.domain.Dose
import com.mayank.medremind.domain.DoseStatus
import com.mayank.medremind.ui.TodayViewModel
import com.mayank.medremind.ui.components.CardBox
import com.mayank.medremind.ui.components.ChoiceChips
import com.mayank.medremind.ui.components.DateButton
import com.mayank.medremind.ui.components.EmptyState
import com.mayank.medremind.ui.components.HeroCard
import com.mayank.medremind.ui.components.HeroLabel
import com.mayank.medremind.ui.components.NotificationNudge
import com.mayank.medremind.ui.components.PrimaryButton
import com.mayank.medremind.ui.components.ShareBar
import com.mayank.medremind.ui.components.TabScaffold
import com.mayank.medremind.ui.doseText
import com.mayank.medremind.ui.qtyText
import com.mayank.medremind.ui.theme.LocalMoneyColors
import com.mayank.medremind.util.Dates
import java.time.LocalTime

@Composable
fun TodayScreen(vm: TodayViewModel, outer: PaddingValues, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshExact() }
    TabScaffold(
        stringResource(R.string.tab_today), outer,
        fab = { if (s.hasMeds) ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Filled.Add, null) }, text = { Text(stringResource(R.string.action_add_medicine)) }, modifier = Modifier.testTag("fab_add")) },
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("today"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (!s.hasMeds) {
                item {
                    EmptyState("💊", stringResource(R.string.today_empty_title), stringResource(R.string.today_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_medicine), onAdd, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            item { NotificationNudge(true) }
            if (!s.exactOk && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) item {
                CardBox(Modifier.testTag("exact_nudge")) {
                    Column {
                        Text(stringResource(R.string.exact_title), style = MaterialTheme.typography.titleSmall)
                        Text(stringResource(R.string.exact_body), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = {
                            runCatching { ctx.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + ctx.packageName))) }
                        }) { Text(stringResource(R.string.action_allow)) }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.setDate(s.date.minusDays(1)) }, modifier = Modifier.testTag("day_prev")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.day_previous)) }
                    DateButton(s.date, s.today, allowFuture = true, onPick = vm::setDate, modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.setDate(s.date.plusDays(1)) }, modifier = Modifier.testTag("day_next")) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.day_next)) }
                }
            }
            if (s.people.size > 1) item {
                ChoiceChips(listOf(null) + s.people.map { it.id }, s.person, { id ->
                    if (id == null) stringResource(R.string.everyone) else s.people.first { it.id == id }.let { "${it.emoji} ${it.name}" }
                }, vm::setPerson) { "pf_${it ?: 0}" }
            }
            item {
                HeroCard {
                    Column {
                        HeroLabel(if (s.date == s.today) stringResource(R.string.today_progress) else Dates.dayLabel(s.date))
                        Text(stringResource(R.string.taken_of, s.taken, s.total), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        ShareBar(if (s.total > 0) s.taken.toFloat() / s.total else 0f, Color.White, track = Color.White.copy(alpha = 0.25f))
                    }
                }
            }
            if (s.slots.isEmpty()) item { CardBox { Text(stringResource(R.string.no_doses_day), style = MaterialTheme.typography.bodyLarge) } }
            s.slots.forEach { (minute, doses) -> item(key = "slot_$minute") { SlotCard(minute, doses, s.now, s.date <= s.today, vm, onOpen) } }
            if (s.low.isNotEmpty()) item {
                CardBox(Modifier.testTag("low_stock")) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.low_stock_title), style = MaterialTheme.typography.titleSmall, color = LocalMoneyColors.current.expense)
                        s.low.forEach { m ->
                            TextButton(onClick = { onOpen(m.id) }) {
                                Text(m.name + " · " + stringResource(R.string.left_qty, qtyText(ctx, m.form, m.stock ?: 0)), modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            item { Text(stringResource(R.string.today_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun SlotCard(minute: Int, doses: List<Dose>, now: java.time.LocalDateTime, canMark: Boolean, vm: TodayViewModel, onOpen: (Long) -> Unit) {
    val ctx = LocalContext.current
    val mc = LocalMoneyColors.current
    val open = doses.count { it.log == null }
    CardBox(Modifier.testTag("slot_$minute")) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("⏰ " + Dates.time(LocalTime.of(minute / 60, minute % 60)), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (canMark && open > 1) TextButton(onClick = { vm.markAll(doses, DoseStatus.TAKEN) }, modifier = Modifier.testTag("all_taken_$minute")) { Text(stringResource(R.string.action_all_taken)) }
            }
            doses.forEachIndexed { i, d ->
                if (i > 0) HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Column(Modifier.weight(1f)) {
                        TextButton(onClick = { onOpen(d.medicine.id) }, contentPadding = PaddingValues(0.dp)) {
                            Text((d.person?.emoji?.plus(" ") ?: "") + d.medicine.name, style = MaterialTheme.typography.bodyLarge)
                        }
                        val status = when {
                            d.log?.status == DoseStatus.TAKEN -> stringResource(R.string.status_taken_at, Dates.time(d.log.at.toLocalTime()))
                            d.log?.status == DoseStatus.SKIPPED -> stringResource(R.string.status_skipped)
                            d.missed(now) -> stringResource(R.string.status_missed)
                            else -> null
                        }
                        Text(listOfNotNull(d.person?.name, doseText(ctx, d.medicine), status).joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                            color = when { d.log?.status == DoseStatus.TAKEN -> mc.income; d.log == null && d.missed(now) -> mc.expense; else -> MaterialTheme.colorScheme.onSurfaceVariant })
                    }
                    if (canMark) {
                        FilterChip(selected = d.log?.status == DoseStatus.TAKEN, onClick = { vm.mark(d, if (d.log?.status == DoseStatus.TAKEN) null else DoseStatus.TAKEN) },
                            label = { Text("✓") }, modifier = Modifier.testTag("take_${d.medicine.id}_$minute"))
                        FilterChip(selected = d.log?.status == DoseStatus.SKIPPED, onClick = { vm.mark(d, if (d.log?.status == DoseStatus.SKIPPED) null else DoseStatus.SKIPPED) },
                            label = { Text("✕") }, modifier = Modifier.padding(start = 6.dp).testTag("skip_${d.medicine.id}_$minute"))
                    }
                }
            }
        }
    }
}
