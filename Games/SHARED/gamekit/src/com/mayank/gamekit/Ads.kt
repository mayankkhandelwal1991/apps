package com.mayank.gamekit

import android.app.Activity
import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.google.android.gms.ads.AgeRestrictedTreatment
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
 *  - ad unit IDs come from Games/ads.json (see [AdConfig]), which can also switch one game's ads off;
 *  - one banner at the bottom, in its own strip labelled "Advert" with a gap above it, so it is never beside a game button;
 *  - interstitials only on "Next" after a finished level, at most one every [minGapMs] and every [everyN] breaks;
 *  - rewarded ads are always optional and offered with [AdOffer], which is labelled "AD" and never looks like a game button.
 * AdMob (play-services-ads 19.0.0+) is on Google's Families self-certified ads SDK list.
 * No network = no ads; the game never waits for an ad.
 */
class Ads(private var ids: AdIds, private val everyN: Int = 3, private val minGapMs: Long = 120_000) {
    data class AdIds(val banner: String, val interstitial: String, val rewarded: String)

    private val started = AtomicBoolean(false)
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var loadingI = false
    private var loadingR = false
    private var breaks = 0

    /** Banner ad unit once ads are running; null = no banner strip. */
    var bannerUnit by mutableStateOf<String?>(null)
        private set
    /** Called when the player goes on to the next level. */
    var onNext: () -> Unit = {}
    private var lastShown = SystemClock.elapsedRealtime()  // no full-screen ad in the first minutes of play

    companion object {
        /** Off in store-screenshot runs so no test-ad banner appears in the pictures. */
        @Volatile var enabled = true
    }

    fun start(activity: Activity) {
        if (!enabled || ids.interstitial.isBlank() || !started.compareAndSet(false, true)) return
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setAgeRestrictedTreatment(AgeRestrictedTreatment.CHILD)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build()
        )
        val app = activity.applicationContext
        Thread {
            ids = AdConfig.resolve(app, ids) ?: return@Thread   // ads switched off for this game
            MobileAds.initialize(app) {}
            activity.runOnUiThread { bannerUnit = ids.banner.ifBlank { null }; loadInterstitial(activity); loadRewarded(activity) }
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

    /** Call only from a "Next" button after a finished level. Shows an interstitial only if the caps allow; then runs [then]. */
    fun levelBreak(activity: Activity, then: () -> Unit) {
        val after = { onNext(); then() }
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

    /** The one banner of the app, under every screen except the splash. Its height is reserved, so nothing jumps when the ad arrives. */
    @Composable
    fun BannerStrip(fill: @Composable () -> Unit = {}) {
        val unit = bannerUnit ?: return
        var failed by remember(unit) { mutableStateOf(false) }
        val context = LocalContext.current
        val width = LocalConfiguration.current.screenWidthDp
        val size = remember(width) { AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, width) }
        Column(Modifier.fillMaxWidth().background(Color(0xFFEDEDED)).navigationBarsPadding().testTag("banner"), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Advert", style = Kid.copy(fontSize = 10.sp, color = Color(0xFF5F5F5F)), modifier = Modifier.padding(vertical = 3.dp))
            // No ad could be loaded: one of our own children's apps instead (when the admin allows it).
            if (failed) fill()
            key(unit, width) {
                AndroidView(
                    modifier = Modifier.fillMaxWidth().height(size.height.dp),
                    factory = {
                        AdView(it).apply {
                            setAdSize(size); adUnitId = unit
                            adListener = object : com.google.android.gms.ads.AdListener() {
                                override fun onAdLoaded() { failed = false }
                                override fun onAdFailedToLoad(e: LoadAdError) { failed = true }
                            }
                            loadAd(request())
                        }
                    },
                    onRelease = { it.destroy() },
                )
            }
        }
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
}
