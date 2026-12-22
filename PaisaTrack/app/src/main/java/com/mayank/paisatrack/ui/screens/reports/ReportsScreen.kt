package com.mayank.paisatrack.ui.screens.reports

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayank.paisatrack.R
import com.mayank.paisatrack.domain.CategoryShare
import com.mayank.paisatrack.domain.Money
import com.mayank.paisatrack.domain.MonthSummary
import com.mayank.paisatrack.ui.ReportsViewModel
import com.mayank.paisatrack.ui.components.AmountText
import com.mayank.paisatrack.ui.components.CardBox
import com.mayank.paisatrack.ui.components.CategoryBadge
import com.mayank.paisatrack.ui.components.EmptyState
import com.mayank.paisatrack.ui.components.MonthSwitcher
import com.mayank.paisatrack.ui.components.SectionTitle
import com.mayank.paisatrack.ui.components.ShareBar
import com.mayank.paisatrack.ui.components.TabScaffold
import com.mayank.paisatrack.ui.components.label
import com.mayank.paisatrack.ui.components.labelRes
import com.mayank.paisatrack.ui.components.memberLabel
import com.mayank.paisatrack.ui.theme.LocalMoneyColors
import com.mayank.paisatrack.util.Dates
import kotlin.math.roundToInt

@Composable
fun ReportsScreen(vm: ReportsViewModel, outer: PaddingValues) {
    val s by vm.state.collectAsStateWithLifecycle()
    val mc = LocalMoneyColors.current
    TabScaffold(stringResource(R.string.tab_reports), outer) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().testTag("reports"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding(), bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { MonthSwitcher(s.month, Dates.month(s.month), vm::setMonth, !s.isCurrentMonth) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Stat(stringResource(R.string.reports_spent), s.summary.expense, mc.expense, Modifier.weight(1f))
                    Stat(stringResource(R.string.home_income), s.summary.income, mc.income, Modifier.weight(1f))
                    Stat(stringResource(R.string.home_balance), s.summary.balance, if (s.summary.balance < 0) mc.expense else MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                }
            }
            item { SectionTitle(stringResource(R.string.reports_six_months)) }
            item { CardBox(Modifier.testTag("reports_trend")) { TrendChart(s.trend) } }
            item { SectionTitle(stringResource(R.string.reports_expense_by_category)) }
            if (s.expenseShares.isEmpty()) {
                item { EmptyState("📊", stringResource(R.string.reports_empty_title), stringResource(R.string.reports_empty_body)) }
            } else item { CardBox { Shares(s.expenseShares) } }
            if (s.incomeShares.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.reports_income_by_category)) }
                item { CardBox { Shares(s.incomeShares) } }
            }
            if (s.modeTotals.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.reports_by_mode)) }
                item {
                    CardBox {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            s.modeTotals.forEach { (m, v) -> LineItem(stringResource(m.labelRes()), v) }
                        }
                    }
                }
            }
            if (s.byMember.size > 1 || s.byMember.any { it.first.isNotEmpty() }) {
                item { SectionTitle(stringResource(R.string.reports_by_member)) }
                item {
                    CardBox {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            s.byMember.forEach { (m, v) -> LineItem(memberLabel(m), v) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: Long, color: Color, modifier: Modifier) {
    CardBox(modifier) {
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            AmountText(value, MaterialTheme.typography.titleSmall, color)
        }
    }
}

@Composable
private fun LineItem(label: String, value: Long) {
    Row { Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f)); AmountText(value, MaterialTheme.typography.bodyMedium) }
}

@Composable
private fun Shares(list: List<CategoryShare>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        list.forEach { sh ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(sh.category, 36)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row {
                        Text(sh.category.label(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("${(sh.fraction * 100).roundToInt()}%  ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        AmountText(sh.amount, MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    ShareBar(sh.fraction, Color(sh.category.color), height = 6)
                }
            }
        }
    }
}

/** Grouped bars: expense (red) and income (green) for each of the last six months. */
@Composable
private fun TrendChart(trend: List<MonthSummary>) {
    val mc = LocalMoneyColors.current
    val max = (trend.maxOfOrNull { maxOf(it.expense, it.income) } ?: 0L).coerceAtLeast(1L)
    val desc = trend.joinToString("; ") { "${Dates.shortMonth(it.month)}: −${Money.format(it.expense)} +${Money.format(it.income)}" }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Legend(mc.expense, stringResource(R.string.filter_expense)); Spacer(Modifier.width(16.dp)); Legend(mc.income, stringResource(R.string.filter_income))
        }
        Spacer(Modifier.height(12.dp))
        Canvas(Modifier.fillMaxWidth().height(150.dp).semantics { contentDescription = desc }) {
            val n = trend.size.coerceAtLeast(1)
            val slot = size.width / n
            val barW = slot * 0.28f
            trend.forEachIndexed { i, m ->
                val x0 = i * slot + slot / 2 - barW - 2f
                listOf(m.expense to mc.expense, m.income to mc.income).forEachIndexed { j, (v, c) ->
                    val h = (v.toFloat() / max) * size.height
                    if (v > 0) drawRoundRect(c, Offset(x0 + j * (barW + 4f), size.height - h), Size(barW, h), CornerRadius(6f, 6f))
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            trend.forEach { Text(Dates.shortMonth(it.month), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun Legend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(10.dp)) { drawCircle(color) }
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
