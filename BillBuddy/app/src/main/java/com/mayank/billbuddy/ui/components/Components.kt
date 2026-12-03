package com.mayank.billbuddy.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mayank.billbuddy.R
import com.mayank.billbuddy.domain.Bill
import com.mayank.billbuddy.domain.BillKind
import com.mayank.billbuddy.domain.DueStatus
import com.mayank.billbuddy.domain.Money
import com.mayank.billbuddy.domain.Repeat
import com.mayank.billbuddy.domain.Schedule
import com.mayank.billbuddy.ui.theme.AmountStyle
import com.mayank.billbuddy.ui.theme.LocalMoneyColors
import androidx.compose.ui.res.pluralStringResource
import java.time.LocalDate
import java.time.YearMonth

@StringRes
fun BillKind.labelRes(): Int = when (this) {
    BillKind.ELECTRICITY -> R.string.kind_electricity
    BillKind.MOBILE -> R.string.kind_mobile
    BillKind.BROADBAND -> R.string.kind_broadband
    BillKind.DTH -> R.string.kind_dth
    BillKind.GAS -> R.string.kind_gas
    BillKind.WATER -> R.string.kind_water
    BillKind.CREDIT_CARD -> R.string.kind_credit_card
    BillKind.LOAN_EMI -> R.string.kind_loan_emi
    BillKind.INSURANCE -> R.string.kind_insurance
    BillKind.RENT -> R.string.kind_rent
    BillKind.SUBSCRIPTION -> R.string.kind_subscription
    BillKind.FEES -> R.string.kind_fees
    BillKind.MAINTENANCE -> R.string.kind_maintenance
    BillKind.INVESTMENT -> R.string.kind_investment
    BillKind.OTHER -> R.string.kind_other
}

@StringRes
fun Repeat.labelRes(): Int = when (this) {
    Repeat.ONCE -> R.string.repeat_once
    Repeat.MONTHLY -> R.string.repeat_monthly
    Repeat.BIMONTHLY -> R.string.repeat_bimonthly
    Repeat.QUARTERLY -> R.string.repeat_quarterly
    Repeat.HALF_YEARLY -> R.string.repeat_half_yearly
    Repeat.YEARLY -> R.string.repeat_yearly
}

/** "Due today", "Due in 3 days", "Overdue by 2 days", "Paid off". */
@Composable
fun dueText(bill: Bill, today: LocalDate): String {
    if (!bill.active) return stringResource(R.string.status_done)
    val d = Schedule.daysUntil(bill, today).toInt()
    return when {
        d < 0 -> pluralStringResource(R.plurals.overdue_days, -d, -d)
        d == 0 -> stringResource(R.string.due_today)
        d == 1 -> stringResource(R.string.due_tomorrow)
        else -> pluralStringResource(R.plurals.due_in_days, d, d)
    }
}

@Composable
fun statusColor(status: DueStatus): Color {
    val mc = LocalMoneyColors.current
    return when (status) {
        DueStatus.OVERDUE -> mc.expense
        DueStatus.TODAY, DueStatus.SOON -> mc.warning
        DueStatus.LATER -> MaterialTheme.colorScheme.onSurfaceVariant
        DueStatus.DONE -> mc.income
    }
}

@Composable
fun AmountText(paise: Long, style: TextStyle, color: Color = Color.Unspecified, modifier: Modifier = Modifier) {
    Text(Money.format(paise), style = style.merge(AmountStyle), color = color, modifier = modifier, maxLines = 1)
}

/** Big gradient card for the headline figures. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val mc = LocalMoneyColors.current
    Box(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(mc.heroStart, mc.heroEnd))).padding(20.dp)
    ) { content() }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

@Composable
fun CardBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp, shadowElevation = 1.dp) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun KindBadge(kind: BillKind, size: Int = 42) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(Color(kind.color).copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) { Text(kind.emoji, style = MaterialTheme.typography.titleMedium) }
}

@Composable
fun ShareBar(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Int = 8, track: Color = MaterialTheme.colorScheme.surfaceVariant) {
    Box(modifier.fillMaxWidth().height(height.dp).clip(RoundedCornerShape(50)).background(track)) {
        if (fraction > 0f) Box(Modifier.fillMaxWidth(fraction.coerceIn(0.02f, 1f)).fillMaxHeight().clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
fun MonthSwitcher(month: YearMonth, label: String, onChange: (YearMonth) -> Unit, canGoNext: Boolean, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onChange(month.minusMonths(1)) }, modifier = Modifier.testTag("month_prev")) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.month_previous))
        }
        Text(label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f).testTag("month_label"))
        IconButton(onClick = { onChange(month.plusMonths(1)) }, enabled = canGoNext, modifier = Modifier.testTag("month_next")) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.month_next))
        }
    }
}

@Composable
fun EmptyState(emoji: String, title: String, body: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (action != null) { Spacer(Modifier.height(16.dp)); action() }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, container: Color? = null) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = MaterialTheme.shapes.medium,
        colors = if (container != null) ButtonDefaults.buttonColors(containerColor = container, contentColor = Color.White) else ButtonDefaults.buttonColors(),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/**
 * Screen frame for the bottom-bar tabs: own top bar, content padded above the shared bottom bar
 * ([outer] comes from the outer Scaffold) without adding the system inset twice.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun TabScaffold(
    title: String,
    outer: androidx.compose.foundation.layout.PaddingValues,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    fab: @Composable () -> Unit = {},
    snackbar: @Composable () -> Unit = {},
    content: @Composable (androidx.compose.foundation.layout.PaddingValues) -> Unit,
) {
    androidx.compose.material3.Scaffold(
        topBar = { androidx.compose.material3.TopAppBar(title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }, actions = actions) },
        floatingActionButton = fab,
        snackbarHost = snackbar,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        modifier = Modifier.padding(bottom = outer.calculateBottomPadding()),
    ) { inner -> content(inner) }
}
