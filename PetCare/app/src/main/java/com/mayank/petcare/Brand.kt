package com.mayank.petcare

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "PetCare"
    const val MARK = "🐾"
    val WELCOME_EMOJIS = listOf("💉", "🩺", "⏰", "🔒")
    const val PRIMARY = 0xFF00796B
    const val PRIMARY_DARK = 0xFF004C40
    const val PRIMARY_CONTAINER = 0xFFC8EEE8
    const val ACCENT = 0xFFFF8F00
    const val DARK_PRIMARY = 0xFF80CBC4
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.SOFT
    const val HAS_REMINDERS = true
}
