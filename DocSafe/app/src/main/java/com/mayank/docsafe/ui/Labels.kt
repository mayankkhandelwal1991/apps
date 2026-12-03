package com.mayank.docsafe.ui

import androidx.annotation.StringRes
import com.mayank.docsafe.R
import com.mayank.docsafe.domain.Category

@StringRes fun Category.labelRes(): Int = when (this) {
    Category.ID -> R.string.cat_id; Category.PASSPORT -> R.string.cat_passport; Category.LICENCE -> R.string.cat_licence
    Category.VEHICLE -> R.string.cat_vehicle; Category.INSURANCE -> R.string.cat_insurance; Category.PROPERTY -> R.string.cat_property
    Category.BUSINESS -> R.string.cat_business; Category.EDUCATION -> R.string.cat_education; Category.WARRANTY -> R.string.cat_warranty
    Category.MEDICAL -> R.string.cat_medical; Category.OTHER -> R.string.cat_other
}

@StringRes fun Category.examplesRes(): Int = when (this) {
    Category.ID -> R.string.catx_id; Category.PASSPORT -> R.string.catx_passport; Category.LICENCE -> R.string.catx_licence
    Category.VEHICLE -> R.string.catx_vehicle; Category.INSURANCE -> R.string.catx_insurance; Category.PROPERTY -> R.string.catx_property
    Category.BUSINESS -> R.string.catx_business; Category.EDUCATION -> R.string.catx_education; Category.WARRANTY -> R.string.catx_warranty
    Category.MEDICAL -> R.string.catx_medical; Category.OTHER -> R.string.catx_other
}
