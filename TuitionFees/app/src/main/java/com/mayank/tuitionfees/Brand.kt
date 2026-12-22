package com.mayank.tuitionfees

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "TuitionFees"
    const val MARK = "📚"
    val WELCOME_EMOJIS = listOf("✅", "💰", "💬", "🔒")
    const val PRIMARY = 0xFF00695C
    const val PRIMARY_DARK = 0xFF003D33
    const val PRIMARY_CONTAINER = 0xFFC8F0E8
    const val ACCENT = 0xFFF4511E
    const val DARK_PRIMARY = 0xFF84D6C6
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.SHARP
    const val HAS_REMINDERS = true
}
