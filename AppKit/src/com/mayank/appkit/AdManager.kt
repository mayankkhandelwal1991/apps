package com.mayank.appkit

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import org.json.JSONObject

/**
 * Every AdMob format, with rules that keep ads out of the way:
 * - Banner: one strip above the bottom bar, labelled "Ad".
 * - Native: one card in Settings, labelled "Ad".
 * - Interstitial: only at a natural break (after the user leaves an add/edit screen), at most every
 *   [FULLSCREEN_GAP_MS], never in the first minute, and never twice in a row.
 * - Rewarded interstitial: at some of those breaks, after a 5-second notice the user can skip; reward: no ads for 2 hours.
 * - Rewarded: only when the user taps "Watch a video" in Settings; reward: no ads for 24 hours.
 * - App open: when the user comes back to the app after at least [APP_OPEN_AWAY_MS] away (not on first start,
 *   not after our own Drive/share screens).
 * Ads wait for Google's consent check (Europe), are not personalised, and no user data is ever passed on.
 * Without a network the app simply carries on. Nothing is shown while the user has earned an ad-free period.
 */
object AdManager {
    private const val TAG = "AppKitAds"
    private const val FULLSCREEN_GAP_MS = 150_000L
    private const val FIRST_FULLSCREEN_AFTER_MS = 60_000L
    private const val APP_OPEN_AWAY_MS = 60_000L
    private const val APP_OPEN_MAX_AGE_MS = 4 * 3_600_000L
    private const val ACTIONS_PER_FULLSCREEN = 3
    internal const val REWARD_HOURS = 24
    internal const val REWARD_INTERSTITIAL_HOURS = 2
    private const val PREFS = "appkit_ads"

    /** The ad IDs in use once ads may load; null while waiting, or when ads are off. */
    var ids by mutableStateOf<AdIds?>(null)
        private set

    /** The latest ads.json (ad IDs and our games list); null until read. */
    var file by mutableStateOf<JSONObject?>(null)
        private set

    /** Until when (wall clock ms) the user is ad-free because they watched a rewarded ad. */
    var adFreeUntil by mutableLongStateOf(0L)
        private set

    /** True where the law gives users a way to change their ad choice later (a row in Settings). */
    var privacyChoices by mutableStateOf(false)
        private set

    /** True while a rewarded video is ready to be offered. */
    var rewardedReady by mutableStateOf(false)
        private set

    /** Set when a rewarded-interstitial break is due: [KitHost] shows the skippable notice. */
    internal var rewardedInterstitialNotice by mutableStateOf(false)

    val adFree: Boolean get() = System.currentTimeMillis() < adFreeUntil

    private var started = false
    private var consent: ConsentInformation? = null
    private var appContext: Context? = null
    private var sessionStart = 0L
    private var lastFullscreen = 0L
    private var fullscreenShowing = false
    private var actions = 0
    private var breaks = 0
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var rewardedInterstitial: RewardedInterstitialAd? = null
    private var appOpen: AppOpenAd? = null
    private var appOpenLoadedAt = 0L
    private val loading = mutableSetOf<String>()

    // App-open bookkeeping: activities of this process that are started (our screen, ad screens, consent form).
    private var startedActivities = 0
    private var wentAwayAt = 0L
    private var skipNextAppOpen = false
    private var callbacksRegistered = false

