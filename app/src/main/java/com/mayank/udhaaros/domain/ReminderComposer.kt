package com.mayank.udhaaros.domain

import java.net.URLEncoder

/**
 * Builds a polite payment reminder. The shopkeeper always reviews and sends it
 * manually; nothing is sent automatically and sending changes no balances.
 */
object ReminderComposer {
    enum class Lang { EN, HI }

    fun compose(lang: Lang, customerName: String, shopName: String, balancePaise: Long): String {
        val amount = Money.format(balancePaise)
        val name = customerName.trim().ifEmpty { if (lang == Lang.HI) "ग्राहक" else "Customer" }
        val shop = shopName.trim()
        return when (lang) {
            Lang.EN -> buildString {
                append("Namaste $name ji,\n\n")
                append("This is a gentle reminder from $shop. ")
                append("Your pending balance is $amount.\n\n")
                append("Kindly clear it at your convenience. ")
                append("If you have already paid, please ignore this message.\n\n")
                append("Thank you!\n— $shop")
            }
            Lang.HI -> buildString {
                append("नमस्ते $name जी,\n\n")
                append("$shop की ओर से एक विनम्र अनुस्मारक। ")
                append("आपका बकाया $amount है।\n\n")
                append("कृपया अपनी सुविधा अनुसार भुगतान करें। ")
                append("यदि आप भुगतान कर चुके हैं, तो कृपया इस संदेश को अनदेखा करें।\n\n")
                append("धन्यवाद!\n— $shop")
            }
        }
    }

    /**
     * wa.me deep link that opens a WhatsApp chat with the text pre-filled.
     * Without a phone number, WhatsApp asks the user to pick the chat.
     */
    fun whatsAppUrl(phone10Digits: String?, message: String): String {
        val text = URLEncoder.encode(message, "UTF-8").replace("+", "%20")
        val number = phone10Digits?.let { Validators.normalizeIndianMobile(it) }
        return if (number != null) "https://wa.me/91$number?text=$text" else "https://wa.me/?text=$text"
    }
}
