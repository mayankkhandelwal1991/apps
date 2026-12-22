package com.mayank.padhaiplan

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "PadhaiPlan"
    const val MARK = "📚"
    val WELCOME_EMOJIS = listOf("📚", "⏱️", "🎯", "🔒")
    const val PRIMARY = 0xFF0B7A5A
    const val PRIMARY_DARK = 0xFF04412F
    const val PRIMARY_CONTAINER = 0xFFC8F2E0
    const val ACCENT = 0xFFFF7A45
    const val DARK_PRIMARY = 0xFF7FD8B4
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.SOFT
    const val HAS_REMINDERS = true
}
