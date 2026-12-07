package com.mayank.salonbook.ui

import androidx.annotation.StringRes
import com.mayank.salonbook.R
import com.mayank.salonbook.domain.PayMode
import com.mayank.salonbook.domain.VisitStatus

@StringRes fun PayMode.labelRes(): Int = when (this) { PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.CARD -> R.string.pay_card }

@StringRes fun VisitStatus.labelRes(): Int = when (this) {
    VisitStatus.BOOKED -> R.string.status_booked; VisitStatus.DONE -> R.string.status_done
    VisitStatus.CANCELLED -> R.string.status_cancelled; VisitStatus.NO_SHOW -> R.string.status_noshow
}

fun VisitStatus.emoji(): String = when (this) { VisitStatus.BOOKED -> "📅"; VisitStatus.DONE -> "✅"; VisitStatus.CANCELLED -> "✖️"; VisitStatus.NO_SHOW -> "🚫" }
fun VisitStatus.color(): Long = when (this) { VisitStatus.BOOKED -> 0xFF8E24AA; VisitStatus.DONE -> 0xFF2E7D32; else -> 0xFF78909C }
