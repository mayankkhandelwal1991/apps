package com.mk.piano

import android.app.Activity
import android.os.SystemClock
import android.view.ViewGroup
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * A banner on the Home and Songs screens only, never next to the keys, and a full-screen ad only
 * after a finished song or when leaving Free Play. Children use this app too, so every request asks
 * for child-directed, G-rated ads. Without a network the piano simply carries on.
 */
class Ads(private val activity: Activity) {
    private var ad: InterstitialAd? = null
    private var loading = false
    private var ready = false
    private var bannerLoaded = false
    private var lastShown = SystemClock.elapsedRealtime()
    private var view: AdView? = null

    fun start() {
        MobileAds.setRequestConfiguration(RequestConfiguration.Builder()
            .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
            .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G).build())
        Thread {
            MobileAds.initialize(activity.applicationContext) {}
            activity.runOnUiThread { if (!activity.isDestroyed) { ready = true; load(); loadBanner() } }
        }.start()
    }

    /** The one banner, reused by every menu. */
    fun banner(): AdView {
        val v = view ?: AdView(activity).also {
            it.adUnitId = BuildConfig.AD_BANNER
            val m = activity.resources.displayMetrics
            it.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, (m.widthPixels / m.density).toInt()))
            view = it
        }
        (v.parent as? ViewGroup)?.removeView(v)
        loadBanner()
        return v
    }

    private fun loadBanner() {
        val v = view ?: return
        if (!ready || bannerLoaded) return
        bannerLoaded = true
        v.loadAd(AdRequest.Builder().build())
    }

    private fun load() {
        if (ad != null || loading || activity.isDestroyed) return
        loading = true
        InterstitialAd.load(activity, BuildConfig.AD_INTERSTITIAL, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(a: InterstitialAd) { ad = a; loading = false }
            override fun onAdFailedToLoad(e: LoadAdError) { loading = false }
        })
    }

    /** At a natural break; at most one a minute, and none in the first minute. */
    fun show() {
        if (!ready || SystemClock.elapsedRealtime() - lastShown < 60_000) return
        val a = ad ?: return load()
        ad = null
        lastShown = SystemClock.elapsedRealtime()
        a.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = load()
            override fun onAdFailedToShowFullScreenContent(e: AdError) = load()
        }
        a.show(activity)
    }
    fun resume() { view?.resume() }
    fun pause() { view?.pause() }
    fun destroy() { view?.destroy(); view = null }
}
