package com.mayank.shaadiplanner.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.ui.components.DateButton
import com.mayank.shaadiplanner.ui.components.dueText
import com.mayank.shaadiplanner.util.Dates
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** A date that may be left empty: "Add date" until picked, then the date with a clear button. */
@Composable
fun OptionalDate(date: LocalDate?, today: LocalDate, label: String, allowPast: Boolean = true, onChange: (LocalDate?) -> Unit) {
    if (date == null) {
        OutlinedButton(onClick = { onChange(today) }, modifier = Modifier.fillMaxWidth().testTag("add_date")) { Text(stringResource(R.string.action_add_date, label)) }
    } else Row(verticalAlignment = Alignment.CenterVertically) {
        DateButton(date, today, allowFuture = true, onPick = { if (allowPast || it >= today) onChange(it) }, modifier = Modifier.weight(1f), label = label)
        TextButton(onClick = { onChange(null) }) { Text(stringResource(R.string.action_clear)) }
    }
}

/** "12 Dec · in 3 days" / "12 Dec · 2 days overdue". */
@Composable
fun dueLine(d: LocalDate, today: LocalDate): String = Dates.shortDate(d) + " · " + dueText(ChronoUnit.DAYS.between(today, d).toInt())
