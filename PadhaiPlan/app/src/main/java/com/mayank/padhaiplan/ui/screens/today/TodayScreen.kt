package com.mayank.padhaiplan.ui.screens.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.ui.TodayViewModel
import com.mayank.padhaiplan.ui.components.CardBox
import com.mayank.padhaiplan.ui.components.EmptyState
import com.mayank.padhaiplan.ui.components.HeroCard
import com.mayank.padhaiplan.ui.components.HeroLabel
import com.mayank.padhaiplan.ui.components.ItemRow
import com.mayank.padhaiplan.ui.components.ListCard
import com.mayank.padhaiplan.ui.components.NotificationNudge
import com.mayank.padhaiplan.ui.components.PrimaryButton
import com.mayank.padhaiplan.ui.components.SectionTitle
import com.mayank.padhaiplan.ui.components.ShareBar
import com.mayank.padhaiplan.ui.components.TabScaffold
import com.mayank.padhaiplan.ui.components.TimerCard
import com.mayank.padhaiplan.ui.components.TopicRow
import com.mayank.padhaiplan.ui.components.dueColor
import com.mayank.padhaiplan.ui.components.minutesText
import com.mayank.padhaiplan.ui.theme.LocalMoneyColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(vm: TodayViewModel, outer: PaddingValues, onAddSubject: () -> Unit, onOpenSubject: (Long) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    TabScaffold(stringResource(R.string.tab_today), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("today"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (s.loading) return@LazyColumn
            if (s.subjects.isEmpty()) {
                item {
                    EmptyState("📚", stringResource(R.string.today_empty_title), stringResource(R.string.today_empty_body)) {
                        PrimaryButton(stringResource(R.string.action_add_subject), onAddSubject, Modifier.testTag("add_first"))
                    }
                }
                return@LazyColumn
            }
            val t = s.timer
            if (t != null) item { TimerCard(t, s.subject(t.subjectId), onStop = { vm.stopTimer(true) }, onDiscard = { vm.stopTimer(false) }) }
            else item {
                HeroCard {
                    Column {
                        HeroLabel(stringResource(R.string.today_studied))
                        Text(minutesText(s.minutesToday), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        if (s.dailyGoal > 0) {
                            Spacer(Modifier.height(6.dp))
                            Text(stringResource(R.string.today_goal, minutesText(s.dailyGoal)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Spacer(Modifier.height(6.dp))
                            ShareBar(s.minutesToday.toFloat() / s.dailyGoal, Color.White, track = Color.White.copy(alpha = 0.25f))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(if (s.streak > 0) pluralStringResource(R.plurals.streak_days, s.streak, s.streak) else stringResource(R.string.streak_none),
                            style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
            item { NotificationNudge(s.remindersOn) }
            if (t == null) item {
                SectionTitle(stringResource(R.string.today_start_timer))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.subjects.forEach { sub ->
                        AssistChip(onClick = { vm.startTimer(sub.id) }, label = { Text("▶ " + sub.emoji + " " + sub.name) }, modifier = Modifier.testTag("start_${sub.id}"))
                    }
                }
            }
            if (s.exams.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.today_exams)) }
                item {
                    ListCard(s.exams) { (sub, days) ->
                        ItemRow(sub.emoji, sub.color, sub.name, null, onClick = { onOpenSubject(sub.id) }) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(if (days == 0) stringResource(R.string.exam_today) else pluralStringResource(R.plurals.days_left, days, days),
                                    style = MaterialTheme.typography.titleSmall, color = dueColor(days, 7))
                            }
                        }
                    }
                }
            }
            item { SectionTitle(stringResource(R.string.today_due)) }
            if (s.due.isEmpty()) item { Text(stringResource(R.string.today_nothing_due), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else item {
                ListCard(s.due) { topic -> TopicRow(topic, s.today, s.subject(topic.subjectId), onToggle = { vm.toggleTopic(topic) }, onClick = { onOpenSubject(topic.subjectId) }) }
            }
        }
    }
}
