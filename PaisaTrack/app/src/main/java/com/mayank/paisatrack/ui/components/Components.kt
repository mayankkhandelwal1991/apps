package com.mayank.paisatrack.ui.components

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
import com.mayank.paisatrack.R
import com.mayank.paisatrack.domain.BudgetStatus
import com.mayank.paisatrack.domain.Category
import com.mayank.paisatrack.domain.Money
import com.mayank.paisatrack.domain.PayMode
import com.mayank.paisatrack.domain.Txn
import com.mayank.paisatrack.domain.TxnType
import com.mayank.paisatrack.ui.theme.AmountStyle
import com.mayank.paisatrack.ui.theme.LocalMoneyColors
import java.time.YearMonth

@StringRes
/** The category's name: the user's own text for their categories, else the translated label. */
@Composable
fun Category.label(): String = customName ?: stringResource(labelRes())

/** Same as [label] outside composition. */
fun Category.label(ctx: android.content.Context): String = customName ?: ctx.getString(labelRes())

fun Category.labelRes(): Int = when (this) {
    Category.FOOD -> R.string.cat_food
    Category.GROCERY -> R.string.cat_grocery
    Category.TRANSPORT -> R.string.cat_transport
    Category.BILLS -> R.string.cat_bills
    Category.RENT -> R.string.cat_rent
    Category.SHOPPING -> R.string.cat_shopping
    Category.HEALTH -> R.string.cat_health
    Category.EDUCATION -> R.string.cat_education
    Category.EMI -> R.string.cat_emi
    Category.FUN -> R.string.cat_fun
    Category.FAMILY -> R.string.cat_family
    Category.OTHER_EXPENSE -> R.string.cat_other_expense
    Category.SALARY -> R.string.cat_salary
    Category.BUSINESS -> R.string.cat_business
    Category.INTEREST -> R.string.cat_interest
    Category.GIFT_IN -> R.string.cat_gift_in
    Category.OTHER_INCOME -> R.string.cat_other_income
    else -> if (type == TxnType.INCOME) R.string.cat_other_income else R.string.cat_other_expense
}

@StringRes
fun PayMode.labelRes(): Int = when (this) {
    PayMode.CASH -> R.string.mode_cash
    PayMode.UPI -> R.string.mode_upi
    PayMode.CARD -> R.string.mode_card
    PayMode.BANK -> R.string.mode_bank
}

@Composable
fun memberLabel(member: String): String = member.ifEmpty { stringResource(R.string.member_me) }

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
fun CategoryBadge(category: Category, size: Int = 40) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(Color(category.color).copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) { Text(category.emoji, style = MaterialTheme.typography.titleMedium) }
}

/** Thin rounded progress bar; turns warning-orange at 80% and red when over. */
@Composable
fun BudgetBar(status: BudgetStatus, modifier: Modifier = Modifier, height: Int = 10, color: Color? = null) {
    val mc = LocalMoneyColors.current
    val fill = when {
        status.over -> mc.expense
        status.warning -> mc.warning
        else -> color ?: MaterialTheme.colorScheme.primary
    }
    ShareBar(status.fraction.coerceAtMost(1f), fill, modifier, height)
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

/** One entry: category badge, label + note, amount (red out / green in). */
@Composable
fun TxnRow(txn: Txn, subtitle: String, onClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    val mc = LocalMoneyColors.current
    val isExpense = txn.type == TxnType.EXPENSE
    Row(
        modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(txn.category)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                txn.note.ifBlank { txn.category.label() },
                style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            (if (isExpense) "−" else "+") + Money.format(txn.amountPaise),
            style = MaterialTheme.typography.titleMedium.merge(AmountStyle),
            color = if (isExpense) mc.expense else mc.income,
        )
    }
}

/** "Food · UPI · Priya" style subtitle. */
@Composable
fun txnSubtitle(txn: Txn, showMember: Boolean, extra: String? = null): String = buildList {
    if (txn.note.isNotBlank()) add(txn.category.label())
    add(stringResource(txn.mode.labelRes()))
    if (showMember) add(memberLabel(txn.member))
    if (extra != null) add(extra)
}.joinToString(" · ")

@Composable
fun SegmentedTwo(
    leftLabel: String, rightLabel: String, leftSelected: Boolean,
    onLeft: () -> Unit, onRight: () -> Unit,
    leftColor: Color, rightColor: Color, modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        @Composable
        fun seg(label: String, selected: Boolean, color: Color, tag: String, onClick: () -> Unit) {
            Surface(
                onClick = onClick, modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag(tag),
                shape = MaterialTheme.shapes.small,
                color = if (selected) color else Color.Transparent,
                contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) { Text(label, style = MaterialTheme.typography.labelLarge) }
            }
        }
        seg(leftLabel, leftSelected, leftColor, "seg_left", onLeft)
        seg(rightLabel, !leftSelected, rightColor, "seg_right", onRight)
    }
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
        topBar = { com.mayank.appkit.KitTopBar(com.mayank.paisatrack.ui.theme.LOOK, title, "PaisaTrack", "💰", actions) },
        floatingActionButton = fab,
        snackbarHost = snackbar,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        modifier = Modifier.padding(bottom = outer.calculateBottomPadding()),
    ) { inner -> content(inner) }
}
