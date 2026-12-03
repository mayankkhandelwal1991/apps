package com.mayank.kiraayabook.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

/** Opens the system share sheet with plain text (WhatsApp, SMS, …). Needs no permission. */
fun shareText(ctx: Context, text: String, title: String? = null) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    try { ctx.startActivity(Intent.createChooser(send, title)) } catch (_: ActivityNotFoundException) { }
}

/** Opens the dialer with [phone] filled in (the user presses call). Needs no permission. */
fun dial(ctx: Context, phone: String) {
    try { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone)))) } catch (_: ActivityNotFoundException) { }
}
