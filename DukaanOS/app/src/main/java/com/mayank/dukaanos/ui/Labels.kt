package com.mayank.dukaanos.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mayank.dukaanos.R
import com.mayank.dukaanos.domain.ExpenseKind
import com.mayank.dukaanos.domain.PayMode
import com.mayank.dukaanos.domain.QtyUnit

@StringRes fun QtyUnit.labelRes(): Int = when (this) {
    QtyUnit.PCS -> R.string.unit_pcs; QtyUnit.KG -> R.string.unit_kg; QtyUnit.GRAM -> R.string.unit_g; QtyUnit.LITRE -> R.string.unit_l
    QtyUnit.ML -> R.string.unit_ml; QtyUnit.PACK -> R.string.unit_pack; QtyUnit.BOX -> R.string.unit_box; QtyUnit.DOZEN -> R.string.unit_dozen
    QtyUnit.METRE -> R.string.unit_m; QtyUnit.PAIR -> R.string.unit_pair
}

@Composable fun unitLabel(u: QtyUnit): String = stringResource(u.labelRes())
fun Context.unitLabel(u: QtyUnit): String = getString(u.labelRes())

@StringRes fun PayMode.labelRes(): Int = when (this) {
    PayMode.CASH -> R.string.pay_cash; PayMode.UPI -> R.string.pay_upi; PayMode.CARD -> R.string.pay_card; PayMode.CREDIT -> R.string.pay_credit
}

@StringRes fun ExpenseKind.labelRes(): Int = when (this) {
    ExpenseKind.RENT -> R.string.ex_rent; ExpenseKind.SALARY -> R.string.ex_salary; ExpenseKind.ELECTRICITY -> R.string.ex_electricity
    ExpenseKind.TRANSPORT -> R.string.ex_transport; ExpenseKind.PACKING -> R.string.ex_packing; ExpenseKind.REPAIR -> R.string.ex_repair
    ExpenseKind.OTHER -> R.string.ex_other
}
