package com.mayank.kiraayabook

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "KiraayaBook"
    const val MARK = "🏠"
    val WELCOME_EMOJIS = listOf("🏠", "🔔", "🧾", "🔒")
    const val PRIMARY = 0xFF5B3FA0
    const val PRIMARY_DARK = 0xFF33206A
    const val PRIMARY_CONTAINER = 0xFFEADDFF
    const val ACCENT = 0xFFFFB300
    const val DARK_PRIMARY = 0xFFD0BCFF
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.ELEGANT
    const val HAS_REMINDERS = true
}
