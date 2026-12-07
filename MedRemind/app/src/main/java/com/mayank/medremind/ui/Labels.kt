package com.mayank.medremind.ui

import android.content.Context
import androidx.annotation.StringRes
import com.mayank.medremind.R
import com.mayank.medremind.domain.Food
import com.mayank.medremind.domain.Form
import com.mayank.medremind.domain.Medicine
import com.mayank.medremind.domain.Person
import com.mayank.medremind.domain.Qty

@StringRes fun Form.labelRes(): Int = when (this) {
    Form.TABLET -> R.string.form_tablet; Form.CAPSULE -> R.string.form_capsule; Form.SYRUP -> R.string.form_syrup; Form.DROPS -> R.string.form_drops
    Form.INJECTION -> R.string.form_injection; Form.INHALER -> R.string.form_inhaler; Form.CREAM -> R.string.form_cream; Form.OTHER -> R.string.form_other
}

@StringRes fun Food.labelRes(): Int = when (this) {
    Food.ANY -> R.string.food_any; Food.BEFORE -> R.string.food_before; Food.AFTER -> R.string.food_after; Food.WITH -> R.string.food_with; Food.EMPTY -> R.string.food_empty
}

/** "1 tablet", "5 ml", "2 drops" … for [milli] thousandths of the form's unit. */
fun qtyText(ctx: Context, form: Form, milli: Long): String {
    val n = Qty.format(milli)
    val q = if (milli == 1000L) 1 else 2
    val r = ctx.resources
    return when (form) {
        Form.TABLET -> r.getQuantityString(R.plurals.unit_tablet, q, n)
        Form.CAPSULE -> r.getQuantityString(R.plurals.unit_capsule, q, n)
        Form.SYRUP -> ctx.getString(R.string.unit_ml, n)
        Form.DROPS -> r.getQuantityString(R.plurals.unit_drop, q, n)
        Form.INHALER -> r.getQuantityString(R.plurals.unit_puff, q, n)
        else -> r.getQuantityString(R.plurals.unit_dose, q, n)
    }
}

/** "1 tablet · after food" */
fun doseText(ctx: Context, m: Medicine): String =
    qtyText(ctx, m.form, m.dose) + if (m.food != Food.ANY) " · " + ctx.getString(m.food.labelRes()) else ""

/** "👴 Papa: Metformin 500 · 1 tablet · after food" */
fun doseLine(ctx: Context, m: Medicine, p: Person?): String = (p?.let { "${it.emoji} ${it.name}: " } ?: "") + m.name + " · " + doseText(ctx, m)
