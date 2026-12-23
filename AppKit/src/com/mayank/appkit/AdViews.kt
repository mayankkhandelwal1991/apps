package com.mayank.appkit

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay

internal fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

/**
 * Wrap the activity's content in this, once. It starts the consent check and ads, and shows the
 * skippable notice before a rewarded interstitial.
 */
@Composable
fun KitHost(content: @Composable () -> Unit) {
    val activity = LocalContext.current.findActivity()
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { Promo.start(ctx); activity?.let { AdManager.start(it) } }
    // Before content: the app's own back handling (navigation) comes first; this only catches Back on the first screen.
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        if (activity != null) PromoExitHandler(activity)
        content()
        if (activity != null) PromoTimerCard()
    }
    if (AdManager.rewardedInterstitialNotice && activity != null) RewardedInterstitialNotice(activity)
}

/** Policy: a rewarded interstitial needs a notice first, with a way to skip it. */
@Composable
private fun RewardedInterstitialNotice(activity: Activity) {
    var left by remember { mutableIntStateOf(5) }
    LaunchedEffect(Unit) {
        while (left > 0) { delay(1_000); left-- }
        AdManager.showRewardedInterstitial(activity)
    }
    AlertDialog(
        onDismissRequest = { AdManager.skipRewardedInterstitial() },
        title = { Text(tr("A short ad", "एक छोटा विज्ञापन")) },
        text = {
            Text(
                tr(
                    "Watch a short ad and get ${AdManager.REWARD_INTERSTITIAL_HOURS} hours without ads. It starts in $left s.",
                    "एक छोटा विज्ञापन देखें और ${AdManager.REWARD_INTERSTITIAL_HOURS} घंटे बिना विज्ञापन पाएँ। $left सेकंड में शुरू होगा।",
                )
            )
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = { AdManager.skipRewardedInterstitial() }, modifier = Modifier.testTag("kit_skip_ad")) {
                Text(tr("No thanks", "नहीं, धन्यवाद"))
            }
        },
    )
}

/**
 * A natural break for an interstitial: call with the current route and whether it is a main tab.
 * Coming back to a tab from any other screen (add, edit, details) counts as one finished action.
 */
@Composable
fun KitNavWatcher(route: String?, isTab: Boolean) {
    val activity = LocalContext.current.findActivity()
    val last = remember { arrayOfNulls<Any>(2) }   // [route, wasTab]
    LaunchedEffect(route) {
        val wasTab = last[1] as Boolean?
        if (last[0] != null && wasTab == false && isTab && activity != null) AdManager.naturalBreak(activity)
        last[0] = route
        last[1] = isTab
    }
}

/** A small "Ad" tag, as AdMob asks for native ads and as we use on banners. */
@Composable
private fun AdTag() {
    Text(
        tr("Ad", "विज्ञापन"),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

/** The banner strip (adaptive, full width). Takes no space until an ad has loaded. */
@Composable
fun KitBanner(modifier: Modifier = Modifier) {
    val unit = AdManager.ids?.banner
    if (AdManager.adFree) return
    // No banner unit, or no ad could be loaded: one of our own apps instead (when the admin allows it).
    if (unit.isNullOrEmpty()) { if (AdManager.ids != null) PromoFill(modifier); return }
    val ctx = LocalContext.current
    val width = LocalConfiguration.current.screenWidthDp
    var loaded by remember(unit) { mutableStateOf(false) }
    var failed by remember(unit) { mutableStateOf(false) }
    val view = remember(unit) {
        AdView(ctx).apply {
            adUnitId = unit
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, width))
            adListener = object : AdListener() {
                override fun onAdLoaded() { loaded = true; failed = false }
                override fun onAdFailedToLoad(e: LoadAdError) { loaded = false; failed = true }
            }
            loadAd(AdManager.request())
        }
    }
    DisposableEffect(view) { onDispose { view.destroy() } }
    LifecycleResumeEffect(view) {
        view.resume()
        onPauseOrDispose { view.pause() }
    }
    Column(
        modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow).testTag("kit_banner"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (loaded) Row(Modifier.fillMaxWidth().padding(start = 8.dp, top = 4.dp, bottom = 2.dp)) { AdTag() }
        if (failed && !loaded) PromoFill()
        AndroidView({ view }, Modifier.fillMaxWidth().wrapContentHeight())
    }
}

