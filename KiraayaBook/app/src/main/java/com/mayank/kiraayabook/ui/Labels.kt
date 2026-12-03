package com.mayank.kiraayabook.ui

import androidx.annotation.StringRes
import com.mayank.kiraayabook.R
import com.mayank.kiraayabook.domain.ChargeKind
import com.mayank.kiraayabook.domain.PayMode

@StringRes fun ChargeKind.labelRes(): Int = when (this) {
    ChargeKind.RENT -> R.string.ck_rent; ChargeKind.ELECTRICITY -> R.string.ck_electricity; ChargeKind.WATER -> R.string.ck_water
    ChargeKind.MAINTENANCE -> R.string.ck_maintenance; ChargeKind.REPAIR -> R.string.ck_repair; ChargeKind.LATE_FEE -> R.string.ck_late_fee
    ChargeKind.OTHER -> R.string.ck_other
}

@StringRes fun PayMode.labelRes(): Int = when (this) {
    PayMode.CASH -> R.string.pm_cash; PayMode.UPI -> R.string.pm_upi; PayMode.BANK -> R.string.pm_bank; PayMode.CHEQUE -> R.string.pm_cheque
}
