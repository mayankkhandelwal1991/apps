package com.mayank.billbuddy

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlin.concurrent.thread

/**
 * The app's only ad: one banner at the end of the Bills list, away from buttons and the bottom bar, and
 * shown only once an ad has loaded. Nothing is requested until Google's consent check allows it (Europe
 * needs the user's choice). Ads are not personalised and no bill details are ever passed on.
 * Without a network the app simply carries on.
 */
class Ads(private val activity: Activity) {
    private val consent = UserMessagingPlatform.getConsentInformation(activity)
    private var started = false
    private var view: AdView? = null

    /** True once an ad is ready to be shown. */
    var loaded by mutableStateOf(false)
        private set

    /** True where the law gives users a way to change their ad choice later (a row in Settings). */
    var privacyChoices by mutableStateOf(false)
        private set

    fun start() {
        consent.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { afterConsent() }
        }, { afterConsent() })
        // The answer saved by an earlier launch is valid at once.
        afterConsent()
    }

    fun showPrivacyChoices() = UserMessagingPlatform.showPrivacyOptionsForm(activity) { afterConsent() }

    private fun afterConsent() {
        privacyChoices = consent.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (started || !consent.canRequestAds()) return
        started = true
        thread {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder().setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_PG).build()
            )
            MobileAds.initialize(activity.applicationContext) {}
            activity.runOnUiThread { if (!activity.isDestroyed) load() }
        }
    }

    private fun load() {
        val m = activity.resources.displayMetrics
        val v = AdView(activity)
        v.adUnitId = BuildConfig.AD_BANNER
        v.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, (m.widthPixels / m.density).toInt()))
        v.adListener = object : AdListener() {
            override fun onAdLoaded() { loaded = true; Log.i(TAG, "banner loaded") }
            override fun onAdFailedToLoad(e: LoadAdError) { Log.i(TAG, "banner failed: ${e.code} ${e.message}") }
        }
        view = v
        v.loadAd(
            AdRequest.Builder()
                .addNetworkExtrasBundle(AdMobAdapter::class.java, Bundle().apply { putString("npa", "1") })
                .build()
        )
    }

    /** The one banner, re-used each time the list scrolls it into view. Only call when [loaded]. */
    fun banner(): AdView = view!!.also { (it.parent as? ViewGroup)?.removeView(it) }

    fun resume() { view?.resume() }
    fun pause() { view?.pause() }
    fun destroy() { loaded = false; view?.destroy(); view = null }

    private companion object { const val TAG = "BillAds" }
}

/** Null in tests and previews that show a screen without the activity. */
val LocalAds = staticCompositionLocalOf<Ads?> { null }
