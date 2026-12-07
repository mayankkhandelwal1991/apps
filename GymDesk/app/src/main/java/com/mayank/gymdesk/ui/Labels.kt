package com.mayank.gymdesk.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.mayank.gymdesk.R
import com.mayank.gymdesk.domain.PayMode
import com.mayank.gymdesk.domain.Plan

@StringRes fun PayMode.labelRes(): Int = when (this) { PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.OTHER -> R.string.pay_other }

/** "1 month", "3 months", "15 days". */
@Composable
fun Plan.lengthText(): String = if (months > 0) pluralStringResource(R.plurals.months_n, months, months) else pluralStringResource(R.plurals.days_n, days, days)

/** "Ends today", "Ends in 3 days", "Ended 2 days ago". */
@Composable
fun endsText(daysLeft: Int): String = when {
    daysLeft < 0 -> pluralStringResource(R.plurals.ended_days_ago, -daysLeft, -daysLeft)
    daysLeft == 0 -> stringResource(R.string.ends_today)
    else -> pluralStringResource(R.plurals.ends_in_days, daysLeft, daysLeft)
}
