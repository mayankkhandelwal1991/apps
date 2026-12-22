package com.mayank.medremind

/** Per-app values read by the shared code (theme, welcome, settings, reminders). */
object Brand {
    const val NAME = "MedRemind"
    const val MARK = "💊"
    val WELCOME_EMOJIS = listOf("⏰", "👨‍👩‍👧", "📦", "🔒")
    const val PRIMARY = 0xFF1565C0
    const val PRIMARY_DARK = 0xFF0D3C7A
    const val PRIMARY_CONTAINER = 0xFFD3E4FB
    const val ACCENT = 0xFFE53935
    const val DARK_PRIMARY = 0xFF9EC5F7
    /** The app's look (AppKit): top bar, bottom bar, corners and title font. */
    val STYLE = com.mayank.appkit.Style.SOFT
    const val HAS_REMINDERS = true
}
