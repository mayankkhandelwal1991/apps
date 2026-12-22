package com.mayank.gymdesk

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "GymDesk"
    const val MARK = "🏋️"
    val WELCOME_EMOJIS = listOf("⏰", "💬", "💰", "🔒")
    const val PRIMARY = 0xFF283593
    const val PRIMARY_DARK = 0xFF121858
    const val PRIMARY_CONTAINER = 0xFFDDE1FF
    const val ACCENT = 0xFFFF6F00
    const val DARK_PRIMARY = 0xFFB9C3FF
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.SHARP
    const val HAS_REMINDERS = true
}
