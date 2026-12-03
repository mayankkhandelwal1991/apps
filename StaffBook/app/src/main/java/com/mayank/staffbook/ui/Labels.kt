package com.mayank.staffbook.ui

import androidx.annotation.StringRes
import com.mayank.staffbook.R
import com.mayank.staffbook.domain.EntryKind
import com.mayank.staffbook.domain.Mark
import com.mayank.staffbook.domain.PayType

@StringRes fun Mark.labelRes(): Int = when (this) {
    Mark.PRESENT -> R.string.mark_present; Mark.HALF -> R.string.mark_half; Mark.ABSENT -> R.string.mark_absent
    Mark.LEAVE -> R.string.mark_leave; Mark.UNPAID_LEAVE -> R.string.mark_unpaid
}

@StringRes fun EntryKind.labelRes(): Int = when (this) {
    EntryKind.SALARY -> R.string.ek_salary; EntryKind.ADVANCE -> R.string.ek_advance; EntryKind.BONUS -> R.string.ek_bonus
    EntryKind.OVERTIME -> R.string.ek_overtime; EntryKind.DEDUCTION -> R.string.ek_deduction
}

@StringRes fun PayType.labelRes(): Int = when (this) { PayType.MONTHLY -> R.string.pay_monthly; PayType.DAILY -> R.string.pay_daily }
@StringRes fun PayType.rateRes(): Int = when (this) { PayType.MONTHLY -> R.string.rate_monthly; PayType.DAILY -> R.string.rate_daily }
