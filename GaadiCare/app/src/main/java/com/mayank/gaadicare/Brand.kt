package com.mayank.gaadicare

/** Everything that makes this app look like itself. The rest of the shared code reads from here. */
object Brand {
    const val NAME = "GaadiCare"
    /** Big symbol on the welcome screen. */
    const val MARK = "🚗"
    val WELCOME_EMOJIS = listOf("🚗", "🔔", "🔧", "🔒")
    // Colours (ARGB). Deep blue with an orange accent.
    const val PRIMARY = 0xFF1F4E9C
    const val PRIMARY_DARK = 0xFF0E2A5C
    const val PRIMARY_CONTAINER = 0xFFD8E2FF
    const val ACCENT = 0xFFFF8F1F
    const val DARK_PRIMARY = 0xFFADC6FF
    /** App has a daily reminder (Settings shows the reminder section). */
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.BOLD
    const val HAS_REMINDERS = true
}
