package com.mayank.doodhhisaab

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "DoodhHisaab"
    const val MARK = "🥛"
    val WELCOME_EMOJIS = listOf("📅", "🧾", "💬", "🔒")
    const val PRIMARY = 0xFF1565C0
    const val PRIMARY_DARK = 0xFF0B3C78
    const val PRIMARY_CONTAINER = 0xFFD6E6FF
    const val ACCENT = 0xFFF9A825
    const val DARK_PRIMARY = 0xFFA8C8FF
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.FLOATING
    const val HAS_REMINDERS = true
}
