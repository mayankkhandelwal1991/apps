package com.mayank.doodhhisaab.ui

import androidx.annotation.StringRes
import com.mayank.doodhhisaab.R
import com.mayank.doodhhisaab.domain.Kind
import com.mayank.doodhhisaab.domain.Measure
import com.mayank.doodhhisaab.domain.Mode

@StringRes fun Kind.labelRes(): Int = when (this) {
    Kind.MILK -> R.string.kind_milk; Kind.CURD -> R.string.kind_curd; Kind.NEWSPAPER -> R.string.kind_paper; Kind.WATER -> R.string.kind_water
    Kind.BREAD -> R.string.kind_bread; Kind.MAID -> R.string.kind_maid; Kind.COOK -> R.string.kind_cook; Kind.OTHER -> R.string.kind_other
}

/** Short unit label shown after a quantity: "1.5 L", "2 packets". */
@StringRes fun Measure.labelRes(): Int = when (this) {
    Measure.LITRE -> R.string.unit_litre; Measure.KG -> R.string.unit_kg; Measure.PACKET -> R.string.unit_packet; Measure.PIECE -> R.string.unit_piece
    Measure.CAN -> R.string.unit_can; Measure.COPY -> R.string.unit_copy; Measure.VISIT -> R.string.unit_visit
}

@StringRes fun Mode.labelRes(): Int = when (this) { Mode.PER_UNIT -> R.string.mode_unit; Mode.MONTHLY -> R.string.mode_month }
