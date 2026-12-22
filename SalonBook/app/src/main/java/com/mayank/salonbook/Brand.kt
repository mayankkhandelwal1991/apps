package com.mayank.salonbook

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "SalonBook"
    const val MARK = "💇"
    val WELCOME_EMOJIS = listOf("📅", "💰", "💬", "🔒")
    const val PRIMARY = 0xFF8E24AA
    const val PRIMARY_DARK = 0xFF5C007A
    const val PRIMARY_CONTAINER = 0xFFF3D9FA
    const val ACCENT = 0xFF00897B
    const val DARK_PRIMARY = 0xFFE1A6F0
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.FLOATING
    const val HAS_REMINDERS = true
}
