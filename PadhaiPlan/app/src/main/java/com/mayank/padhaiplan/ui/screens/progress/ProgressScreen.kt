package com.mayank.padhaiplan.ui.screens.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.ui.ProgressViewModel
import com.mayank.padhaiplan.ui.components.Bars
import com.mayank.padhaiplan.ui.components.CardBox
import com.mayank.padhaiplan.ui.components.EmptyState
import com.mayank.padhaiplan.ui.components.HeroCard
import com.mayank.padhaiplan.ui.components.HeroLabel
import com.mayank.padhaiplan.ui.components.ItemRow
import com.mayank.padhaiplan.ui.components.ListCard
import com.mayank.padhaiplan.ui.components.SectionTitle
import com.mayank.padhaiplan.ui.components.ShareBar
import com.mayank.padhaiplan.ui.components.TabScaffold
import com.mayank.padhaiplan.ui.components.minutesText
import com.mayank.padhaiplan.util.Dates

@Composable
fun ProgressScreen(vm: ProgressViewModel, outer: PaddingValues) {
    val s by vm.state.collectAsStateWithLifecycle()
    TabScaffold(stringResource(R.string.tab_progress), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("progress"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.progress_week))
                        Text(minutesText(s.weekMinutes), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(listOf(
                            if (s.streak > 0) pluralStringResource(R.plurals.streak_days, s.streak, s.streak) else stringResource(R.string.streak_none),
                            stringResource(R.string.topics_done, s.topicsDone, s.topicsTotal),
                        ).joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(stringResource(R.string.progress_total, minutesText(s.totalMinutes)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item {
                SectionTitle(stringResource(R.string.progress_last_7))
                CardBox { Bars(s.week.map { (d, m) -> Dates.weekdays()[d.dayOfWeek.value - 1] to m }, MaterialTheme.colorScheme.primary) }
            }
            if (s.subjects.isEmpty()) {
                item { EmptyState("📈", stringResource(R.string.progress_empty_title), stringResource(R.string.progress_empty_body)) }
                return@LazyColumn
            }
            item {
                SectionTitle(stringResource(R.string.progress_by_subject))
                CardBox {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        s.subjects.forEach { p ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.subject.emoji + "  " + p.subject.name, modifier = Modifier.weight(1f))
                                Text(minutesText(p.weekMinutes) + if (p.subject.weeklyGoalMinutes > 0) " / " + minutesText(p.subject.weeklyGoalMinutes) else "",
                                    style = MaterialTheme.typography.titleSmall)
                            }
                            val goal = p.subject.weeklyGoalMinutes
                            ShareBar(if (goal > 0) p.weekMinutes.toFloat() / goal else if (p.weekMinutes > 0) 1f else 0f, Color(p.subject.color))
                        }
                    }
                }
            }
            if (s.recent.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.progress_recent)) }
                item {
                    ListCard(s.recent) { (x, sub) ->
                        ItemRow(sub?.emoji ?: "⏱️", sub?.color ?: 0xFF78909C, (sub?.name ?: "") + " · " + minutesText(x.minutes),
                            listOfNotNull(Dates.dayLabel(x.date), x.note.ifBlank { null }).joinToString(" · "))
                    }
                }
            }
        }
    }
}