    /** Starts the consent check, then ads. Safe to call on every Activity.onCreate. */
    fun start(activity: Activity) {
        appContext = activity.applicationContext
        if (sessionStart == 0L) sessionStart = SystemClock.elapsedRealtime()
        adFreeUntil = prefs(activity).getLong("ad_free_until", 0L)
        registerCallbacks(activity.application)
        if (file == null) file = AdConfig.cached(activity)
        val c = consent ?: UserMessagingPlatform.getConsentInformation(activity).also { consent = it }
        c.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { afterConsent(activity) }
        }, { afterConsent(activity) })
        // The answer saved by an earlier launch is valid at once.
        afterConsent(activity)
    }

    fun showPrivacyChoices(activity: Activity) =
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { afterConsent(activity) }

    /** Call before opening another app or a system screen on purpose (Drive, share, file picker). */
    fun skipNextAppOpen() { skipNextAppOpen = true }

    private fun afterConsent(activity: Activity) {
        val c = consent ?: return
        privacyChoices = c.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        if (started || !c.canRequestAds()) return
        started = true
        val app = activity.applicationContext
        thread(name = "appkit-ads") {
            val f = AdConfig.load(app)
            val resolved = AdConfig.idsFor(f, app.packageName, AppKit.builtIn)
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder()
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_PG)
                    .build()
            )
            MobileAds.initialize(app) {}
            activity.runOnUiThread {
                if (f != null) file = f
                ids = resolved
                Log.i(TAG, "ads ready: ${resolved != null}")
                preload()
            }
        }
    }

    /** A request that is never personalised. */
    internal fun request(): AdRequest = AdRequest.Builder()
        .addNetworkExtrasBundle(AdMobAdapter::class.java, Bundle().apply { putString("npa", "1") })
        .build()

    private fun preload() {
        loadInterstitial()
        loadRewarded()
        loadRewardedInterstitial()
        loadAppOpen()
    }

    private fun canLoad(key: String, unit: String?): Boolean {
        if (unit.isNullOrEmpty() || appContext == null || key in loading) return false
        loading += key
        return true
    }

    private fun loadInterstitial() {
        val unit = ids?.interstitial
        if (interstitial != null || !canLoad("i", unit)) return
        InterstitialAd.load(appContext!!, unit!!, request(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { loading -= "i"; interstitial = ad }
            override fun onAdFailedToLoad(e: LoadAdError) { loading -= "i"; Log.i(TAG, "interstitial: ${e.code} ${e.message}") }
        })
    }

    private fun loadRewarded() {
        val unit = ids?.rewarded
        if (rewarded != null || !canLoad("r", unit)) return
        RewardedAd.load(appContext!!, unit!!, request(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { loading -= "r"; rewarded = ad; rewardedReady = true }
            override fun onAdFailedToLoad(e: LoadAdError) { loading -= "r"; Log.i(TAG, "rewarded: ${e.code} ${e.message}") }
        })
    }

    private fun loadRewardedInterstitial() {
        val unit = ids?.rewardedInterstitial
        if (rewardedInterstitial != null || !canLoad("ri", unit)) return
        RewardedInterstitialAd.load(appContext!!, unit!!, request(), object : RewardedInterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedInterstitialAd) { loading -= "ri"; rewardedInterstitial = ad }
            override fun onAdFailedToLoad(e: LoadAdError) { loading -= "ri"; Log.i(TAG, "rewarded interstitial: ${e.code} ${e.message}") }
        })
    }

    private fun loadAppOpen() {
        val unit = ids?.appOpen
        if (appOpen != null || !canLoad("o", unit)) return
        AppOpenAd.load(appContext!!, unit!!, request(), object : AppOpenAd.AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) { loading -= "o"; appOpen = ad; appOpenLoadedAt = SystemClock.elapsedRealtime() }
            override fun onAdFailedToLoad(e: LoadAdError) { loading -= "o"; Log.i(TAG, "app open: ${e.code} ${e.message}") }
        })
    }

    private fun fullscreenAllowed(): Boolean {
        val now = SystemClock.elapsedRealtime()
        return !adFree && !fullscreenShowing &&
            now - sessionStart >= FIRST_FULLSCREEN_AFTER_MS &&
            (lastFullscreen == 0L || now - lastFullscreen >= FULLSCREEN_GAP_MS)
    }

    private fun callback(onDone: () -> Unit = {}) = object : FullScreenContentCallback() {
        override fun onAdShowedFullScreenContent() { fullscreenShowing = true }
        override fun onAdDismissedFullScreenContent() {
            fullscreenShowing = false
            lastFullscreen = SystemClock.elapsedRealtime()
            onDone(); preload()
        }
        override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) {
            fullscreenShowing = false
            Log.i(TAG, "show failed: ${e.code} ${e.message}")
            onDone(); preload()
        }
    }

    /**
     * A natural break: the user finished something (left an add/edit screen). Every few breaks, and not too
     * often, an interstitial, or the skippable rewarded-interstitial notice, is shown.
     */
    fun naturalBreak(activity: Activity) {
        actions++
        if (actions < ACTIONS_PER_FULLSCREEN || !fullscreenAllowed()) return
        actions = 0
        breaks++
        if (breaks % 2 == 0 && rewardedInterstitial != null) {
            rewardedInterstitialNotice = true
            return
        }
        val ad = interstitial ?: return loadInterstitial()
        interstitial = null
        ad.fullScreenContentCallback = callback()
        ad.show(activity)
    }

    /** The user let the rewarded-interstitial notice run out: show it; reward = no ads for 2 hours. */
    internal fun showRewardedInterstitial(activity: Activity) {
        rewardedInterstitialNotice = false
        val ad = rewardedInterstitial ?: return
        rewardedInterstitial = null
        ad.fullScreenContentCallback = callback()
        ad.show(activity) { grantAdFree(activity, REWARD_INTERSTITIAL_HOURS) }
    }

    internal fun skipRewardedInterstitial() {
        rewardedInterstitialNotice = false
        lastFullscreen = SystemClock.elapsedRealtime()
    }

    /** "Watch a video" in Settings. [onReward] runs once the video was watched. */
    fun showRewarded(activity: Activity, onReward: () -> Unit = {}) {
        val ad = rewarded ?: return loadRewarded()
        rewarded = null
        rewardedReady = false
        ad.fullScreenContentCallback = callback()
        ad.show(activity) { grantAdFree(activity, REWARD_HOURS); onReward() }
    }

    private fun grantAdFree(context: Context, hours: Int) {
        val until = maxOf(adFreeUntil, System.currentTimeMillis()) + TimeUnit.HOURS.toMillis(hours.toLong())
        adFreeUntil = until
        prefs(context).edit { putLong("ad_free_until", until) }
    }

    private fun maybeShowAppOpen(activity: Activity) {
        val ad = appOpen ?: return loadAppOpen()
        if (SystemClock.elapsedRealtime() - appOpenLoadedAt > APP_OPEN_MAX_AGE_MS) {
            appOpen = null
            return loadAppOpen()
        }
        if (adFree || fullscreenShowing || rewardedInterstitialNotice) return
        appOpen = null
        ad.fullScreenContentCallback = callback()
        ad.show(activity)
    }

    private fun registerCallbacks(app: Application) {
        if (callbacksRegistered) return
        callbacksRegistered = true
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                startedActivities++
                if (startedActivities != 1) return
                val away = wentAwayAt
                wentAwayAt = 0L
                if (skipNextAppOpen) { skipNextAppOpen = false; return }
                // Only our own screen, never an ad screen or the consent form.
                if (away == 0L || activity.javaClass.name.startsWith("com.google.")) return
                if (SystemClock.elapsedRealtime() - away >= APP_OPEN_AWAY_MS) maybeShowAppOpen(activity)
            }
            override fun onActivityStopped(activity: Activity) {
                startedActivities = (startedActivities - 1).coerceAtLeast(0)
                if (startedActivities == 0 && !fullscreenShowing) wentAwayAt = SystemClock.elapsedRealtime()
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
