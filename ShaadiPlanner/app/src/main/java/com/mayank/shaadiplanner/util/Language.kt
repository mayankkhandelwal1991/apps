package com.mayank.shaadiplanner.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/** Per-app language (English / Hindi) using AndroidX app-locale APIs. */
object AppLanguage {
    const val EN = "en"
    const val HI = "hi"

    fun current(): String {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        val lang = if (tags.isNotEmpty()) Locale.forLanguageTag(tags.split(",").first()).language else Locale.getDefault().language
        return if (lang == HI) HI else EN
    }

    fun set(tag: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(if (tag == HI) HI else EN))
    }
}
