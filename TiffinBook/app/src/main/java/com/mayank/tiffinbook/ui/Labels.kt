package com.mayank.tiffinbook.ui

import androidx.annotation.StringRes
import com.mayank.tiffinbook.R
import com.mayank.tiffinbook.domain.Meal
import com.mayank.tiffinbook.domain.PayMode
import com.mayank.tiffinbook.domain.Plan

@StringRes fun Meal.labelRes(): Int = when (this) { Meal.BREAKFAST -> R.string.meal_breakfast; Meal.LUNCH -> R.string.meal_lunch; Meal.DINNER -> R.string.meal_dinner }
@StringRes fun Plan.labelRes(): Int = when (this) { Plan.PER_TIFFIN -> R.string.plan_tiffin; Plan.MONTHLY -> R.string.plan_month }
@StringRes fun PayMode.labelRes(): Int = when (this) { PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.OTHER -> R.string.pay_other }
