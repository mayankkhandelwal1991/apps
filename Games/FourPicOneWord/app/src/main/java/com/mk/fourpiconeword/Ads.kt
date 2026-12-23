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

private const val GAP_MS = 120_000L // never two ads closer together than this

/**
 * A full-screen ad only between two levels: after every fifth one, when "Next" is tapped. Never after a hint,
 * on Home or Back, or when leaving the app: AdMob's rules forbid ads that surprise or interfere. Without a network the game simply carries on.
 * A rewarded video is offered only when the player has too little gold for a hint, and is always optional.
 */
class Ads(private val activity: Activity) {
    private var ad: InterstitialAd? = null
    private var loading = false
    private var fails = 0
    private var showing = false
    private var lastShown = SystemClock.elapsedRealtime()
    private val handler = Handler(Looper.getMainLooper())

    private var ids = AdConfig.Ids(BuildConfig.AD_INTERSTITIAL, BuildConfig.AD_REWARDED)

    fun start() {
        Thread {
            MobileAds.initialize(activity.applicationContext) {}
            // Unit IDs from Games/ads.json (online, else last copy, else built in); null = ads off.
            val got = AdConfig.resolve(activity.applicationContext, ids) ?: return@Thread
            ids = got
            activity.runOnUiThread { load(); loadRewarded() }
        }.start()
    }

    private fun load() {
        if (ad != null || loading || activity.isDestroyed) return
        loading = true
        InterstitialAd.load(activity, ids.interstitial, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(a: InterstitialAd) { ad = a; loading = false; fails = 0 }
            override fun onAdFailedToLoad(e: LoadAdError) {
                loading = false
                Log.w("FourPicAds", "Ad not loaded: ${e.code} ${e.message}")
                // Try again by itself: after 30 s, 1 min, 2 min, 4 min, then once the next ad is due.
                if (++fails <= 4) handler.postDelayed(::load, 15_000L shl fails)
            }
        })
    }

    /** Between two levels; at most one every two minutes, none in the first two. [next] runs once the ad is closed, or at once if none is due. */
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
    private var failsR = 0

    private fun loadRewarded() {
        if (rewarded != null || loadingR || activity.isDestroyed) return
        loadingR = true
        RewardedAd.load(activity, ids.rewarded, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(a: RewardedAd) { rewarded = a; loadingR = false; failsR = 0; answer(true) }
            override fun onAdFailedToLoad(e: LoadAdError) {
                loadingR = false
                Log.w("FourPicAds", "Video not loaded: ${e.code} ${e.message}")
                answer(false)
                if (++failsR <= 4) handler.postDelayed(::loadRewarded, 15_000L shl failsR)
            }
        })
    }

    private var waiting: ((Boolean) -> Unit)? = null

    private fun answer(ready: Boolean) { waiting?.also { waiting = null }?.invoke(ready) }

    /** Calls [then] with true once a video is ready to play, or with false if none can be had now. */
    fun findVideo(then: (Boolean) -> Unit) {
        if (rewarded != null) return then(true)
        waiting = then
        loadRewarded()
    }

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
