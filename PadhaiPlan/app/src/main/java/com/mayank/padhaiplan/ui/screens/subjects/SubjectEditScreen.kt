package com.mayank.padhaiplan.ui.screens.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.padhaiplan.R
import com.mayank.padhaiplan.domain.SUBJECT_COLORS
import com.mayank.padhaiplan.domain.SUBJECT_EMOJIS
import com.mayank.padhaiplan.domain.Validation
import com.mayank.padhaiplan.ui.SubjectEditViewModel
import com.mayank.padhaiplan.ui.components.ChoiceChips
import com.mayank.padhaiplan.ui.components.DateButton
import com.mayank.padhaiplan.ui.components.PrimaryButton
import com.mayank.padhaiplan.ui.components.SubScreen
import com.mayank.padhaiplan.ui.components.minutesText
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubjectEditScreen(vm: SubjectEditViewModel, today: LocalDate, onDone: (Long?) -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(s.savedId) { s.savedId?.let { onDone(it) } }
    SubScreen(stringResource(if (s.isEdit) R.string.subject_edit_title else R.string.subject_add_title), { onDone(null) }) { pad ->
        if (s.loading) return@SubScreen
        Column(
            Modifier.fillMaxSize().padding(pad).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = s.name, onValueChange = vm::setName, singleLine = true, isError = s.nameError,
                label = { Text(stringResource(R.string.field_subject)) }, placeholder = { Text(stringResource(R.string.field_subject_hint)) },
                supportingText = if (s.nameError) { { Text(stringResource(R.string.error_required)) } } else null,
                modifier = Modifier.fillMaxWidth().testTag("subject_name"),
            )
            Text(stringResource(R.string.field_icon), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SUBJECT_EMOJIS.forEachIndexed { i, e ->
                    Box(
                        Modifier.size(44.dp).clip(CircleShape)
                            .background(if (i == s.emojiIndex) Color(SUBJECT_COLORS[s.colorIndex.mod(SUBJECT_COLORS.size)]).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { vm.setEmoji(i) },
                        contentAlignment = Alignment.Center,
                    ) { Text(e, style = MaterialTheme.typography.titleMedium) }
                }
            }
            Text(stringResource(R.string.field_colour), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SUBJECT_COLORS.forEachIndexed { i, c ->
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(Color(c))
                            .then(if (i == s.colorIndex.mod(SUBJECT_COLORS.size)) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { vm.setColor(i) },
                    )
                }
            }
            Text(stringResource(R.string.field_weekly_goal), style = MaterialTheme.typography.titleSmall)
            ChoiceChips(Validation.GOAL_CHOICES, s.weeklyGoal, { if (it == 0) stringResource(R.string.goal_none) else minutesText(it) }, vm::setGoal) { "goal_$it" }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.field_exam_date), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(checked = s.hasExam, onCheckedChange = vm::setHasExam, modifier = Modifier.testTag("has_exam"))
            }
            if (s.hasExam) DateButton(s.exam, today, allowFuture = true, onPick = vm::setExam)
            PrimaryButton(stringResource(R.string.action_save), vm::save, Modifier.testTag("save"))
            Spacer(Modifier.height(24.dp))
        }
    }
}
