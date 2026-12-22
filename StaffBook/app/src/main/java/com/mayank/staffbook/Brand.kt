package com.mayank.staffbook

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "StaffBook"
    const val MARK = "👷"
    val WELCOME_EMOJIS = listOf("✅", "💰", "🧾", "🔒")
    const val PRIMARY = 0xFFB4461E
    const val PRIMARY_DARK = 0xFF6B2409
    const val PRIMARY_CONTAINER = 0xFFFFDBCF
    const val ACCENT = 0xFF2E7D32
    const val DARK_PRIMARY = 0xFFFFB59A
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.BOLD
    const val HAS_REMINDERS = true
}
