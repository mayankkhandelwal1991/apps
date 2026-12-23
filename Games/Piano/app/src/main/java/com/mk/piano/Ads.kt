package com.mk.piano

import android.app.Activity
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

/**
 * No banners: AdMob stopped ads in version 5 for "ads interfering with content or user interactions".
 * A full-screen ad only between two songs, when "Next song" is tapped; never on Back, on leaving a
 * screen or while playing. The coin video plays only when its own labelled button on the Key colors
 * screen is tapped. Children use this app too, so every request asks for child-directed, G-rated ads.
 * Without a network the piano simply carries on.
 */
class Ads(private val activity: Activity) {
    private var ad: InterstitialAd? = null
    private var loading = false
    private var showing = false
    var ready by mutableStateOf(false)
        private set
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
            activity.runOnUiThread { if (!activity.isDestroyed) { ready = true; load() } }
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

    /** Between two songs; at most one every two minutes, none in the first two. [next] opens the next song once the ad is closed. */
    fun betweenSongs(next: () -> Unit) {
        if (showing) return // a second quick tap
        val a = ad
        if (a == null || SystemClock.elapsedRealtime() - lastShown < 120_000) { load(); return next() }
        ad = null
        showing = true
        a.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { showing = false; lastShown = SystemClock.elapsedRealtime(); load(); next() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { showing = false; load(); next() }
        }
        a.show(activity)
    }

    private var video by mutableStateOf<RewardedAd?>(null)
    private var loadingVideo = false
    val videoReady get() = video != null

    /** Called by the Key colors screen, so a video is fetched only for someone who opened it. */
    fun loadVideo() {
        if (!ready || video != null || loadingVideo || activity.isDestroyed) return
        loadingVideo = true
        RewardedAd.load(activity, ids.rewarded, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(a: RewardedAd) { video = a; loadingVideo = false }
            override fun onAdFailedToLoad(e: LoadAdError) { loadingVideo = false }
        })
    }

    fun showVideo(onReward: () -> Unit) {
        val a = video ?: return loadVideo()
        video = null
        a.fullScreenContentCallback = object : FullScreenContentCallback() {
            // Counts as a full-screen ad, so no other one follows it within two minutes.
            override fun onAdDismissedFullScreenContent() { lastShown = SystemClock.elapsedRealtime(); loadVideo() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) = loadVideo()
        }
        a.show(activity) { onReward() }
    }
}
