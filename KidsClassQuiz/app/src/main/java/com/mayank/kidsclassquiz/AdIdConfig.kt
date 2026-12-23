package com.mayank.kidsclassquiz

import android.content.Context
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/**
 * AdMob ad unit IDs that can be changed without a new release: this app's entry of
 * Games/ads.json (https://mayankkhandelwal1991.github.io/apps/Games/ads.json), the same file as the
 * other games. The last downloaded copy is used at start-up, and a fresh copy is fetched in the
 * background for the following ad loads; without either, the IDs built into the app are used.
 * The AdMob app ID is not read here: AdMob takes it from the manifest, so a new app ID needs a release.
 * Nothing about the child is sent; it is a plain download of a public file.
 */
object AdIdConfig {
    private const val FILE_URL = "https://mayankkhandelwal1991.github.io/apps/Games/ads.json"
    /** Only ad units of our own AdMob account are accepted, whatever the file says. */
    private const val ACCOUNT = "ca-app-pub-6850862418034067/"
    private const val PREFS = "kq_ad_ids"
    private const val KEY = "entry"

    @Volatile private var entry: JSONObject? = null

    /** The ID for [key] (banner, interstitial, rewarded, rewardedInterstitial), else [builtIn]. */
    fun id(key: String, builtIn: String): String =
        entry?.optString(key)?.trim()?.takeIf { it.startsWith(ACCOUNT) && it.length > ACCOUNT.length } ?: builtIn

    /** Reads the saved copy now and refreshes it in the background. */
    fun start(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        entry = prefs.getString(KEY, null)?.let { runCatching { JSONObject(it) }.getOrNull() }
        Thread {
            runCatching {
                val e = JSONObject(download()).getJSONObject("games").optJSONObject(context.packageName.removeSuffix(".debug"))
                    ?: return@runCatching
                entry = e
                prefs.edit().putString(KEY, e.toString()).apply()
            }.onFailure { Log.w("KidsQuizAds", "ads.json not loaded: ${it.message}") }
        }.start()
    }

    private fun download(): String {
        val c = URL(FILE_URL).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 5_000
            c.readTimeout = 5_000
            check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}
