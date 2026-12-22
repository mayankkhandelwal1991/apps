package com.mayank.paisatrack.ui.screens.budget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.paisatrack.R
import com.mayank.paisatrack.domain.BudgetStatus
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.Money
import com.mayank.paisatrack.ui.BudgetViewModel
import com.mayank.paisatrack.ui.CategoryBudgetRow
import com.mayank.paisatrack.ui.components.AmountText
import com.mayank.paisatrack.ui.components.BudgetBar
import com.mayank.paisatrack.ui.components.CategoryBadge
import com.mayank.paisatrack.ui.components.HeroCard
import com.mayank.paisatrack.ui.components.SectionTitle
import com.mayank.paisatrack.ui.components.TabScaffold
import com.mayank.paisatrack.ui.components.label
import com.mayank.paisatrack.ui.components.labelRes
import com.mayank.paisatrack.ui.theme.LocalMoneyColors
import com.mayank.paisatrack.util.Dates

/** Which budget the dialog edits: the monthly total (category = null) or one category. */
private data class Editing(val category: Category?, val current: Long?)

@Composable
fun BudgetScreen(vm: BudgetViewModel, outer: PaddingValues) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    var editing by remember { mutableStateOf<Editing?>(null) }

    TabScaffold(stringResource(R.string.budget_title, Dates.month(s.month)), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("budget"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding() + 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                HeroCard(Modifier.clickable { editing = Editing(null, s.total?.limit) }.testTag("budget_total")) {
                    Column {
                        Text(stringResource(R.string.budget_monthly), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                        val t = s.total
                        if (t == null) {
                            Text(stringResource(R.string.budget_not_set), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Spacer(Modifier.height(6.dp))
                            Text(stringResource(R.string.budget_tap_to_set), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                            Spacer(Modifier.height(6.dp))
                            Text(stringResource(R.string.budget_spent_so_far, Money.format(s.spentTotal)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        } else {
                            AmountText(t.limit, MaterialTheme.typography.displaySmall, Color.White)
                            Spacer(Modifier.height(10.dp))
                            BudgetBar(t, color = mc.accent, height = 12)
                            Spacer(Modifier.height(10.dp))
                            Text(stringResource(R.string.budget_used_of, Money.format(t.spent), Money.format(t.limit)), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text(
                                if (t.over) stringResource(R.string.budget_over_by, Money.format(-t.left))
                                else if (s.daysLeft > 0) stringResource(R.string.budget_per_day, Money.format(s.perDay), s.daysLeft)
                                else stringResource(R.string.budget_left, Money.format(t.left)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (t.over) Color(0xFFFFB4AB) else Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                }
            }
            item {
                SectionTitle(stringResource(R.string.budget_by_category))
                Text(stringResource(R.string.budget_by_category_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(s.rows, key = { it.category.code }) { row -> CategoryRow(row) { editing = Editing(row.category, row.limit) } }
        }
    }

    editing?.let { e ->
        var text by remember(e) { mutableStateOf(e.current?.let { Money.toEditable(it) } ?: "") }
        var invalid by remember(e) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (e.category == null) stringResource(R.string.budget_monthly) else e.category.label()) },
            text = {
                Column {
                    Text(stringResource(R.string.budget_dialog_hint), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = text, onValueChange = { text = it.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(13); invalid = false },
                        prefix = { Text("₹ ") }, singleLine = true, isError = invalid,
                        supportingText = if (invalid) { { Text(stringResource(R.string.error_amount)) } } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth().testTag("budget_input"),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { if (vm.setBudget(e.category, text)) editing = null else invalid = true }, modifier = Modifier.testTag("budget_save")) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                Row {
                    if (e.current != null) TextButton(onClick = { vm.setBudget(e.category, ""); editing = null }) {
                        Text(stringResource(R.string.action_remove), color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = { editing = null }) { Text(stringResource(R.string.action_cancel)) }
                }
            },
        )
    }
}

@Composable
private fun CategoryRow(row: CategoryBudgetRow, onClick: () -> Unit) {
    val mc = LocalMoneyColors.current
    Surface(
        onClick = onClick, shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().testTag("budget_${row.category.code}"),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(row.category)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row {
                    Text(row.category.label(), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    AmountText(row.spent, MaterialTheme.typography.titleSmall)
                }
                if (row.limit != null) {
                    val st = BudgetStatus(row.limit, row.spent)
                    Spacer(Modifier.height(6.dp))
                    BudgetBar(st, color = Color(row.category.color), height = 8)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (st.over) stringResource(R.string.budget_over_by, Money.format(-st.left))
                        else stringResource(R.string.budget_left_of, Money.format(st.left), Money.format(st.limit)),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (st.over) mc.expense else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(stringResource(R.string.budget_no_limit), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
