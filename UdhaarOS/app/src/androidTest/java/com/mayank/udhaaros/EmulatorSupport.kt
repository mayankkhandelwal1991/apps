package com.mayank.udhaaros

import androidx.test.core.app.ApplicationProvider
import com.mayank.udhaaros.di.AppContainer
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Helpers for tests against the Firebase Local Emulator Suite on the host (10.0.2.2). */
object EmulatorSupport {
    private val host get() = BuildConfig.FIREBASE_EMULATOR_HOST
    private const val P = AppContainer.DEMO_PROJECT

    val container: AppContainer get() = ApplicationProvider.getApplicationContext<UdhaarApp>().container

    private fun http(method: String, url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.setRequestProperty("Authorization", "Bearer owner")
        return try { c.inputStream.bufferedReader().readText() } finally { c.disconnect() }
    }

    fun resetAll() {
        http("DELETE", "http://$host:8080/emulator/v1/projects/$P/databases/(default)/documents")
        http("DELETE", "http://$host:9099/emulator/v1/projects/$P/accounts")
    }

    /** Latest OTP the Auth emulator generated for [phoneE164]. */
    fun latestOtp(phoneE164: String): String? {
        val arr = JSONObject(http("GET", "http://$host:9099/emulator/v1/projects/$P/verificationCodes")).optJSONArray("verificationCodes") ?: return null
        for (i in arr.length() - 1 downTo 0) {
            val o = arr.getJSONObject(i)
            if (o.optString("phoneNumber") == phoneE164) return o.optString("code")
        }
        return null
    }
}
