package com.mayank.shaadiplanner.ui.components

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

/**
 * Opens a WhatsApp chat with [internationalNumber] (digits with country code) and [text] typed in.
 * Uses the public wa.me link, handled by WhatsApp or WhatsApp Business; the user presses send.
 * Returns false when nothing can open it.
 */
fun openWhatsApp(ctx: Context, internationalNumber: String, text: String): Boolean = try {
    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$internationalNumber?text=" + Uri.encode(text))))
    true
} catch (_: ActivityNotFoundException) { false }

/** Opens the SMS app with [text] for [phone]. */
fun sms(ctx: Context, phone: String, text: String) {
    try { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(phone))).putExtra("sms_body", text)) } catch (_: ActivityNotFoundException) { }
}
