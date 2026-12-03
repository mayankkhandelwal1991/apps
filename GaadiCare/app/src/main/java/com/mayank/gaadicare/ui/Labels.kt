package com.mayank.gaadicare.ui

import androidx.annotation.StringRes
import com.mayank.gaadicare.R
import com.mayank.gaadicare.domain.LogKind
import com.mayank.gaadicare.domain.RenewalKind
import com.mayank.gaadicare.domain.VehicleType

@StringRes fun VehicleType.labelRes(): Int = when (this) {
    VehicleType.CAR -> R.string.vt_car; VehicleType.BIKE -> R.string.vt_bike; VehicleType.SCOOTER -> R.string.vt_scooter
    VehicleType.AUTO -> R.string.vt_auto; VehicleType.TRUCK -> R.string.vt_truck; VehicleType.EV -> R.string.vt_ev
    VehicleType.OTHER -> R.string.vt_other
}

@StringRes fun RenewalKind.labelRes(): Int = when (this) {
    RenewalKind.INSURANCE -> R.string.rk_insurance; RenewalKind.PUC -> R.string.rk_puc; RenewalKind.SERVICE -> R.string.rk_service
    RenewalKind.ROAD_TAX -> R.string.rk_road_tax; RenewalKind.FITNESS -> R.string.rk_fitness; RenewalKind.PERMIT -> R.string.rk_permit
    RenewalKind.BATTERY -> R.string.rk_battery; RenewalKind.TYRES -> R.string.rk_tyres; RenewalKind.LICENCE -> R.string.rk_licence
    RenewalKind.OTHER -> R.string.rk_other
}

@StringRes fun LogKind.labelRes(): Int = when (this) {
    LogKind.FUEL -> R.string.lk_fuel; LogKind.SERVICE -> R.string.lk_service; LogKind.REPAIR -> R.string.lk_repair
    LogKind.INSURANCE -> R.string.lk_insurance; LogKind.PUC -> R.string.lk_puc; LogKind.TAX -> R.string.lk_tax
    LogKind.PARTS -> R.string.lk_parts; LogKind.WASH -> R.string.lk_wash; LogKind.PARKING -> R.string.lk_parking
    LogKind.FINE -> R.string.lk_fine; LogKind.OTHER -> R.string.lk_other
}

/** The expense type recorded when a renewal is paid. */
fun RenewalKind.logKind(): LogKind = when (this) {
    RenewalKind.INSURANCE -> LogKind.INSURANCE; RenewalKind.PUC -> LogKind.PUC; RenewalKind.SERVICE -> LogKind.SERVICE
    RenewalKind.ROAD_TAX -> LogKind.TAX; RenewalKind.BATTERY, RenewalKind.TYRES -> LogKind.PARTS
    else -> LogKind.OTHER
}
