package com.mayank.docsafe

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "DocSafe"
    const val MARK = "🗂️"
    val WELCOME_EMOJIS = listOf("📅", "📸", "🔐", "📴")
    const val PRIMARY = 0xFF0F6E8C
    const val PRIMARY_DARK = 0xFF053746
    const val PRIMARY_CONTAINER = 0xFFCDEBF5
    const val ACCENT = 0xFFF2A541
    const val DARK_PRIMARY = 0xFF8FD3EA
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.ELEGANT
    const val HAS_REMINDERS = true
}
