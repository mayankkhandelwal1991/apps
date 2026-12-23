package com.mayank.appkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import org.json.JSONObject

/**
 * AppKit: the parts every utility app shares and that are not about the app itself:
 * ads (all AdMob formats), "Our games" promotion, Google Drive backup and the app's look.
 * It is compiled into each app as a source folder (see the app's build.gradle.kts), so it has no
 * resources or strings of its own except res/xml/appkit_files.xml; texts are English + Hindi here.
 *
 * Call [AppKit.init] once from Application.onCreate, and wrap the activity content in [KitHost].
 */
object AppKit {
    /** The app's name, for backup file names and the games sheet. */
    var appName: String = ""
        private set

    /** The ad unit IDs built into this build (debug builds: Google's test IDs). */
    internal var builtIn: AdIds = AdIds.NONE
        private set

    /**
     * [adsJson] is BuildConfig.APPKIT_ADS: this app's entry of AppKit/ads.json, put in at build time.
     */
    fun init(appName: String, adsJson: String) {
        this.appName = appName
        builtIn = runCatching { AdIds.from(JSONObject(adsJson), AdIds.NONE) }.getOrDefault(AdIds.NONE) ?: AdIds.NONE
    }
}

/** The ad unit IDs for one app. An empty string switches that format off. */
data class AdIds(
    val banner: String,
    val interstitial: String,
    val rewarded: String,
    val rewardedInterstitial: String,
    val appOpen: String,
    val native: String,
    /** The AdMob app ID these units belong to ("" = not known). */
    val appId: String = "",
) {
    /** True for Google's public test units (debug builds). */
    val isTest get() = listOf(banner, interstitial, rewarded).any { it.startsWith(TEST_ACCOUNT) }

    companion object {
        val NONE = AdIds("", "", "", "", "", "")
        /** Only ad units of our own AdMob account (or Google's test units) are ever used. */
        internal const val ACCOUNT = "ca-app-pub-6850862418034067/"
        internal const val TEST_ACCOUNT = "ca-app-pub-3940256099942544/"

        /** Reads one app entry of ads.json; null when that entry says "ads": false. Missing keys keep [old]. */
        internal fun from(e: JSONObject, old: AdIds): AdIds? {
            if (!e.optBoolean("ads", true)) return null
            fun id(key: String, was: String): String {
                if (!e.has(key)) return was
                val v = e.optString(key).trim()
                return when {
                    v == "off" || v.isEmpty() || v == "-" -> ""
                    v.startsWith(ACCOUNT) && v.length > ACCOUNT.length -> v
                    v.startsWith(TEST_ACCOUNT) && v.length > TEST_ACCOUNT.length -> v
                    else -> was
                }
            }
            return AdIds(
                banner = id("banner", old.banner),
                interstitial = id("interstitial", old.interstitial),
                rewarded = id("rewarded", old.rewarded),
                rewardedInterstitial = id("rewardedInterstitial", old.rewardedInterstitial),
                appOpen = id("appOpen", old.appOpen),
                native = id("native", old.native),
                appId = e.optString("appId", old.appId).trim(),
            )
        }
    }
}

/** English or Hindi, following the language the app is shown in. */
@Composable
internal fun tr(en: String, hi: String): String =
    if (LocalConfiguration.current.locales[0].language == "hi") hi else en
