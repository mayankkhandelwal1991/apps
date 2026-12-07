package com.mayank.societybook.ui

import androidx.annotation.StringRes
import com.mayank.societybook.R
import com.mayank.societybook.domain.Category
import com.mayank.societybook.domain.PayMode

@StringRes fun PayMode.labelRes(): Int = when (this) {
    PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.CHEQUE -> R.string.pay_cheque; PayMode.BANK -> R.string.pay_bank
}

@StringRes fun Category.labelRes(): Int = when (this) {
    Category.SECURITY -> R.string.cat_security; Category.CLEANING -> R.string.cat_cleaning; Category.ELECTRICITY -> R.string.cat_electricity
    Category.WATER -> R.string.cat_water; Category.LIFT -> R.string.cat_lift; Category.REPAIRS -> R.string.cat_repairs; Category.GARDEN -> R.string.cat_garden
    Category.SALARY -> R.string.cat_salary; Category.EVENTS -> R.string.cat_events; Category.OTHER -> R.string.cat_other
}
