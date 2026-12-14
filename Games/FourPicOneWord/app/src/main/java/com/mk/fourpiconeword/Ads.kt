package com.mk.fourpiconeword

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

private const val GAP_MS = 30_000L // never two ads closer together than this

/**
 * Full-screen ad after every fifth level, after taking a hint, and when leaving a level.
 * Not when leaving the app: Google's ad rules forbid that. Without a network the game simply carries on.
 * A rewarded video is offered only when the player has too little gold for a hint, and is always optional.
 */
class Ads(private val activity: Activity) {
    private var ad: InterstitialAd? = null
    private var loading = false
    private var fails = 0
    private var lastShown = -GAP_MS
    private val handler = Handler(Looper.getMainLooper())

    fun start() {
        Thread {
            MobileAds.initialize(activity.applicationContext) {}
            activity.runOnUiThread { load(); loadRewarded() }
        }.start()
    }

    private fun load() {
        if (ad != null || loading || activity.isDestroyed) return
        loading = true
        InterstitialAd.load(activity, BuildConfig.AD_INTERSTITIAL, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(a: InterstitialAd) { ad = a; loading = false; fails = 0 }
            override fun onAdFailedToLoad(e: LoadAdError) {
                loading = false
                Log.w("FourPicAds", "Ad not loaded: ${e.code} ${e.message}")
                // Try again by itself: after 30 s, 1 min, 2 min, 4 min, then once the next ad is due.
                if (++fails <= 4) handler.postDelayed(::load, 15_000L shl fails)
            }
        })
    }

    fun show() {
        if (SystemClock.elapsedRealtime() - lastShown < GAP_MS) return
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
    private var failsR = 0

    private fun loadRewarded() {
        if (rewarded != null || loadingR || activity.isDestroyed) return
        loadingR = true
        RewardedAd.load(activity, BuildConfig.AD_REWARDED, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(a: RewardedAd) { rewarded = a; loadingR = false; failsR = 0 }
            override fun onAdFailedToLoad(e: LoadAdError) {
                loadingR = false
                Log.w("FourPicAds", "Video not loaded: ${e.code} ${e.message}")
                if (++failsR <= 4) handler.postDelayed(::loadRewarded, 15_000L shl failsR)
            }
        })
    }

    /** True when a video is ready to play. */
    fun videoReady(): Boolean = (rewarded != null).also { if (!it) loadRewarded() }

    /** Plays the video; [onReward] runs only if the player watched it to the end. */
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
