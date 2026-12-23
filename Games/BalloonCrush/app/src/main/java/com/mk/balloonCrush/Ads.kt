package com.mk.balloonCrush

import android.app.Activity
import android.os.SystemClock
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

private const val GAP_MS = 120_000L // never two full-screen ads closer together than this

/**
 * A full-screen ad only between two rounds, when "Continue" is tapped: never on Home, on Back or while
 * balloons are flying. No banners: next to or over the menu buttons they break AdMob's "ads interfering" rule.
 * Children play this, so every request asks for child-directed, G-rated ads.
 * A rewarded video is only ever offered, never forced: one more try after a round ends.
 */
class Ads(private val activity: Activity) {
    private var ad: InterstitialAd? = null
    private var loading = false
    private var ready = false
    private var showing = false
    private var lastShown = SystemClock.elapsedRealtime()

    private var ids = AdConfig.Ids(BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED)

    fun start() {
        MobileAds.setRequestConfiguration(RequestConfiguration.Builder()
            .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
            .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G).build())
        Thread {
            MobileAds.initialize(activity.applicationContext) {}
            // Unit IDs from Games/ads.json (online, else last copy, else built in); null = ads off.
            val got = AdConfig.resolve(activity.applicationContext, ids) ?: return@Thread
            ids = got
            activity.runOnUiThread { if (!activity.isDestroyed) { ready = true; load(); loadRewarded() } }
        }.start()
    }

    private fun load() {
        if (!ready || ad != null || loading || activity.isDestroyed) return
        loading = true
        InterstitialAd.load(activity, ids.interstitial, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(a: InterstitialAd) { ad = a; loading = false }
            override fun onAdFailedToLoad(e: LoadAdError) { loading = false }
        })
    }

    /** Between two rounds; at most one every two minutes, none in the first two. [next] runs once the ad is closed, or at once if none is due. */
    fun between(next: () -> Unit) {
        if (showing) return // a second quick tap
        val a = ad
        if (a == null || SystemClock.elapsedRealtime() - lastShown < GAP_MS) { load(); return next() }
        ad = null
        showing = true
        a.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { showing = false; lastShown = SystemClock.elapsedRealtime(); load(); next() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { showing = false; load(); next() }
        }
        a.show(activity)
    }

    private var rewarded: RewardedAd? = null
    private var loadingR = false

    private fun loadRewarded() {
        if (!ready || rewarded != null || loadingR || activity.isDestroyed) return
        loadingR = true
        RewardedAd.load(activity, ids.rewarded, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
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
}
