package com.mayank.petcare.ui

import androidx.annotation.StringRes
import com.mayank.petcare.R
import com.mayank.petcare.domain.Kind
import com.mayank.petcare.domain.Sex
import com.mayank.petcare.domain.Species

@StringRes fun Species.labelRes(): Int = when (this) {
    Species.DOG -> R.string.sp_dog; Species.CAT -> R.string.sp_cat; Species.BIRD -> R.string.sp_bird; Species.FISH -> R.string.sp_fish
    Species.RABBIT -> R.string.sp_rabbit; Species.COW -> R.string.sp_cow; Species.OTHER -> R.string.sp_other
}

@StringRes fun Sex.labelRes(): Int = when (this) { Sex.MALE -> R.string.sex_male; Sex.FEMALE -> R.string.sex_female; Sex.UNKNOWN -> R.string.sex_unknown }

@StringRes fun Kind.labelRes(): Int = when (this) {
    Kind.VACCINE -> R.string.kind_vaccine; Kind.DEWORM -> R.string.kind_deworm; Kind.TICK -> R.string.kind_tick; Kind.VET -> R.string.kind_vet
    Kind.MEDICINE -> R.string.kind_medicine; Kind.GROOMING -> R.string.kind_grooming; Kind.FOOD -> R.string.kind_food; Kind.OTHER -> R.string.kind_other
}
