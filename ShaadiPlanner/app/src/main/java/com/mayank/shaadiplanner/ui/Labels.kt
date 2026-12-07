package com.mayank.shaadiplanner.ui

import androidx.annotation.StringRes
import com.mayank.shaadiplanner.R
import com.mayank.shaadiplanner.domain.Rsvp
import com.mayank.shaadiplanner.domain.Side
import com.mayank.shaadiplanner.domain.VendorCat

@StringRes fun Side.labelRes(): Int = when (this) { Side.BRIDE -> R.string.side_bride; Side.GROOM -> R.string.side_groom; Side.BOTH -> R.string.side_both }

@StringRes fun Rsvp.labelRes(): Int = when (this) { Rsvp.PENDING -> R.string.rsvp_pending; Rsvp.YES -> R.string.rsvp_yes; Rsvp.MAYBE -> R.string.rsvp_maybe; Rsvp.NO -> R.string.rsvp_no }

@StringRes fun VendorCat.labelRes(): Int = when (this) {
    VendorCat.VENUE -> R.string.vc_venue; VendorCat.CATERING -> R.string.vc_catering; VendorCat.DECOR -> R.string.vc_decor; VendorCat.PHOTO -> R.string.vc_photo
    VendorCat.MUSIC -> R.string.vc_music; VendorCat.MAKEUP -> R.string.vc_makeup; VendorCat.CLOTHES -> R.string.vc_clothes; VendorCat.JEWELLERY -> R.string.vc_jewellery
    VendorCat.INVITES -> R.string.vc_invites; VendorCat.TRANSPORT -> R.string.vc_transport; VendorCat.PANDIT -> R.string.vc_pandit; VendorCat.GIFTS -> R.string.vc_gifts
    VendorCat.OTHER -> R.string.vc_other
}
