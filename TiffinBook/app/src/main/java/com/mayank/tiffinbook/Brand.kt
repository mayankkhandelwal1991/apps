package com.mayank.tiffinbook

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "TiffinBook"
    const val MARK = "🍱"
    val WELCOME_EMOJIS = listOf("🍱", "📋", "💰", "🔒")
    const val PRIMARY = 0xFFE65100
    const val PRIMARY_DARK = 0xFF7A2B00
    const val PRIMARY_CONTAINER = 0xFFFFDCC6
    const val ACCENT = 0xFF2E7D32
    const val DARK_PRIMARY = 0xFFFFB68A
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.BOLD
    const val HAS_REMINDERS = true
}
