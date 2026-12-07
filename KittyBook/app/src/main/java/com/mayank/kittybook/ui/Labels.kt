package com.mayank.kittybook.ui

import androidx.annotation.StringRes
import com.mayank.kittybook.R
import com.mayank.kittybook.domain.PayMode

@StringRes fun PayMode.labelRes(): Int = when (this) { PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.OTHER -> R.string.pay_other }
