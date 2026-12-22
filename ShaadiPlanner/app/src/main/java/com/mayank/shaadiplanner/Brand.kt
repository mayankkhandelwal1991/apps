package com.mayank.shaadiplanner

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "ShaadiPlanner"
    const val MARK = "💍"
    val WELCOME_EMOJIS = listOf("👪", "💰", "✅", "🔒")
    const val PRIMARY = 0xFFAD1457
    const val PRIMARY_DARK = 0xFF78002E
    const val PRIMARY_CONTAINER = 0xFFFFD9E4
    const val ACCENT = 0xFFF9A825
    const val DARK_PRIMARY = 0xFFFFB0C8
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.ELEGANT
    const val HAS_REMINDERS = true
}
