package com.mk.fourpiconeword

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/**
 * Ad unit IDs that can be changed without a new release: Games/ads.json, published by GitHub Pages
 * (the same file as the kids games). Order: the file online, else the last copy this phone downloaded,
 * else the IDs built into the app. The AdMob app ID is not read here: AdMob takes it from the manifest.
 * Nothing about the player is sent; it is a plain download of a public file.
 */
internal object AdConfig {
    private const val FILE_URL = "https://mayankkhandelwal1991.github.io/apps/Games/ads.json"
    /** Only ad units of our own AdMob account are accepted, whatever the file says. */
    private const val ACCOUNT = "ca-app-pub-6850862418034067/"
    private const val KEY = "entry"

    data class Ids(val interstitial: String, val rewarded: String)

    /** Blocking; call off the main thread. Null = ads are switched off for this app. */
    fun resolve(context: Context, builtIn: Ids): Ids? {
        if (!builtIn.interstitial.startsWith(ACCOUNT)) return builtIn   // debug build: Google's test ads
        val saved = context.getSharedPreferences("ad_config", Context.MODE_PRIVATE)
        val fresh = runCatching { JSONObject(download()).getJSONObject("games").optJSONObject(context.packageName)?.toString() }.getOrNull()
        if (fresh != null) saved.edit().putString(KEY, fresh).apply()
        val entry = fresh ?: saved.getString(KEY, null) ?: return builtIn
        return runCatching { apply(entry, builtIn) }.getOrDefault(builtIn)
    }

    fun apply(entry: String, builtIn: Ids): Ids? {
        val e = JSONObject(entry)
        if (!e.optBoolean("ads", true)) return null
        fun id(key: String, old: String) =
            e.optString(key).trim().takeIf { it.startsWith(ACCOUNT) && it.length > ACCOUNT.length } ?: old
        return Ids(id("interstitial", builtIn.interstitial), id("rewarded", builtIn.rewarded))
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