/** One native ad in a card, labelled "Ad". Shows nothing until an ad has loaded. */
@Composable
fun KitNativeCard(modifier: Modifier = Modifier) {
    val unit = AdManager.ids?.native
    if (unit.isNullOrEmpty() || AdManager.adFree) return
    val ctx = LocalContext.current
    var ad by remember(unit) { mutableStateOf<NativeAd?>(null) }
    DisposableEffect(unit) {
        var gone = false
        AdLoader.Builder(ctx, unit)
            .forNativeAd { n -> if (gone) n.destroy() else { ad?.destroy(); ad = n } }
            .withNativeAdOptions(NativeAdOptions.Builder().setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT).build())
            .build()
            .loadAd(AdManager.request())
        onDispose { gone = true; ad?.destroy(); ad = null }
    }
    val n = ad ?: return
    val text = MaterialTheme.colorScheme.onSurface.toArgb()
    val sub = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val btn = MaterialTheme.colorScheme.primary.toArgb()
    val onBtn = MaterialTheme.colorScheme.onPrimary.toArgb()
    Card(
        modifier.fillMaxWidth().testTag("kit_native"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AdTag()
            AndroidView(
                factory = { c -> nativeLayout(c, text, sub, btn, onBtn) },
                update = { v -> bindNative(v, n) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun Context.dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

private fun nativeLayout(c: Context, text: Int, sub: Int, btn: Int, onBtn: Int): NativeAdView {
    val root = NativeAdView(c)
    val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
    val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    val icon = ImageView(c).apply { layoutParams = LinearLayout.LayoutParams(c.dp(44), c.dp(44)).apply { marginEnd = c.dp(10) } }
    val texts = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
    val headline = TextView(c).apply { setTextColor(text); setTypeface(typeface, Typeface.BOLD); textSize = 16f; maxLines = 2 }
    val body = TextView(c).apply { setTextColor(sub); textSize = 13f; maxLines = 3 }
    texts.addView(headline); texts.addView(body)
    row.addView(icon); row.addView(texts)
    val media = MediaView(c).apply { layoutParams = LinearLayout.LayoutParams(-1, c.dp(150)).apply { topMargin = c.dp(8) } }
    val cta = Button(c).apply {
        isAllCaps = false
        setTextColor(onBtn)
        background = GradientDrawable().apply { setColor(btn); cornerRadius = c.dp(20).toFloat() }
        layoutParams = LinearLayout.LayoutParams(-1, c.dp(44)).apply { topMargin = c.dp(8) }
    }
    col.addView(row); col.addView(media); col.addView(cta)
    root.addView(col)
    root.iconView = icon
    root.headlineView = headline
    root.bodyView = body
    root.mediaView = media
    root.callToActionView = cta
    return root
}

private fun bindNative(v: NativeAdView, n: NativeAd) {
    (v.headlineView as TextView).text = n.headline
    (v.bodyView as TextView).apply { text = n.body; visibility = if (n.body.isNullOrBlank()) View.GONE else View.VISIBLE }
    (v.iconView as ImageView).apply {
        setImageDrawable(n.icon?.drawable)
        visibility = if (n.icon == null) View.GONE else View.VISIBLE
    }
    v.mediaView?.apply {
        mediaContent = n.mediaContent
        visibility = if (n.mediaContent == null) View.GONE else View.VISIBLE
    }
    (v.callToActionView as Button).apply { text = n.callToAction; visibility = if (n.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE }
    v.setNativeAd(n)
}

/**
 * Settings card: "Watch a video, no ads for 24 hours" (rewarded), the ad-free time left, and
 * the ad privacy choices where the law requires them.
 */
@Composable
fun KitAdsCard(modifier: Modifier = Modifier) {
    val activity = LocalContext.current.findActivity() ?: return
    val ids = AdManager.ids
    if (ids == null && !AdManager.privacyChoices) return
    Card(modifier.fillMaxWidth().testTag("kit_ads_card")) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("Ads", "विज्ञापन"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (AdManager.adFree) {
                val until = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(AdManager.adFreeUntil))
                Text(tr("No ads until $until. Thank you!", "$until तक कोई विज्ञापन नहीं। धन्यवाद!"), style = MaterialTheme.typography.bodyMedium)
            } else if (!ids?.rewarded.isNullOrEmpty()) {
                Text(
                    tr("Ads keep this app free. Watch one short video and use the app without ads for ${AdManager.REWARD_HOURS} hours.",
                        "विज्ञापनों से यह ऐप मुफ़्त है। एक छोटा वीडियो देखें और ${AdManager.REWARD_HOURS} घंटे बिना विज्ञापन ऐप चलाएँ।"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { AdManager.showRewarded(activity) },
                    enabled = AdManager.rewardedReady,
                    modifier = Modifier.testTag("kit_watch_video"),
                ) {
                    Text(if (AdManager.rewardedReady) tr("▶  Watch a video: no ads for ${AdManager.REWARD_HOURS} h", "▶  वीडियो देखें: ${AdManager.REWARD_HOURS} घंटे बिना विज्ञापन") else tr("Video loading…", "वीडियो लोड हो रहा है…"))
                }
            }
            if (AdManager.privacyChoices) {
                TextButton(onClick = { AdManager.showPrivacyChoices(activity) }) { Text(tr("Ad privacy choices", "विज्ञापन गोपनीयता विकल्प")) }
            }
        }
    }
}

