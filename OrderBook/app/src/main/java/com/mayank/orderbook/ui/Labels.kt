package com.mayank.orderbook.ui

import androidx.annotation.StringRes
import com.mayank.orderbook.R
import com.mayank.orderbook.domain.PayMode
import com.mayank.orderbook.domain.Status

@StringRes fun Status.labelRes(): Int = when (this) {
    Status.NEW -> R.string.st_new; Status.MAKING -> R.string.st_making; Status.READY -> R.string.st_ready
    Status.DELIVERED -> R.string.st_delivered; Status.CANCELLED -> R.string.st_cancelled
}

@StringRes fun PayMode.labelRes(): Int = when (this) { PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.OTHER -> R.string.pay_other }
