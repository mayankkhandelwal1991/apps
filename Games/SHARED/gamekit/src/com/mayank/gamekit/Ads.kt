package com.mayank.gamekit

import android.app.Activity
import android.os.SystemClock
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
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
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Google AdMob, set up for an app made for children (Google Play Families policy):
 *  - every request is child-directed (no personalised ads, no advertising ID) with max ad rating G;
 *  - the AD_ID permission is removed in the manifest;
 *  - banners only on menu screens, never next to game controls;
 *  - interstitials only at a natural break (after a level), at most one every [minGapMs] and every [everyN] breaks;
 *  - rewarded ads are always optional.
 * AdMob (play-services-ads 19.0.0+) is on Google's Families self-certified ads SDK list.
 * No network = no ads; the game never waits for an ad.
 */
class Ads(private val ids: AdIds, private val everyN: Int = 3, private val minGapMs: Long = 120_000) {
    data class AdIds(val banner: String, val interstitial: String, val rewarded: String)

    private val started = AtomicBoolean(false)
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var loadingI = false
    private var loadingR = false
    private var breaks = 0
    private var lastShown = SystemClock.elapsedRealtime()  // no full-screen ad in the first minutes of play

    companion object {
        /** Off in store-screenshot runs so no test-ad banner appears in the pictures. */
        @Volatile var enabled = true
    }

    fun start(activity: Activity) {
        if (!enabled || !started.compareAndSet(false, true)) return
        @Suppress("DEPRECATION")
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
                .setTagForUnderAgeOfConsent(RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build()
        )
        val app = activity.applicationContext
        Thread {
            MobileAds.initialize(app) {}
            activity.runOnUiThread { loadInterstitial(activity); loadRewarded(activity) }
        }.start()
    }

    private fun request() = AdRequest.Builder().build()

    private fun loadInterstitial(activity: Activity) {
        if (!started.get() || interstitial != null || loadingI) return
        loadingI = true
        InterstitialAd.load(activity, ids.interstitial, request(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad; loadingI = false }
            override fun onAdFailedToLoad(e: LoadAdError) { interstitial = null; loadingI = false }
        })
    }

    private fun loadRewarded(activity: Activity) {
        if (!started.get() || rewarded != null || loadingR) return
        loadingR = true
        RewardedAd.load(activity, ids.rewarded, request(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { rewarded = ad; loadingR = false }
            override fun onAdFailedToLoad(e: LoadAdError) { rewarded = null; loadingR = false }
        })
    }

    /** Call at a natural break (level finished). Shows an interstitial only if the caps allow; then runs [after]. */
    fun levelBreak(activity: Activity, after: () -> Unit) {
        breaks++
        val ad = interstitial
        val now = SystemClock.elapsedRealtime()
        if (ad == null || breaks % everyN != 0 || now - lastShown < minGapMs) { loadInterstitial(activity); after(); return }
        interstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { lastShown = SystemClock.elapsedRealtime(); loadInterstitial(activity); after() }
            override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) { loadInterstitial(activity); after() }
        }
        ad.show(activity)
    }

    val rewardedReady: Boolean get() = rewarded != null

    /** Optional rewarded ad (e.g. an extra hint). [onReward] runs only if the ad was watched. */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit) {
        val ad = rewarded ?: run { loadRewarded(activity); onUnavailable(); return }
        rewarded = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { lastShown = SystemClock.elapsedRealtime(); loadRewarded(activity) }
            override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) { loadRewarded(activity); onUnavailable() }
        }
        ad.show(activity) { onReward() }
    }

    /** Anchored adaptive banner; collapses to nothing while no ad is loaded. Use on menu screens only. */
    @Composable
    fun Banner(modifier: Modifier = Modifier) {
        if (!started.get()) return
        val width = LocalConfiguration.current.screenWidthDp
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { ctx ->
                AdView(ctx).apply {
                    setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, width))
                    adUnitId = ids.banner
                    adListener = object : AdListener() {}
                    loadAd(request())
                }
            },
            onRelease = { it.destroy() },
        )
    }
}
