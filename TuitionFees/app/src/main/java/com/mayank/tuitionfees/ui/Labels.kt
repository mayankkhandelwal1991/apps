package com.mayank.tuitionfees.ui

import androidx.annotation.StringRes
import com.mayank.tuitionfees.R
import com.mayank.tuitionfees.domain.PayMode

@StringRes fun PayMode.labelRes(): Int = when (this) { PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.OTHER -> R.string.pay_other }
