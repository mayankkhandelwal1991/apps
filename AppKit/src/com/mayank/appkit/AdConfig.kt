package com.mayank.appkit

import android.content.Context
import androidx.core.content.edit
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

/**
 * AppKit/ads.json, published by GitHub Pages: the ad unit IDs of every app and the list of our games.
 * Ad unit IDs (and the games list) can change without a new release; the AdMob app ID cannot, because
 * AdMob reads it from the manifest. Order: the file online, else the last copy saved on this phone, else
 * what is built into the app. It is a plain download of a public file: nothing about the user is sent.
 */
internal object AdConfig {
    private const val FILE_URL = "https://mayankkhandelwal1991.github.io/apps/AppKit/ads.json"
    private const val PREFS = "appkit_config"
    private const val KEY = "file"

    /** Blocking (network); call off the main thread. Returns the newest copy of the file, or null. */
    fun load(context: Context): JSONObject? {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val fresh = runCatching { download().also { JSONObject(it) } }.getOrNull()
        if (fresh != null) saved.edit { putString(KEY, fresh) }
        val text = fresh ?: saved.getString(KEY, null) ?: return null
        return runCatching { JSONObject(text) }.getOrNull()
    }

    /** The saved copy only (no network), for the games list before the download finishes. */
    fun cached(context: Context): JSONObject? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?.let { runCatching { JSONObject(it) }.getOrNull() }

    /** This app's ad IDs: the file's entry applied over the built-in IDs; null = ads off for this app. */
    fun idsFor(file: JSONObject?, packageName: String, builtIn: AdIds): AdIds? {
        if (builtIn.isTest) return builtIn   // debug builds always use Google's test ads
        val entry = file?.optJSONObject("apps")?.optJSONObject(packageName.removeSuffix(".debug")) ?: return builtIn
        if (!entry.optBoolean("ads", true)) return null
        // Ad units only serve under the AdMob app ID in this build's manifest. An entry may hold the units of
        // two AdMob apps: the top level (older builds) and "own" (the app's own AdMob app, newer builds).
        val own = entry.optJSONObject("own")
        val pick = when {
            own != null && own.optString("appId") == builtIn.appId -> own
            builtIn.appId.isEmpty() || entry.optString("appId", builtIn.appId) == builtIn.appId -> entry
            else -> return builtIn
        }
        return AdIds.from(pick, builtIn)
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
