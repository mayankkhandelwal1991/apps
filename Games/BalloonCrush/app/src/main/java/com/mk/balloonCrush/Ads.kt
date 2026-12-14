package com.mk.balloonCrush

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
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * A banner on the menus and a full-screen ad between rounds, never while balloons are flying.
 * Children play this, so every request asks for child-directed, G-rated ads.
 * A rewarded video is only ever offered, never forced: one more try after a round ends.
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
            activity.runOnUiThread { if (!activity.isDestroyed) { ready = true; load(); loadBanner(); loadRewarded() } }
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

    /** After a round; at most one every 45 seconds. */
    fun show() {
        if (!ready || SystemClock.elapsedRealtime() - lastShown < 45_000) return
        val a = ad ?: return load()
        ad = null
        lastShown = SystemClock.elapsedRealtime()
        a.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = load()
            override fun onAdFailedToShowFullScreenContent(e: AdError) = load()
        }
        a.show(activity)
    }

    private var rewarded: RewardedAd? = null
    private var loadingR = false

    private fun loadRewarded() {
        if (!ready || rewarded != null || loadingR || activity.isDestroyed) return
        loadingR = true
        RewardedAd.load(activity, BuildConfig.AD_REWARDED, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(a: RewardedAd) { rewarded = a; loadingR = false }
            override fun onAdFailedToLoad(e: LoadAdError) { loadingR = false }
        })
    }

    /** True when a video is ready to offer. */
    fun videoReady(): Boolean = (rewarded != null).also { if (!it) loadRewarded() }

    /** Plays the video; [onReward] runs only if it was watched to the end. */
    fun showVideo(onReward: () -> Unit) {
        val a = rewarded ?: return loadRewarded()
        rewarded = null
        a.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { lastShown = SystemClock.elapsedRealtime(); loadRewarded() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) = loadRewarded()
        }
        a.show(activity) { onReward() }
    }

    fun resume() { view?.resume() }
    fun pause() { view?.pause() }
    fun destroy() { view?.destroy(); view = null }
}
