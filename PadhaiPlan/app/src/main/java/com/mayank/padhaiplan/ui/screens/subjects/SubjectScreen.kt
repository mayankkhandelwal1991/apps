package com.mayank.padhaiplan.ui.screens.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.domain.Session
import com.mayank.padhaiplan.domain.Topic
import com.mayank.padhaiplan.ui.SubjectViewModel
import com.mayank.padhaiplan.ui.components.ConfirmDialog
import com.mayank.padhaiplan.ui.components.HeroCard
import com.mayank.padhaiplan.ui.components.HeroLabel
import com.mayank.padhaiplan.ui.components.ItemRow
import com.mayank.padhaiplan.ui.components.ListCard
import com.mayank.padhaiplan.ui.components.LogTimeDialog
import com.mayank.padhaiplan.ui.components.PrimaryButton
import com.mayank.padhaiplan.ui.components.SectionTitle
import com.mayank.padhaiplan.ui.components.ShareBar
import com.mayank.padhaiplan.ui.components.SubScreen
import com.mayank.padhaiplan.ui.components.TimerCard
import com.mayank.padhaiplan.ui.components.TopicDialog
import com.mayank.padhaiplan.ui.components.TopicRow
import com.mayank.padhaiplan.ui.components.minutesText
import com.mayank.padhaiplan.util.Dates

private sealed interface SubjectDialog {
    data class EditTopic(val topic: Topic?) : SubjectDialog
    data object LogTime : SubjectDialog
    data class DeleteSession(val session: Session) : SubjectDialog
}

@Composable
fun SubjectScreen(vm: SubjectViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<SubjectDialog?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(s.loading, s.progress) { if (!s.loading && s.progress == null) onBack() }
    val p = s.progress

    SubScreen(
        p?.subject?.let { it.emoji + " " + it.name }.orEmpty(), onBack, onDelete = { confirmDelete = true },
        actions = { IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_subject")) { Icon(Icons.Filled.Edit, stringResource(R.string.action_edit)) } },
    ) { pad ->
        if (p == null) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).testTag("subject"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val t = s.timer
            if (t != null && t.subjectId == p.subject.id) TimerCard(t, p.subject, onStop = { vm.stopTimer(true) }, onDiscard = { vm.stopTimer(false) })
            else HeroCard {
                Column {
                    HeroLabel(stringResource(R.string.subject_syllabus))
                    Text("${(p.fraction * 100).toInt()}%", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    ShareBar(p.fraction, Color.White, track = Color.White.copy(alpha = 0.25f))
                    Spacer(Modifier.height(8.dp))
                    Text(subjectSummary(p), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text(stringResource(R.string.subject_total, minutesText(s.totalMinutes)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
            if (t == null || t.subjectId != p.subject.id) {
                PrimaryButton(stringResource(R.string.action_start_timer), { vm.startTimer(p.subject.id) }, Modifier.testTag("start_timer"))
                OutlinedButton(onClick = { dialog = SubjectDialog.LogTime }, modifier = Modifier.fillMaxWidth().testTag("log_time")) { Text(stringResource(R.string.action_log_time)) }
            }
            SectionTitle(stringResource(R.string.subject_topics)) {
                TextButton(onClick = { dialog = SubjectDialog.EditTopic(null) }, modifier = Modifier.testTag("add_topic")) { Text("+ " + stringResource(R.string.action_add)) }
            }
            if (s.topics.isEmpty()) Text(stringResource(R.string.subject_no_topics), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.topics) { topic -> TopicRow(topic, s.today, null, onToggle = { vm.toggleTopic(topic) }, onClick = { dialog = SubjectDialog.EditTopic(topic) }) }
            SectionTitle(stringResource(R.string.subject_sessions))
            if (s.sessions.isEmpty()) Text(stringResource(R.string.subject_no_sessions), color = MaterialTheme.colorScheme.onSurfaceVariant)
            else ListCard(s.sessions.take(50)) { x ->
                ItemRow("⏱️", p.subject.color, minutesText(x.minutes), listOfNotNull(Dates.dayLabel(x.date), x.note.ifBlank { null }).joinToString(" · "),
                    onClick = { dialog = SubjectDialog.DeleteSession(x) })
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (val d = dialog) {
        is SubjectDialog.EditTopic -> TopicDialog(
            d.topic, s.today, { dialog = null },
            onDelete = d.topic?.let { t -> { vm.deleteTopic(t) } },
            onRevised = d.topic?.let { t -> { vm.revised(t) } },
        ) { title, due -> vm.saveTopic(d.topic, title, due) }
        SubjectDialog.LogTime -> LogTimeDialog(s.today, { dialog = null }) { h, m, date, note -> vm.logSession(p!!.subject.id, h, m, date, note) }
        is SubjectDialog.DeleteSession -> ConfirmDialog(
            stringResource(R.string.delete_session_title), minutesText(d.session.minutes) + " · " + Dates.date(d.session.date), stringResource(R.string.action_delete),
            onConfirm = { vm.deleteSession(d.session) }, onDismiss = { dialog = null },
        )
        null -> Unit
    }
    if (confirmDelete) ConfirmDialog(
        stringResource(R.string.delete_subject_title), stringResource(R.string.delete_subject_body), stringResource(R.string.action_delete),
        onConfirm = { vm.deleteSubject() }, onDismiss = { confirmDelete = false },
    )
}
