package com.mayank.followup.ui

import androidx.annotation.StringRes
import com.mayank.followup.R
import com.mayank.followup.domain.Stage
import com.mayank.followup.domain.TouchKind

@StringRes fun Stage.labelRes(): Int = when (this) {
    Stage.NEW -> R.string.stage_new; Stage.TALKING -> R.string.stage_talking; Stage.INTERESTED -> R.string.stage_interested
    Stage.WON -> R.string.stage_won; Stage.LOST -> R.string.stage_lost
}

@StringRes fun TouchKind.labelRes(): Int = when (this) {
    TouchKind.WHATSAPP -> R.string.tk_whatsapp; TouchKind.CALL -> R.string.tk_call
    TouchKind.MEETING -> R.string.tk_meeting; TouchKind.NOTE -> R.string.tk_note
}
