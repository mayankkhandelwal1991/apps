package com.mk.fourpiconeword

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

/**
 * Which of our apps and games this app promotes, and where. Set in the Kids Quiz admin console
 * (Promotions page), saved in Firebase at /config/promo (public read, admin-only write).
 * Order: the file online, else the last copy this phone downloaded, else [builtIn].
 * A children's app (kidsHost) only ever lists children's apps, whatever the file says.
 * Nothing about the user is sent; it is a plain download of a public file.
 *
 * {
 *   "on": true,
 *   "apps":   [ {"pkg","name","nameHi","emoji","line","lineHi","color":"5E35B1","kids":true,"live":true}, … ],
 *   "show":   { "com_mayank_billbuddy": ["com.mayank.udhaaros", …], … },   // host package with . → _
 *   "places": { "button": true, "fill": true, "exit": true, "timer": true, "timerMin": 3 }
 * }
 */
internal object PromoFeed {
    private const val URL_FEED = "https://kidsgames-3987c-default-rtdb.asia-southeast1.firebasedatabase.app/config/promo.json"
    private const val PREFS = "promo_feed"
    private const val KEY = "json"

    data class Item(
        val pkg: String, val name: String, val nameHi: String, val emoji: String,
        val line: String, val lineHi: String, val color: Long, val kids: Boolean,
    )

    data class Places(val button: Boolean, val fill: Boolean, val exit: Boolean, val timer: Boolean, val timerMin: Int)

    data class Feed(val items: List<Item>, val places: Places)

    val DEFAULT_PLACES = Places(button = true, fill = true, exit = true, timer = true, timerMin = 3)

    /** The promotions for [host]; null when promotions are switched off. Blocking: call off the main thread. */
    fun load(context: Context, host: String, kidsHost: Boolean, builtIn: List<Item>): Feed? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val fresh = runCatching { download() }.getOrNull()?.takeIf { runCatching { JSONObject(it) }.isSuccess }
        if (fresh != null) prefs.edit().putString(KEY, fresh).apply()
        val json = fresh ?: prefs.getString(KEY, null)
        return parse(json, host, kidsHost, builtIn)
    }

    /** The last downloaded copy only (no network): for showing something at once. */
    fun cached(context: Context, host: String, kidsHost: Boolean, builtIn: List<Item>): Feed? =
        parse(context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null), host, kidsHost, builtIn)

    fun parse(json: String?, host: String, kidsHost: Boolean, builtIn: List<Item>): Feed? {
        val self = host.removeSuffix(".debug")
        val o = json?.let { runCatching { JSONObject(it) }.getOrNull() }
        if (o != null && !o.optBoolean("on", true)) return null
        val all = o?.optJSONArray("apps")?.let(::items)?.ifEmpty { null } ?: builtIn
        val picked = o?.optJSONObject("show")?.optJSONArray(self.replace('.', '_'))?.let { arr ->
            val byPkg = all.associateBy { it.pkg }
            (0 until arr.length()).mapNotNull { byPkg[arr.optString(it)] }
        } ?: all
        val list = picked.filter { it.pkg != self && (!kidsHost || it.kids) }.distinctBy { it.pkg }
        val p = o?.optJSONObject("places")
        val places = if (p == null) DEFAULT_PLACES else Places(
            button = p.optBoolean("button", true), fill = p.optBoolean("fill", true), exit = p.optBoolean("exit", true),
            timer = p.optBoolean("timer", true), timerMin = p.optInt("timerMin", 3).coerceIn(1, 60),
        )
        return Feed(list, places)
    }

    private fun items(arr: JSONArray): List<Item> = (0 until arr.length()).mapNotNull { i ->
        val e = arr.optJSONObject(i) ?: return@mapNotNull null
        val pkg = e.optString("pkg").trim()
        val name = e.optString("name").trim()
        if (pkg.isEmpty() || name.isEmpty() || !e.optBoolean("live", true)) return@mapNotNull null
        Item(
            pkg, name, e.optString("nameHi").ifBlank { name }, e.optString("emoji").ifBlank { "🎮" },
            e.optString("line"), e.optString("lineHi").ifBlank { e.optString("line") },
            color(e.optString("color")), e.optBoolean("kids", false),
        )
    }

    fun color(hex: String): Long = runCatching {
        val h = hex.trim().removePrefix("#")
        java.lang.Long.parseLong(if (h.length == 6) "FF$h" else h, 16)
    }.getOrDefault(0xFF546E7A)

    private fun download(): String {
        val c = URL(URL_FEED).openConnection() as HttpURLConnection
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
