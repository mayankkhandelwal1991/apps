package com.mayank.kidsclassquiz

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.pm.PackageManager
import android.os.Build
import android.view.InputDevice
import android.view.MotionEvent
import android.view.KeyEvent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.webkit.JavascriptInterface
import android.widget.Toast
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.*
import com.google.android.gms.ads.AgeRestrictedTreatment
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.mayank.kidsclassquiz.ui.theme.KidsQuizTheme
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView

    @Volatile private var interstitialAd: InterstitialAd? = null
    // When the interstitial was loaded (AdMob ads expire after ~1 hour) and whether a load is running.
    @Volatile private var interstitialLoadedAt = 0L
    @Volatile private var interstitialLoading = false
    private val AD_MAX_AGE_MS = 55 * 60 * 1000L

    // A loaded interstitial that is still fresh enough to show.
    private fun interstitialReady(): Boolean =
        interstitialAd != null && System.currentTimeMillis() - interstitialLoadedAt < AD_MAX_AGE_MS
    @Volatile private var adNetworkStatus: String = "{}"   // JSON, filled when MobileAds has started

    // AdMob's ID for this phone (MD5 of ANDROID_ID) - the value setTestDeviceIds wants.
    // The advertising ID can't be used: its permission is removed (kids app).
    private val testDeviceId: String by lazy {
        try {
            val aid = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID) ?: ""
            java.security.MessageDigest.getInstance("MD5").digest(aid.toByteArray())
                .joinToString("") { "%02X".format(it) }
        } catch (e: Exception) { "" }
    }

    // Kids-app ad rules (see above) + test devices from the admin console.
    // Called at start and again when fresh settings arrive.
    private fun applyAdRequestConfig(testIds: List<String>) {
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                // replaces the deprecated child-directed + under-age-of-consent tags
                .setAgeRestrictedTreatment(AgeRestrictedTreatment.CHILD)
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .setTestDeviceIds(testIds)
                .build()
        )
        if (testDeviceId in testIds) Log.i("KidsQuizAds", "This phone is an AdMob test device: test ads only")
    }
    // Last load result per ad type, for the admin console (Android.getAdLoadStatus).
    private val adLoadStatus = java.util.concurrent.ConcurrentHashMap<String, String>()
    private fun noteAd(kind: String, error: LoadAdError?) {
        val msg = if (error == null) "loaded" else {
            val src = error.responseInfo?.adapterResponses?.joinToString("; ") { r ->
                r.adapterClassName.substringAfterLast('.') + "=" + (r.adError?.let { "${it.code} ${it.message}" } ?: "ok")
            } ?: ""
            "error ${error.code}: ${error.message}" + (if (src.isNotEmpty()) " [$src]" else "")
        }
        adLoadStatus[kind] = System.currentTimeMillis().toString() + "|" + msg
        Log.d("KidsQuizAds", "$kind: $msg")
    }
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd:
            RewardedInterstitialAd? = null

    // ==================================================
    // GOOGLE SIGN-IN (optional — kids can always "Continue as Guest")
    // ==================================================
    // No Google sign-in in this app: everyone plays as a guest (progress stays on the phone).

    // ==================================================
    // LOGIN SESSION (native login screen, shared with the web page)
    // mode: ""  -> show the native login screen
    //       "google" -> signed in with Google (token handed to the page)
    //       "guest"  -> playing as a guest
    // The page reads it with Android.getAuthSession() and signs in to
    // Firebase with the Google ID token, so app and web stay in sync.
    // ==================================================
    private val authPrefs by lazy { getSharedPreferences("kq_auth", Context.MODE_PRIVATE) }
    private var authMode by mutableStateOf("")
    private var loginBusy by mutableStateOf(false)
    private var loginError by mutableStateOf("")
    // Google ID tokens live ~1 hour; hand the page only a fresh one.
    private val TOKEN_FRESH_MS = 50 * 60 * 1000L

    // ==================================================
    // APP SETTINGS FROM THE WEB ADMIN CONSOLE (see AppConfig.kt)
    // ==================================================
    private var offlineAllowed by mutableStateOf(false)   // play without internet?
    private var bannerOn by mutableStateOf(true)          // bottom AdMob banner
    private val notifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    // ==================================================
    // MANDATORY UPDATE (Admin console -> App settings -> App update)
    // Only when the admin marks the update as mandatory AND this install is
    // older than the minimum version (or, with no minimum set, Play reports a
    // newer version). Otherwise nothing is shown.
    // Google Play's full-screen "IMMEDIATE" update first; if Play can't do it
    // (e.g. not installed from Play), a dialog that only leads to the Play Store.
    // ==================================================
    private val appUpdateManager by lazy { com.google.android.play.core.appupdate.AppUpdateManagerFactory.create(this) }
    private var updateDialog: AlertDialog? = null
    private val updateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        // Mandatory: closing Google's update screen doesn't let them in.
    }

    // Android TV / Google TV: remote + controller, no ads (AdMob does not serve TV apps)
    private val isTv: Boolean by lazy {
        val ui = getSystemService(Context.UI_MODE_SERVICE) as? android.app.UiModeManager
        ui?.currentModeType == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION ||
            packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    }

    // ==================================================
    // TV REMOTE / GAME CONTROLLER -> keys the web pages understand
    // ==================================================
    // Remote: the D-pad arrives as arrow keys, OK as Enter (WebView does that).
    // Controller: A / Start = Enter, X = Space, B = Back, the D-pad, the hat
    // and the left stick = arrow keys (games/kq-leaderboard.js moves the
    // highlight or passes them to the game).
    private fun mapPadKey(code: Int): Int = when (code) {
        KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_DPAD_CENTER -> KeyEvent.KEYCODE_ENTER
        KeyEvent.KEYCODE_BUTTON_X -> KeyEvent.KEYCODE_SPACE
        KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BUTTON_SELECT -> KeyEvent.KEYCODE_BACK
        else -> code
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val to = mapPadKey(event.keyCode)
        if (to != event.keyCode) {
            return super.dispatchKeyEvent(KeyEvent(event.downTime, event.eventTime, event.action, to, event.repeatCount, event.metaState,
                event.deviceId, event.scanCode, event.flags, event.source))
        }
        return super.dispatchKeyEvent(event)
    }

    private var stickDir = 0   // KeyEvent code of the arrow the stick / hat is held at, 0 = centre
    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        val joy = (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
            (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
        if (joy && event.action == MotionEvent.ACTION_MOVE && ::webView.isInitialized) {
            var x = event.getAxisValue(MotionEvent.AXIS_HAT_X); var y = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
            if (kotlin.math.abs(x) < 0.5f && kotlin.math.abs(y) < 0.5f) { x = event.getAxisValue(MotionEvent.AXIS_X); y = event.getAxisValue(MotionEvent.AXIS_Y) }
            val dir = when {
                x <= -0.5f && kotlin.math.abs(x) >= kotlin.math.abs(y) -> KeyEvent.KEYCODE_DPAD_LEFT
                x >= 0.5f && kotlin.math.abs(x) >= kotlin.math.abs(y) -> KeyEvent.KEYCODE_DPAD_RIGHT
                y <= -0.5f -> KeyEvent.KEYCODE_DPAD_UP
                y >= 0.5f -> KeyEvent.KEYCODE_DPAD_DOWN
                else -> 0
            }
            if (dir != stickDir) {
                if (stickDir != 0) webView.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, stickDir))
                if (dir != 0) webView.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, dir))
                stickDir = dir
            }
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    private fun installedVersionCode(): Long = try {
        val pi = packageManager.getPackageInfo(packageName, 0)
        if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else @Suppress("DEPRECATION") pi.versionCode.toLong()
    } catch (e: Exception) { Long.MAX_VALUE }

    private fun checkMandatoryUpdate(cfg: JSONObject) {
        val u = AppConfig.update(cfg)
        if (!u.mandatory) { updateDialog?.dismiss(); updateDialog = null; return }
        val current = installedVersionCode()
        if (u.minVersionCode > 0 && current >= u.minVersionCode) { updateDialog?.dismiss(); updateDialog = null; return }
        appUpdateManager.appUpdateInfo.addOnCompleteListener { task ->
            val info = if (task.isSuccessful) task.result else null
            val avail = info?.updateAvailability()
            val playCanUpdate = info != null &&
                (avail == com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE ||
                 avail == com.google.android.play.core.install.model.UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) &&
                info.isUpdateTypeAllowed(com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE)
            if (playCanUpdate) {
                try {
                    appUpdateManager.startUpdateFlowForResult(
                        info!!, updateLauncher,
                        com.google.android.play.core.appupdate.AppUpdateOptions.newBuilder(
                            com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE
                        ).build()
                    )
                    return@addOnCompleteListener
                } catch (e: Exception) {
                    Log.w("KidsQuizUpdate", "immediate update failed", e)
                }
            }
            // No minimum set and Play says there's nothing newer: nothing to force.
            if (u.minVersionCode <= 0 && avail != com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE) return@addOnCompleteListener
            showUpdateDialog(u.message)
        }
    }

    private fun showUpdateDialog(message: String) {
        if (updateDialog?.isShowing == true || isFinishing) return
        updateDialog = AlertDialog.Builder(this)
            .setTitle("Update needed")
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Update now", null)
            .create().apply {
                setOnShowListener {
                    // Keep the dialog open: the button only opens the Play Store.
                    getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { openPlayListing() }
                }
                show()
            }
    }

    private fun openPlayListing() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
                setPackage("com.android.vending"); addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: ActivityNotFoundException) {
            openUrl("https://play.google.com/store/apps/details?id=$packageName")
        }
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) webView.onResume()   // the page sees "visible" again
    }

    // App in the background, or a full-screen ad on top: stop the read-aloud voice and tell the
    // page it is hidden, so rhyme music, stories and games pause (they listen for visibilitychange).
    override fun onPause() {
        tts?.stop()
        if (::webView.isInitialized) webView.onPause()
        super.onPause()
    }

    private fun applyConfig(cfg: JSONObject, fromNetwork: Boolean) {
        offlineAllowed = AppConfig.offlineAllowed(cfg)
        bannerOn = AppConfig.bannerOn(cfg)
        if (fromNetwork) applyAdRequestConfig(AppConfig.testDevices(cfg))
        if (fromNetwork) sendToPage("window.onAppConfig && window.onAppConfig(" + cfg.toString() + ")")
    }

    // Android 13+: reminders need permission to post notifications. Ask once a
    // day at most, only when reminders are switched on and someone is signed in.
    private fun maybeAskNotificationPermission(cfg: JSONObject) {
        if (Build.VERSION.SDK_INT < 33 || authMode.isEmpty()) return
        if (!AppConfig.reminder(cfg).enabled) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return
        val prefs = getSharedPreferences("kq_config", Context.MODE_PRIVATE)
        val last = prefs.getLong("notifAskedAt", 0L)
        if (System.currentTimeMillis() - last < 24 * 60 * 60 * 1000L) return
        prefs.edit().putLong("notifAskedAt", System.currentTimeMillis()).apply()
        notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun webCacheMode(): Int =
        if (offlineAllowed && !isNetworkAvailable()) WebSettings.LOAD_CACHE_ELSE_NETWORK else WebSettings.LOAD_DEFAULT

    // ==================================================
    // SHARE A PICTURE (score card made by the page) -> Android share sheet
    // ==================================================
    private fun shareImage(dataUrl: String?, text: String?) {
        if (dataUrl.isNullOrBlank()) return
        try {
            val bytes = android.util.Base64.decode(dataUrl.substringAfter("base64,", dataUrl), android.util.Base64.DEFAULT)
            val dir = java.io.File(cacheDir, "share").apply { mkdirs() }
            val file = java.io.File(dir, "kids-quiz-score.png").apply { writeBytes(bytes) }
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                if (!text.isNullOrBlank()) putExtra(Intent.EXTRA_TEXT, text)
                clipData = ClipData.newRawUri("score", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(send, "Share your score"))
        } catch (e: Exception) {
            Log.w("KidsQuizShare", "shareImage failed", e)
            Toast.makeText(this, "Couldn't share right now", Toast.LENGTH_SHORT).show()
        }
    }

    // Text-to-speech for read-aloud in quizzes/games (WebView has no speechSynthesis).
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    // true while a full-screen ad is on screen: the read-aloud voice stays quiet
    @Volatile private var adOnScreen = false

    // ==================================================
    // true = TEST ADS
    // false = LIVE ADS
    // ==================================================
    private val isTesting = false

    // ==================================================
    // TEST IDS
    // ==================================================
    private val testBannerAdId =
        "ca-app-pub-3940256099942544/6300978111"

    private val testInterstitialAdId =
        "ca-app-pub-3940256099942544/1033173712"

    private val testRewardedAdId =
        "ca-app-pub-3940256099942544/5224354917"

    private val testRewardedInterstitialAdId =
        "ca-app-pub-3940256099942544/5354046379"

    // ==================================================
    // LIVE IDS
    // ==================================================
    private val liveBannerAdId =
        "ca-app-pub-6850862418034067/6717045644"

    private val liveInterstitialAdId =
        "ca-app-pub-6850862418034067/4090882304"

    private val liveRewardedInterstitialAdId =
        "ca-app-pub-6850862418034067/5493947947"

    private val liveRewardedAdId =
        "ca-app-pub-6850862418034067/6535036644"

    // ==================================================
    // FINAL IDS
    // ==================================================
    private val bannerAdId
        get() =
            if (isTesting)
                testBannerAdId
            else
                AdIdConfig.id("banner", liveBannerAdId)   // Games/ads.json, else built in

    private val interstitialAdId
        get() =
            if (isTesting)
                testInterstitialAdId
            else
                AdIdConfig.id("interstitial", liveInterstitialAdId)   // Games/ads.json, else built in

    private val rewardedAdId
        get() =
            if (isTesting)
                testRewardedAdId
            else
                AdIdConfig.id("rewarded", liveRewardedAdId)   // Games/ads.json, else built in

    private val rewardedInterstitialAdId
        get() =
            if (isTesting)
                testRewardedInterstitialAdId
            else
                AdIdConfig.id("rewardedInterstitial", liveRewardedInterstitialAdId)   // Games/ads.json, else built in

    // ==================================================
    // NETWORK CHECK  (ADDED)
    // ==================================================
    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    // What the page should open after a notification tap ("report" = weekly parent report).
    // The home page asks once with Android.consumeLaunchAction().
    @Volatile private var launchAction: String = ""
    // Id of the tapped notification (data kq_nid), handed to the page once to count the open
    // (Android.consumePushOpen / window.kqPushOpened in games/kq-leaderboard.js).
    @Volatile private var pushOpen: String = ""
    private fun takePushOpen(i: Intent?) {
        val n = i?.getStringExtra("kq_nid") ?: return
        if (!n.matches(Regex("^[a-z0-9_-]{1,35}$"))) return
        pushOpen = n
        i.removeExtra("kq_nid")
    }

    /* ⚔️ A friend's challenge: kidsquiz://play/?q=<class>.<topic>.<paper>.<score> or ?g=<folder>/<game>&s=<score>
       (c/index.html sends it, or the Play install referrer kqc=… after a new install). Only these shapes are
       accepted; the page c/?…&app=1 keeps the friend's score and starts the game. "" if it is not one. */
    private fun challengeQuery(u: Uri?): String {
        if (u == null || u.scheme != "kidsquiz" || u.host != "play") return ""
        val q = u.getQueryParameter("q") ?: ""; val g = u.getQueryParameter("g") ?: ""; val sc = u.getQueryParameter("s") ?: ""
        if (q.matches(Regex("^(-1|10|[0-9])\\.[a-z0-9_]{2,30}\\.\\d{1,2}\\.\\d{1,2}$"))) return "q=" + q
        if (g.matches(Regex("^[a-z0-9]{2,20}/[a-z0-9_]{2,40}$"))) return "g=" + Uri.encode(g) + (if (sc.matches(Regex("^\\d{1,7}$"))) "&s=$sc" else "")
        return ""
    }
    private fun openChallenge(qs: String) {
        if (qs.isEmpty()) return
        if (::webView.isInitialized) runOnUiThread { webView.loadUrl("https://mayankkhandelwal1991.github.io/kidsQuiz/c/?$qs&app=1") }
        else launchAction = "challenge:$qs"   // cold start: the home page asks for it (consumeLaunchAction) once signed in
    }
    // After installing from a challenge link, Google Play hands over referrer "…&kqc=<query>": open that game once.
    private fun checkInstallReferrer() {
        val prefs = getSharedPreferences("kq_auth", Context.MODE_PRIVATE)
        if (prefs.getBoolean("kq_ref_done", false)) return
        prefs.edit().putBoolean("kq_ref_done", true).apply()
        val client = try { InstallReferrerClient.newBuilder(this).build() } catch (e: Exception) { return }
        try {
            client.startConnection(object : InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(code: Int) {
                    try {
                        if (code == InstallReferrerClient.InstallReferrerResponse.OK) {
                            val ref = client.installReferrer.installReferrer ?: ""
                            val kqc = Uri.parse("https://x/?" + ref).getQueryParameter("kqc") ?: ""
                            val qs = challengeQuery(Uri.parse("kidsquiz://play/?" + kqc))
                            if (qs.isNotEmpty()) {
                                if (::webView.isInitialized) sendToPage("window.kqLaunchAction && window.kqLaunchAction('challenge:" + qs.replace("'", "") + "')")
                                else launchAction = "challenge:$qs"
                            }
                        }
                    } catch (e: Exception) { Log.w("KQ", "install referrer: " + e.message) }
                    try { client.endConnection() } catch (e: Exception) {}
                }
                override fun onInstallReferrerServiceDisconnected() {}
            })
        } catch (e: Exception) { Log.w("KQ", "install referrer: " + e.message) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        takePushOpen(intent)
        challengeQuery(intent.data).let { if (it.isNotEmpty()) { openChallenge(it); return } }
        if (pushOpen.isNotEmpty()) { val n = pushOpen; pushOpen = ""; sendToPage("window.kqPushOpened && window.kqPushOpened('$n')") }
        val a = intent.getStringExtra("kq_action") ?: ""
        if (a.startsWith("open:")) {
            // a notification for a page of the app: go there now
            val path = a.removePrefix("open:")
            if (::webView.isInitialized && path.matches(Regex("^[A-Za-z0-9_\\-/.]+(\\.html)?(#[A-Za-z0-9_\\-/.]*)?$"))) {
                runOnUiThread { webView.loadUrl("https://mayankkhandelwal1991.github.io/kidsQuiz/" + path) }
            }
        } else if (a.isNotEmpty()) {
            launchAction = a
            sendToPage("window.kqLaunchAction && window.kqLaunchAction('" + a.replace("'", "") + "')")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        launchAction = intent?.getStringExtra("kq_action") ?: ""
        takePushOpen(intent)
        challengeQuery(intent?.data).let { if (it.isNotEmpty()) launchAction = "challenge:$it" }
        checkInstallReferrer()

        // Debug builds only: allow Chrome DevTools to inspect the WebView (never in release).
        if (0 != (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)) {
            WebView.setWebContentsDebuggingEnabled(true)
        }

        // ==================================================
        // ADMOB FOR A CHILDREN'S APP (Google Play Families policy + COPPA/GDPR)
        // Set BEFORE initialize() and before any ad is requested, so every
        // request carries these settings:
        //  - child-directed (COPPA): no personalised ads, no interest-based
        //    targeting or remarketing, only Families-certified ad sources
        //  - under the age of consent (GDPR / EEA)
        //  - only G-rated ads ("general audiences")
        // The advertising ID permission is removed in AndroidManifest.xml, and
        // Firebase Analytics doesn't collect it either.
        // ==================================================
        applyAdRequestConfig(AppConfig.testDevices(AppConfig.load(this)))
        // Ad unit IDs from Games/ads.json (saved copy now, fresh copy in the background).
        if (!isTesting) AdIdConfig.start(this)
        loadPromo()
        // AdMob test device ID of this phone: shown in Logcat (filter: KidsQuizAds)
        // and in the admin console (Ad networks -> Test devices).
        Log.i("KidsQuizAds", "AdMob test device ID: $testDeviceId  (add it in Admin -> App settings -> Ad networks -> Test devices)")
        // Start AdMob (Google's own ads only, no mediation networks). Its status is kept for the admin console
        // (Android.getAdNetworks) and written to Logcat (tag KidsQuizAds).
        if (!isTv) MobileAds.initialize(this) { st ->
            val o = JSONObject()
            st.adapterStatusMap.forEach { (name, s) ->
                Log.d("KidsQuizAds", "adapter $name: ${s.initializationState} ${s.latency}ms ${s.description}")
                o.put(name, JSONObject()
                    .put("state", s.initializationState.name)
                    .put("ms", s.latency)
                    .put("info", s.description ?: ""))
            }
            adNetworkStatus = o.toString()
        }

        // Read-aloud voice for the web pages (Android.speak)
        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) tts?.language = Locale.US
            // Stories: tell the page when each word starts and when the line ends
            // (Android.speakId), so the talking mouths and the word highlight follow
            // the real voice instead of a guess.
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) { ttsEvent("start", utteranceId, 0) }
                override fun onDone(utteranceId: String?) { ttsEvent("done", utteranceId, 0) }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) { ttsEvent("done", utteranceId, 0) }
                override fun onError(utteranceId: String?, errorCode: Int) { ttsEvent("done", utteranceId, 0) }
                override fun onStop(utteranceId: String?, interrupted: Boolean) { ttsEvent("done", utteranceId, 0) }
                override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) { ttsEvent("word", utteranceId, start) }
            })
        }

        if (!isTv) loadInterstitialAd()
        // Rewarded ads are no longer preloaded: Google Play Families policy does not
        // allow rewarded / opt-in ads that block play for children, and the web
        // pages no longer ask for them (they load on demand only if ever called).

        enableEdgeToEdge()

        // Who was signed in last time (Google / guest), or "" -> login screen.
        authPrefs.edit().putString("mode", "guest").apply()
        authMode = "guest"

        // Admin-console settings: last saved copy now, fresh copy from Firebase next.
        applyConfig(AppConfig.load(this), fromNetwork = false)
        lifecycleScope.launch {
            AppConfig.refresh(this@MainActivity)?.let { applyConfig(it, fromNetwork = true) }
        }

        // ==================================================
        // BACK BUTTON -> WEBVIEW HISTORY OR QUIT CONFIRMATION
        // ==================================================
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (authMode.isEmpty() || !::webView.isInitialized) {
                        showExitDialog()
                        return
                    }
                    // The page decides first (games/kq-leaderboard.js window.kqBack):
                    // a step back inside the page, or the screen this page belongs to
                    // (game -> games list -> home), or the exit dialog on home.
                    // Pages without it (admin) use the plain history.
                    webView.evaluateJavascript(
                        "(function(){try{return !!(window.kqBack&&window.kqBack());}catch(e){return false;}})()"
                    ) { handled ->
                        if (handled == "true") return@evaluateJavascript
                        if (webView.canGoBack()) webView.goBack() else showExitDialog()
                    }
                }
            }
        )

        setContent {

            KidsQuizTheme {

                // ==================================================
                // NO-INTERNET STATE + LIVE CONNECTIVITY WATCH  (ADDED)
                // ==================================================
                var isConnected by remember { mutableStateOf(isNetworkAvailable()) }
                var reloadTrigger by remember { mutableStateOf(0) }

                DisposableEffect(Unit) {
                    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                    val callback = object : ConnectivityManager.NetworkCallback() {
                        override fun onAvailable(network: Network) {
                            isConnected = true
                            runOnUiThread { if (::webView.isInitialized) webView.settings.cacheMode = webCacheMode() }
                        }
                        override fun onLost(network: Network) {
                            isConnected = isNetworkAvailable()
                            runOnUiThread { if (::webView.isInitialized) webView.settings.cacheMode = webCacheMode() }
                        }
                    }
                    cm.registerNetworkCallback(NetworkRequest.Builder().build(), callback)
                    onDispose { cm.unregisterNetworkCallback(callback) }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {

                        // WEBVIEW AREA (or no-internet screen)
                        Box(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            if (!isConnected && !offlineAllowed) {
                                // Admin setting "offline play" is off: internet required.
                                NoInternetScreen(
                                    onRetry = {
                                        if (isNetworkAvailable()) {
                                            isConnected = true
                                            reloadTrigger++
                                        }
                                    }
                                )
                            } else {
                                key(reloadTrigger) {
                                    WebViewScreen(
                                        modifier =
                                            Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        // FIXED BOTTOM BANNER (not on the login screen)
                        // (switch on/off in Admin console -> App settings)
                        if (authMode.isNotEmpty() && bannerOn && !isTv) BannerAd()
                    }
                }
            }
        }
    }

    // ==================================================
    // NO INTERNET SCREEN  (ADDED)
    // ==================================================
    @Composable
    fun NoInternetScreen(onRetry: () -> Unit) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "📡", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No Internet Connection",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Please check your connection and try again.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onRetry) {
                    Text("Retry")
                }
            }
        }
    }

    // ==================================================
    // GOOGLE SIGN-IN (native)
    // silent = false: the "Sign in with Google" account chooser (login screen,
    //                 or the page's own sign-in button).
    // silent = true:  quietly get a fresh ID token for the account already
    //                 chosen (the page asks when its saved token is too old);
    //                 falls back to the chooser if that isn't possible.
    // On success the profile + ID token are saved, and the page signs in to
    // Firebase with the token -> the same account on the app and the web.
    // ==================================================
    private fun startGoogleSignIn(silent: Boolean = false) {
        sendToPage("window.onGoogleSignInCancelled && window.onGoogleSignInCancelled()")
    }

    // "Sign out" on the page: stay a guest, back to the start page.
    private fun signOutApp() {
        authPrefs.edit().clear().putString("mode", "guest").apply()
        webViewHandler.postDelayed({ if (::webView.isInitialized) webView.loadUrl(HOME_URL) }, 700)
    }
    private val webViewHandler by lazy { android.os.Handler(mainLooper) }

    // Session for the page (Android.getAuthSession): JSON string.
    private fun authSessionJson(): String {
        val o = JSONObject()
        val mode = authPrefs.getString("mode", "") ?: ""
        o.put("mode", mode)
        o.put("name", authPrefs.getString("name", "") ?: "")
        o.put("email", authPrefs.getString("email", "") ?: "")
        o.put("photo", authPrefs.getString("photo", "") ?: "")
        val at = authPrefs.getLong("tokenAt", 0L)
        val fresh = mode == "google" && System.currentTimeMillis() - at < TOKEN_FRESH_MS
        o.put("idToken", if (fresh) authPrefs.getString("idToken", "") ?: "" else "")
        o.put("v", 1)
        return o.toString()
    }

    private val HOME_URL = PartOfSite.SITE + PartOfSite.HOME

    /** A link to a page of the website that is not part of this app: stay in the app instead. */
    private fun keepInApp(url: String): Boolean {
        if (!url.startsWith(PartOfSite.SITE)) return false
        val target = PartOfSite.page(url)
        if (PartOfSite.allowed(target)) return false
        val here = PartOfSite.page(webView.url ?: "")
        when {
            // Back on the start page (the page sends us to the Kids Quiz home): ask to quit
            PartOfSite.isHome(here) -> showExitDialog()
            // a game link on a quiz page (search, daily plan): stay on this page
            PartOfSite.allowed(here) -> Toast.makeText(this, "Games are in our Kids Fun Games app", Toast.LENGTH_SHORT).show()
            else -> webView.loadUrl(HOME_URL)
        }
        return true
    }

    private fun sendToPage(js: String) {
        if (!::webView.isInitialized) return
        runOnUiThread { webView.evaluateJavascript(js, null) }
    }

    // ==================================================
    // READ ALOUD (Android.speak)
    // ==================================================
    // Only lines spoken with an id from Android.speakId (it starts with "u") are reported.
    private fun ttsEvent(kind: String, id: String?, at: Int) {
        if (id == null || !id.startsWith("u")) return
        val safe = id.filter { it.isLetterOrDigit() }.take(24)
        sendToPage("window.kqTtsEv && window.kqTtsEv('$kind','$safe',$at)")
    }

    // Voices for the app's languages (i18n.js). A language this phone has no voice for is read by nobody:
    // the page asks Android.ttsCan first, and shows the words without sound.
    private fun ttsLocale(lang: String?): Locale {
        val code = (lang ?: "").replace('_', '-').lowercase().substringBefore('-')
        val region = mapOf("hi" to "IN", "mr" to "IN", "bn" to "IN", "ta" to "IN", "te" to "IN", "gu" to "IN", "kn" to "IN",
            "es" to "MX", "pt" to "BR", "id" to "ID", "fil" to "PH", "ru" to "RU", "tr" to "TR", "vi" to "VN")[code] ?: return Locale.US
        return Locale(code, region)
    }

    private fun speakText(text: String?, lang: String?, rate: Float = 0.9f, pitch: Float = 1.0f, utteranceId: String = "kq") {
        if (!ttsReady || text.isNullOrBlank() || adOnScreen) return
        tts?.language = ttsLocale(lang)
        tts?.setSpeechRate(rate.coerceIn(0.5f, 1.6f))
        tts?.setPitch(pitch.coerceIn(0.5f, 2.0f))
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    // ==================================================
    // SHARE APP
    // ==================================================
    private fun shareApp(
        subject: String = "Kids Class Quiz",
        message: String? = null
    ) {

        val appPackageName = packageName

        val playStoreLink =
            "https://play.google.com/store/apps/details?id=$appPackageName"

        val instagramLink =
            "https://www.instagram.com/kidsgames_quiz?igsh=dHVkdWVtNnFleXV1"

        val previewLink =
            "https://mayankkhandelwal1991.github.io/kidsQuiz/share-preview.png"

        val defaultMessage =
            "🧠✨ Turn screen time into fun learning!\n\n" +
                    "🎮 Kids Class Quiz — Play, Learn & Grow\n" +
                    "Fun quizzes and mini-games made for curious kids.\n\n" +
                    "▶️ Get it on Google Play:\n$playStoreLink\n\n" +
                    "📸 Follow us on Instagram for fun updates:\n$instagramLink\n\n" +
                    "🖼️ App preview:\n$previewLink"

        val shareIntent =
            Intent(Intent.ACTION_SEND).apply {

                type = "text/plain"

                putExtra(
                    Intent.EXTRA_SUBJECT,
                    subject
                )

                putExtra(
                    Intent.EXTRA_TEXT,
                    message?.takeIf { it.isNotBlank() } ?: defaultMessage
                )
            }

        try {
            startActivity(
                Intent.createChooser(
                    shareIntent,
                    "Share via"
                )
            )
        } catch (e: ActivityNotFoundException) {
            // No app available to handle the share intent
        }
    }

    // ==================================================
    // RATE APP ON GOOGLE PLAY
    // ==================================================
    private fun rateApp() {

        val appPackageName = packageName

        try {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$appPackageName")
                ).apply {
                    setPackage("com.android.vending")
                }
            )
        } catch (e: ActivityNotFoundException) {

            // Play Store app not installed, fall back to browser
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "https://play.google.com/store/apps/details?id=$appPackageName"
                    )
                )
            )
        }
    }

    // ==================================================
    // NATIVE PLAY RATING (Google Play In-App Review)
    // The star-rating sheet appears inside the app - no trip to the Play Store.
    // The page decides WHEN (after N finished quizzes/games, set in the admin
    // console); Google decides whether it actually shows (it limits how often a
    // person sees it, and it never shows in a sideloaded/debug install).
    // ==================================================
    private val reviewManager by lazy { com.google.android.play.core.review.ReviewManagerFactory.create(this) }
    private var reviewInProgress = false

    private fun requestReview() {
        if (reviewInProgress) return
        reviewInProgress = true
        reviewManager.requestReviewFlow().addOnCompleteListener { req ->
            if (req.isSuccessful) {
                reviewManager.launchReviewFlow(this, req.result).addOnCompleteListener {
                    reviewInProgress = false
                    Log.d("KidsQuizReview", "review flow finished")
                    sendToPage("window.onReviewDone && window.onReviewDone()")
                }
            } else {
                reviewInProgress = false
                Log.w("KidsQuizReview", "requestReviewFlow failed", req.exception)
                // the page then shows its own "Rate us" card (kq-leaderboard.js rateCard)
                sendToPage("window.onReviewDone && window.onReviewDone('failed')")
            }
        }
    }

    // Older pages call showRatingPrompt(): use the native sheet now.
    private fun showRatingPrompt() = requestReview()

    // ==================================================
    // OPEN EXTERNAL URL  (ADDED)
    // Generic bridge used by Instagram, More Games, and any
    // other external link the web page wants to open.
    // ==================================================
    private fun openUrl(url: String?) {
        if (url.isNullOrBlank()) return

        // Instagram links get special handling so they open straight into the
        // Instagram app with no "choose an app" popup. Everything else just
        // opens normally (browser, or whatever app claims that link type).
        if (url.contains("instagram.com")) {
            openInstagramLink(url)
            return
        }

        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } catch (e: ActivityNotFoundException) {
            // No app (browser) available to handle this URL — ignore
        }
    }

    // ==================================================
    // OPEN INSTAGRAM (APP FIRST)
    // 1. Instagram app with the normal profile URL (what current Instagram
    //    versions handle), targeted with setPackage -> no "choose an app" popup
    // 2. Instagram's own scheme: instagram://user?username=<name>
    // 3. Not installed: the profile in the browser (not the Play Store page
    //    for Instagram — people want to see our profile, not install an app)
    // ==================================================
    private fun openInstagramLink(url: String) {
        val username = Uri.parse(url).pathSegments
            .firstOrNull { it.isNotBlank() && it != "_u" }
            ?.trim()
        val profileUrl = if (!username.isNullOrBlank())
            "https://www.instagram.com/$username/" else url

        val attempts = mutableListOf(
            Intent(Intent.ACTION_VIEW, Uri.parse(profileUrl)).setPackage("com.instagram.android")
        )
        if (!username.isNullOrBlank()) {
            attempts.add(
                Intent(Intent.ACTION_VIEW, Uri.parse("instagram://user?username=$username"))
                    .setPackage("com.instagram.android")
            )
        }
        for (intent in attempts) {
            try {
                startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (e: ActivityNotFoundException) {
                // try the next way
            } catch (e: SecurityException) {
                // try the next way
            }
        }

        // Instagram not installed (or can't take the link): profile in the browser.
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(profileUrl)).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } catch (e: ActivityNotFoundException) {
            openInstagramOnPlayStore()
        }
    }

    // ==================================================
    // OPEN INSTAGRAM ON PLAY STORE  (ADDED)
    // Called when the Instagram app isn't installed. Tries the
    // Play Store app first (market://), falls back to the Play
    // Store web page if the Play Store app itself is unavailable.
    // ==================================================
    private fun openInstagramOnPlayStore() {
        try {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=com.instagram.android")
                ).apply {
                    setPackage("com.android.vending")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } catch (e: ActivityNotFoundException) {
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=com.instagram.android")
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            } catch (e2: ActivityNotFoundException) {
                // Nothing can handle it — give up silently
            }
        }
    }

    // ==================================================
    // EXIT CONFIRMATION DIALOG
    // ==================================================
    // Promotions from the admin console (Promotions page -> Firebase config/promo): children's apps only.
    @Volatile private var promoFeed: PromoFeed.Feed? = null

    private fun loadPromo() {
        promoFeed = PromoFeed.cached(this, packageName, kidsHost = true, builtIn = emptyList())
        Thread { PromoFeed.load(this, packageName, kidsHost = true, builtIn = emptyList()).let { promoFeed = it } }.start()
    }

    private fun showExitDialog() {
        val promo = promoFeed?.takeIf { it.places.exit }?.items?.randomOrNull()
        val b = AlertDialog.Builder(this)
            .setTitle("Quit App")
            .setMessage(
                if (promo == null) "Are you sure you want to close the app?"
                else "Are you sure you want to close the app?\n\nBefore you go, try our free game ${promo.emoji} ${promo.name}: ${promo.line} (advert)"
            )
            .setCancelable(true)
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
                // do nothing, just close the dialog
            }
        if (promo != null) b.setNeutralButton("${promo.emoji} Get it") { dialog, _ ->
            dialog.dismiss()
            parentGate { openUrl("https://play.google.com/store/apps/details?id=${promo.pkg}") }
        }
        b.show()
    }

    /** Families policy: links out of the app first ask a sum a young child cannot do. */
    private fun parentGate(onPass: () -> Unit) {
        val a = (6..9).random(); val c = (13..19).random()
        val input = android.widget.EditText(this).apply { inputType = android.text.InputType.TYPE_CLASS_NUMBER; hint = "?" }
        AlertDialog.Builder(this)
            .setTitle("For grown-ups")
            .setMessage("Please ask a parent: what is $a × $c?")
            .setView(input)
            .setPositiveButton("OK") { d, _ -> d.dismiss(); if (input.text.toString().trim() == (a * c).toString()) onPass() }
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .show()
    }

    // ==================================================
    // WEBVIEW
    // ==================================================
    @SuppressLint("SetJavaScriptEnabled")
    @Composable
    fun WebViewScreen(
        modifier: Modifier = Modifier
    ) {

        AndroidView(
            modifier = modifier,

            factory = { context ->

                webView = WebView(context).apply {

                    layoutParams =
                        android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )

                    webViewClient =
                        object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                request: android.webkit.WebResourceRequest
                            ): Boolean {
                                val url = request.url.toString()

                                // "intent://" links (used by Instagram and many other
                                // sites to deep-link into their app) can't be loaded
                                // as a normal page — translate them into a real
                                // Android Intent instead of letting the WebView try
                                // and fail with ERR_UNKNOWN_URL_SCHEME.
                                if (url.startsWith("intent://")) {
                                    try {
                                        val intent = Intent.parseUri(
                                            url,
                                            Intent.URI_INTENT_SCHEME
                                        )
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        startActivity(intent)
                                    } catch (e: Exception) {
                                        // No app can handle it — stay put, ignore
                                    }
                                    return true
                                }

                                // Any other non-http(s) scheme (market:, tel:,
                                // mailto:, whatsapp:, upi:, etc.) — hand it to the
                                // system instead of letting the WebView load it.
                                if (!url.startsWith("http://") &&
                                    !url.startsWith("https://")
                                ) {
                                    try {
                                        startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                        )
                                    } catch (e: ActivityNotFoundException) {
                                        // No app installed to handle it — ignore
                                    }
                                    return true
                                }

                                if (keepInApp(url)) return true

                                // Normal http/https — let the WebView load it as usual.
                                return false
                            }

                            override fun onPageFinished(view: WebView, url: String) {
                                super.onPageFinished(view, url)
                                if (url.startsWith(PartOfSite.SITE)) view.evaluateJavascript(PartOfSite.SCRIPT, null)
                            }
                        }

                    webChromeClient =
                        WebChromeClient()

                    settings.apply {

                        javaScriptEnabled =
                            true

                        domStorageEnabled =
                            true

                        databaseEnabled =
                            true

                        javaScriptCanOpenWindowsAutomatically =
                            true

                        loadWithOverviewMode =
                            true

                        useWideViewPort =
                            true

                        setSupportZoom(false)

                        builtInZoomControls =
                            false

                        displayZoomControls =
                            false

                        allowFileAccess =
                            true

                        allowContentAccess =
                            true

                        mixedContentMode =
                            WebSettings.MIXED_CONTENT_NEVER_ALLOW

                        mediaPlaybackRequiresUserGesture =
                            false

                        // Offline play (admin setting): load saved pages when there's no internet
                        cacheMode =
                            webCacheMode()
                    }

                    // ======================
                    // SCROLL FIX
                    // ======================
                    isVerticalScrollBarEnabled =
                        true

                    isHorizontalScrollBarEnabled =
                        false

                    overScrollMode =
                        WebView.OVER_SCROLL_ALWAYS

                    scrollBarStyle =
                        WebView.SCROLLBARS_OUTSIDE_OVERLAY

                    isFocusable = true
                    isFocusableInTouchMode =
                        true

                    // MAIN FIX
                    setOnTouchListener { v, _ ->

                        v.parent
                            .requestDisallowInterceptTouchEvent(
                                true
                            )

                        false
                    }

                    setLayerType(
                        WebView.LAYER_TYPE_HARDWARE,
                        null
                    )

                    // JS Interface
                    addJavascriptInterface(
                        WebAppInterface(),
                        "Android"
                    )
                    // Hide the other part of the website before the page draws.
                    if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DOCUMENT_START_SCRIPT))
                        androidx.webkit.WebViewCompat.addDocumentStartJavaScript(this, PartOfSite.SCRIPT, setOf("https://mayankkhandelwal1991.github.io"))

                    loadUrl(
                        HOME_URL
                    )
                }

                webView
            }
        )
    }

    // ==================================================
    // BANNER
    // ==================================================
    // Takes space only once an ad is actually showing; with no ad (no fill,
    // offline, error) the WebView uses the full height — no blank white strip.
    @Composable
    fun BannerAd() {

        var adShown by remember { mutableStateOf(false) }
        val handler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
        var adViewRef by remember { mutableStateOf<AdView?>(null) }

        // Free the banner when it leaves the screen (banner switched off, sign-out).
        DisposableEffect(Unit) {
            onDispose { handler.removeCallbacksAndMessages(null); adViewRef?.destroy() }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (adShown) Modifier.wrapContentHeight() else Modifier.height(0.dp)),

            factory = { context ->

                AdView(context).apply {
                    adViewRef = this

                    // Anchored adaptive banner: full screen width, height chosen by
                    // Google for this phone. Fills better than the fixed 320x50.
                    val dm = context.resources.displayMetrics
                    setAdSize(
                        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                            context, (dm.widthPixels / dm.density).toInt()
                        )
                    )

                    adUnitId =
                        bannerAdId

                    var fails = 0
                    val retry = Runnable { loadAd(AdRequest.Builder().build()) }

                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            adShown = true
                            fails = 0
                            noteAd("banner", null)
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            // A failed refresh keeps the previous ad on screen.
                            // Until one has loaded, try again: 30 s, 60 s, 2 min ...
                            // up to 5 min (kids-safe ads often have no fill at first).
                            noteAd("banner", error)
                            if (!adShown) {
                                fails++
                                val wait = minOf(300_000L, 30_000L shl minOf(fails - 1, 4))
                                handler.removeCallbacks(retry)
                                handler.postDelayed(retry, wait)
                            }
                        }
                    }

                    loadAd(
                        AdRequest.Builder()
                            .build()
                    )
                }
            }
        )
    }

    // ==================================================
    // JS INTERFACE
    // ==================================================
    inner class WebAppInterface {

        // Returns true when an ad is really going to be shown, so the page only
        // counts an ad break that happened (no ad ready = try again next time).
        @JavascriptInterface
        fun showAd(type: String): Boolean {
            if (isTv) return false   // no ads on TV

            val t = type.lowercase().trim()
            val ready = when (t) {
                "interstitial" -> interstitialReady()
                "reward" -> rewardedAd != null || rewardedInterstitialAd != null
                "reward_interstitial" -> rewardedInterstitialAd != null
                else -> false
            }

            runOnUiThread {

                when (
                    type.lowercase().trim()
                ) {

                    "interstitial" ->
                        showInterstitialAd()

                    "reward" ->
                        showRewardedAd()

                    "reward_interstitial" ->
                        showRewardedInterstitialAd()

                    else ->
                        webView.evaluateJavascript(
                            "onAdClosed('$type')",
                            null
                        )
                }
            }
            return ready
        }

        // ==================================================
        // GOOGLE SIGN-IN  (ADDED)
        // The page calls Android.googleSignIn() (via KQ.signIn)
        // when the user taps "Sign in with Google".
        // Usage in JS:  Android.googleSignIn();
        // ==================================================
        @JavascriptInterface
        fun googleSignIn() {
            runOnUiThread {
                startGoogleSignIn()
            }
        }

        // Clears the remembered Google account (so the chooser shows
        // again next time). Called from the page's Sign out button.
        // Usage in JS:  Android.googleSignOut();
        @JavascriptInterface
        fun googleSignOut() {
            runOnUiThread { signOutApp() }
        }

        // The app's login (from the native login screen) for the page:
        // {"mode":"google"|"guest"|"","name","email","photo","idToken"}.
        // idToken is "" when it's too old -> call refreshGoogleToken().
        // Usage in JS:  JSON.parse(Android.getAuthSession())
        @JavascriptInterface
        fun getAuthSession(): String = authSessionJson()

        // Settings from the admin console (last saved copy; works offline).
        // Usage in JS:  JSON.parse(Android.getAppConfig())
        @JavascriptInterface
        fun getAppConfig(): String = AppConfig.raw(this@MainActivity)

        // Player's country for the leaderboard flag (ISO code like "IN"):
        // SIM country, then mobile network country. No permission or location
        // needed. Returns "" otherwise - the page then uses the device time zone
        // (the phone's language setting is often en-US even in India).
        // Usage in JS:  Android.getCountry()
        @JavascriptInterface
        fun getCountry(): String {
            return try {
                val tm = getSystemService(Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager
                listOf(tm?.simCountryIso, tm?.networkCountryIso)
                    .map { (it ?: "").trim().uppercase(Locale.ROOT) }
                    .firstOrNull { it.length == 2 } ?: ""
            } catch (e: Exception) { "" }
        }

        // Usage in JS:  Android.isOnline()
        @JavascriptInterface
        fun isOnline(): Boolean = isNetworkAvailable()

        // Share a picture made by the page (data:image/png;base64,...) with
        // the Android share sheet (WhatsApp, Instagram, ...).
        // Usage in JS:  Android.shareImage(canvas.toDataURL('image/png'), 'text')
        @JavascriptInterface
        fun shareImage(dataUrl: String?, text: String?) {
            runOnUiThread { this@MainActivity.shareImage(dataUrl, text) }
        }

        // Get a fresh Google ID token for the signed-in account; it comes
        // back through window.onGoogleIdToken(token, true).
        // Usage in JS:  Android.refreshGoogleToken();
        @JavascriptInterface
        fun refreshGoogleToken() {
            runOnUiThread { startGoogleSignIn(silent = true) }
        }

        // The web page only shows "Sign in with Google" inside the app when
        // this returns true (older app builds had a broken sign-in bridge).
        // Usage in JS:  Android.isGoogleSignInReady();
        @JavascriptInterface
        fun isGoogleSignInReady(): Boolean = false

        // Read text aloud with the device voice.
        // Usage in JS:  Android.speak("Well done!", "en");
        @JavascriptInterface
        fun speak(text: String?, lang: String?) {
            runOnUiThread { speakText(text, lang) }
        }

        // Does this phone have a voice for this language? Usage in JS:  Android.ttsCan("ta-IN");
        @JavascriptInterface
        fun ttsCan(lang: String?): Boolean = try {
            ttsReady && (tts?.isLanguageAvailable(ttsLocale(lang)) ?: TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
        } catch (e: Exception) { false }

        // Read aloud with a speed and pitch (story characters: a deep lion, a squeaky mouse).
        // Usage in JS:  Android.speakEx("Hello!", "en-US", "0.9", "1.4");
        @JavascriptInterface
        fun speakEx(text: String?, lang: String?, rate: String?, pitch: String?) {
            val r = rate?.toFloatOrNull() ?: 0.9f
            val p = pitch?.toFloatOrNull() ?: 1.0f
            runOnUiThread { speakText(text, lang, r, p) }
        }

        // Like speakEx, and the page hears back through window.kqTtsEv(kind, id, charIndex):
        // 'start', 'word' (each word, Android 8+ voices that report it) and 'done'.
        // Usage in JS:  Android.speakId("Hello!", "en-US", "0.9", "1.4", "u12");
        @JavascriptInterface
        fun speakId(text: String?, lang: String?, rate: String?, pitch: String?, id: String?) {
            val r = rate?.toFloatOrNull() ?: 0.9f
            val p = pitch?.toFloatOrNull() ?: 1.0f
            val u = "u" + (id ?: "").filter { it.isLetterOrDigit() }.take(20)
            runOnUiThread { speakText(text, lang, r, p, u) }
        }

        // Push notifications: subscribe to these topics (JSON array) and hand the page this
        // phone's token (window.onPushToken) so the admin can message selected players.
        // enabled=false (parent switched notifications off): no topics, nothing shown.
        // Usage in JS:  Android.pushRegister('["all","class_1"]', true)
        @JavascriptInterface
        fun pushRegister(topicsJson: String?, enabled: Boolean) {
            val list = mutableListOf<String>()
            try { val arr = org.json.JSONArray(topicsJson ?: "[]"); for (i in 0 until minOf(arr.length(), 30)) list.add(arr.optString(i)) } catch (e: Exception) { }
            // no push notifications in this app
        }

        /** class.js: the teacher classes this child is in, with the newest test already seen.
         *  The phone checks them every few hours and shows "New test from …" (ClassWatch). */
        @JavascriptInterface
        fun watchClasses(json: String?) {
        }

        // What to open after a notification tap, once ("report" or ""). Usage: Android.consumeLaunchAction()
        @JavascriptInterface
        fun consumeLaunchAction(): String { val a = launchAction; launchAction = ""; return a }

        // The tapped notification's id, once ("" if none). Usage: Android.consumePushOpen()
        @JavascriptInterface
        fun consumePushOpen(): String { val n = pushOpen; pushOpen = ""; return n }

        // Stop the read-aloud voice now (stories, ads).
        // Usage in JS:  Android.stopSpeaking();
        @JavascriptInterface
        fun stopSpeaking() {
            runOnUiThread { tts?.stop() }
        }

        // ==================================================
        // Call this from your web JS to show the
        // "close app?" confirmation popup on demand.
        // Usage in JS:  Android.showExitConfirmation();
        // ==================================================
        @JavascriptInterface
        fun showExitConfirmation() {
            runOnUiThread {
                showExitDialog()
            }
        }

        // ==================================================
        // Call this from your web JS to open the native
        // share sheet for this app.
        // Usage in JS: Android.shareAppContent(title, message);
        // The no-argument method remains for older pages.
        // ==================================================
        @JavascriptInterface
        fun shareApp() {
            runOnUiThread {
                this@MainActivity.shareApp()
            }
        }

        @JavascriptInterface
        fun shareAppContent(title: String?, message: String?) {
            runOnUiThread {
                this@MainActivity.shareApp(
                    subject = title?.takeIf { it.isNotBlank() } ?: "Kids Class Quiz",
                    message = message
                )
            }
        }

        // ==================================================
        // Call this from your web JS to open this app's
        // Google Play listing so the user can rate it.
        // Usage in JS:  Android.rateApp();
        // ==================================================
        @JavascriptInterface
        fun rateApp() {
            runOnUiThread {
                this@MainActivity.rateApp()
            }
        }

        @JavascriptInterface
        fun showRatingPrompt() {
            runOnUiThread {
                this@MainActivity.showRatingPrompt()
            }
        }

        // Coins: "watch a video to play". Rewarded video, else rewarded
        // interstitial; answer comes back via window.onRewardResult(id, status).
        // Usage in JS:  Android.showRewardFor('abc123')
        @JavascriptInterface
        fun showRewardFor(id: String?) {
            runOnUiThread { this@MainActivity.showRewardFor(id) }
        }

        // Is a rewarded video (or rewarded interstitial) ready right now?
        // Usage in JS:  Android.isRewardReady()
        @JavascriptInterface
        fun isRewardReady(): Boolean = rewardedAd != null || rewardedInterstitialAd != null

        // Ad networks (AdMob mediation adapters) and whether each one started.
        // Usage in JS:  JSON.parse(Android.getAdNetworks())
        //   -> { "<adapter class>": { state: "READY" | "NOT_READY", ms, info } }
        @JavascriptInterface
        fun getAdNetworks(): String = adNetworkStatus

        // AdMob test device ID of this phone. Usage in JS:  Android.getTestDeviceId()
        @JavascriptInterface
        fun getTestDeviceId(): String = testDeviceId

        // App version + device for the admin console (saved with each session).
        // Usage in JS:  JSON.parse(Android.getAppInfo())
        //   -> { vn: "1.0.16", vc: 18, maker, model, os: "13", sdk: 33, tv: false, store: "com.android.vending" }
        @JavascriptInterface
        fun getAppInfo(): String = try {
            val pi = packageManager.getPackageInfo(packageName, 0)
            val store = try {
                if (Build.VERSION.SDK_INT >= 30) packageManager.getInstallSourceInfo(packageName).installingPackageName
                else @Suppress("DEPRECATION") packageManager.getInstallerPackageName(packageName)
            } catch (e: Exception) { null }
            val ui = getSystemService(android.content.Context.UI_MODE_SERVICE) as? android.app.UiModeManager
            JSONObject()
                .put("vn", pi.versionName ?: "")
                .put("vc", installedVersionCode())
                .put("maker", Build.MANUFACTURER.replaceFirstChar { it.uppercase() })
                .put("model", Build.MODEL ?: "")
                .put("os", Build.VERSION.RELEASE ?: "")
                .put("sdk", Build.VERSION.SDK_INT)
                .put("tv", ui?.currentModeType == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION)
                .put("store", store ?: "")
                .toString()
        } catch (e: Exception) { "{}" }

        // Weekly report for parents (Sunday 18:00 notification).
        // Usage in JS:  Android.setWeeklyReport(title, text, "<end of week, ms>")
        @JavascriptInterface
        fun setWeeklyReport(title: String?, text: String?, until: String?) {
        }

        // Share plain text (league class code). Usage in JS:  Android.shareText(text)
        @JavascriptInterface
        fun shareText(text: String?) {
            if (text.isNullOrBlank()) return
            runOnUiThread {
                try {
                    startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Share"))
                } catch (e: Exception) { }
            }
        }

        // Last load result per ad type: { banner: "<ms>|loaded" | "<ms>|error 3: No fill [..]", ... }
        // Usage in JS:  JSON.parse(Android.getAdLoadStatus())
        @JavascriptInterface
        fun getAdLoadStatus(): String = JSONObject(adLoadStatus as Map<*, *>).toString()

        // Google's Ad Inspector: every ad unit, its mediation networks and test
        // requests. Opens only on an AdMob test device (AdMob -> Settings ->
        // Test devices). Usage in JS:  Android.openAdInspector()
        @JavascriptInterface
        fun openAdInspector() {
            runOnUiThread {
                MobileAds.openAdInspector(this@MainActivity) { err ->
                    if (err != null) {
                        Log.d("KidsQuizAds", "Ad Inspector: ${err.code} ${err.message}")
                        Toast.makeText(this@MainActivity, "Ad Inspector: " + err.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        // Native Play rating sheet (In-App Review).
        // Usage in JS:  Android.requestReview();
        @JavascriptInterface
        fun requestReview() {
            runOnUiThread { this@MainActivity.requestReview() }
        }

        // ==================================================
        // OPEN EXTERNAL URL  (ADDED)
        // Generic bridge for Instagram, More Games, or any
        // other external link. Opens in the default browser
        // (or a matching installed app, e.g. Instagram) via
        // a standard ACTION_VIEW intent.
        // Usage in JS:  Android.openUrl("https://...");
        // ==================================================
        @JavascriptInterface
        fun openUrl(url: String?) {
            runOnUiThread {
                this@MainActivity.openUrl(url)
            }
        }

        // Convenience wrapper matching quiz-shared.js's moreGames().
        // Usage in JS:  Android.moreGames();
        @JavascriptInterface
        fun moreGames() {
            runOnUiThread {
                this@MainActivity.openUrl(
                    "https://play.google.com/store/apps/developer?id=Mayank+Logic"
                )
            }
        }
    }

    // ==================================================
    // INTERSTITIAL
    // ==================================================
    private fun loadInterstitialAd() {

        if (isTv || interstitialLoading) return
        interstitialLoading = true
        InterstitialAd.load(
            this,
            interstitialAdId,
            AdRequest.Builder().build(),

            object :
                InterstitialAdLoadCallback() {

                override fun onAdLoaded(
                    ad: InterstitialAd
                ) {
                    interstitialAd = ad
                    interstitialLoadedAt = System.currentTimeMillis()
                    interstitialLoading = false
                    noteAd("interstitial", null)
                }

                override fun
                        onAdFailedToLoad(
                    error: LoadAdError
                ) {
                    interstitialAd = null
                    interstitialLoading = false
                    noteAd("interstitial", error)
                }
            }
        )
    }

    private fun showInterstitialAd() {

        // None loaded, or too old to show (AdMob ads expire): drop it and load a new one.
        if (!interstitialReady()) {
            interstitialAd = null
            loadInterstitialAd()
            return
        }

        val ad = interstitialAd ?: return
        ad.fullScreenContentCallback =
            object :
                FullScreenContentCallback() {

                override fun onAdShowedFullScreenContent() {
                    adOnScreen = true
                    tts?.stop()
                }

                override fun
                        onAdDismissedFullScreenContent() {

                    adOnScreen = false
                    interstitialAd = null
                    loadInterstitialAd()

                    webView
                        .evaluateJavascript(
                            "onAdClosed('interstitial')",
                            null
                        )
                }

                // Could not be shown (expired, app in background ...): never keep a
                // broken ad - drop it and load a fresh one so the next break works.
                override fun
                        onAdFailedToShowFullScreenContent(error: AdError) {

                    Log.w("KidsQuizAds", "interstitial failed to show: ${error.code} ${error.message}")
                    adOnScreen = false
                    interstitialAd = null
                    loadInterstitialAd()
                    // the page is waiting for the ad to finish: let it carry on
                    webView.evaluateJavascript("onAdClosed('interstitial')", null)
                }
            }

        ad.show(this)
    }

    // ==================================================
    // REWARDED
    // ==================================================
    private fun loadRewardedAd() {

        RewardedAd.load(
            this,
            rewardedAdId,
            AdRequest.Builder().build(),

            object :
                RewardedAdLoadCallback() {

                override fun onAdLoaded(
                    ad: RewardedAd
                ) {
                    rewardedAd = ad
                    noteAd("rewarded", null)
                }

                override fun
                        onAdFailedToLoad(
                    error: LoadAdError
                ) {
                    rewardedAd = null
                    noteAd("rewarded", error)
                }
            }
        )
    }

    // ==================================================
    // "WATCH A VIDEO TO PLAY" (coins feature)
    // Rewarded video first; if none is ready, the rewarded interstitial.
    // Tells the page how it went: window.onRewardResult(id, status)
    //   status: "earned" (watched to the end), "closed" (closed early),
    //           "none" (no ad available right now)
    // ==================================================
    private fun showRewardFor(id: String?) {
        val token = (id ?: "").replace(Regex("[^A-Za-z0-9_-]"), "").take(40)
        var earned = false
        fun report(status: String) = sendToPage("window.onRewardResult && window.onRewardResult('$token','$status')")
        fun reload() {
            if (rewardedAd == null) loadRewardedAd()
            if (rewardedInterstitialAd == null) loadRewardedInterstitialAd()
        }
        val callback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { report(if (earned) "earned" else "closed"); reload() }
            override fun onAdFailedToShowFullScreenContent(error: AdError) { report("none"); reload() }
        }
        val r = rewardedAd
        if (r != null) {
            rewardedAd = null
            r.fullScreenContentCallback = callback
            r.show(this) { earned = true }
            return
        }
        val ri = rewardedInterstitialAd
        if (ri != null) {
            rewardedInterstitialAd = null
            ri.fullScreenContentCallback = callback
            ri.show(this) { earned = true }
            return
        }
        reload()
        report("none")
    }

    private fun showRewardedAd() {

        if (rewardedAd == null) {
            loadRewardedAd()
            return
        }

        rewardedAd
            ?.fullScreenContentCallback =
            object :
                FullScreenContentCallback() {

                override fun
                        onAdDismissedFullScreenContent() {

                    rewardedAd =
                        null

                    loadRewardedAd()

                    webView
                        .evaluateJavascript(
                            "onAdClosed('reward')",
                            null
                        )
                }
            }

        rewardedAd?.show(this) {

            webView
                .evaluateJavascript(
                    "onRewardEarned('${it.type}','${it.amount}')",
                    null
                )
        }
    }

    // ==================================================
    // REWARDED INTERSTITIAL
    // ==================================================
    private fun loadRewardedInterstitialAd() {

        RewardedInterstitialAd.load(
            this,
            rewardedInterstitialAdId,
            AdRequest.Builder().build(),

            object :
                RewardedInterstitialAdLoadCallback() {

                override fun onAdLoaded(
                    ad:
                    RewardedInterstitialAd
                ) {
                    rewardedInterstitialAd =
                        ad
                    noteAd("rewarded_interstitial", null)
                }

                override fun
                        onAdFailedToLoad(
                    error: LoadAdError
                ) {
                    rewardedInterstitialAd =
                        null
                    noteAd("rewarded_interstitial", error)
                }
            }
        )
    }

    private fun
            showRewardedInterstitialAd() {

        if (
            rewardedInterstitialAd
            == null
        ) {
            loadRewardedInterstitialAd()
            return
        }

        rewardedInterstitialAd
            ?.fullScreenContentCallback =
            object :
                FullScreenContentCallback() {

                override fun
                        onAdDismissedFullScreenContent() {

                    rewardedInterstitialAd =
                        null

                    loadRewardedInterstitialAd()

                    webView
                        .evaluateJavascript(
                            "onAdClosed('reward_interstitial')",
                            null
                        )
                }
            }

        rewardedInterstitialAd
            ?.show(this) {

                webView
                    .evaluateJavascript(
                        "onRewardEarned('${it.type}','${it.amount}')",
                        null
                    )
            }
    }
}