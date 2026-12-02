package com.mayank.udhaaros.di

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.mayank.udhaaros.BuildConfig
import com.mayank.udhaaros.data.firebase.FirebaseAuthRepository
import com.mayank.udhaaros.data.firebase.FirestoreLedgerRepository
import com.mayank.udhaaros.data.firebase.FirestoreProfileRepository
import com.mayank.udhaaros.data.prefs.AppPreferences
import com.mayank.udhaaros.data.repo.AuthRepository
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.data.repo.ProfileRepository

/** Manual dependency container (keeps the app free of a DI framework). */
class AppContainer(context: Context) {

    val firebaseApp: FirebaseApp = initFirebase(context)
    val auth: FirebaseAuth = FirebaseAuth.getInstance(firebaseApp)
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(firebaseApp)

    init {
        if (BuildConfig.USE_FIREBASE_EMULATOR) {
            val host = BuildConfig.FIREBASE_EMULATOR_HOST
            Log.w(TAG, "Using Firebase Local Emulator Suite at $host (debug only)")
            auth.useEmulator(host, 9099)
            // The Auth emulator issues OTPs without SMS; skip reCAPTCHA/Play Integrity there only.
            auth.firebaseAuthSettings.setAppVerificationDisabledForTesting(true)
            firestore.useEmulator(host, 8080)
        }
        firestore.firestoreSettings = firestoreSettings {
            // Offline-first: entries are saved locally and synced when online.
            setLocalCacheSettings(PersistentCacheSettings.newBuilder().setSizeBytes(50L * 1024 * 1024).build())
        }
        val collect = !BuildConfig.DEBUG
        runCatching { FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = collect }
        runCatching { FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(collect) }
    }

    val authRepository: AuthRepository = FirebaseAuthRepository(auth)
    val profileRepository: ProfileRepository = FirestoreProfileRepository(firestore)
    val ledgerRepository: LedgerRepository = FirestoreLedgerRepository(firestore) { auth.currentUser?.uid }
    val preferences = AppPreferences(context)

    private fun initFirebase(context: Context): FirebaseApp {
        FirebaseApp.getApps(context).firstOrNull()?.let { return it }
        // No google-services.json: only valid for emulator-backed debug builds.
        check(BuildConfig.USE_FIREBASE_EMULATOR) { "Firebase is not configured (google-services.json missing)" }
        val options = FirebaseOptions.Builder()
            .setProjectId(DEMO_PROJECT)
            .setApplicationId("1:000000000000:android:0000000000000000")
            .setApiKey("demo-api-key-emulator-only")
            .build()
        return FirebaseApp.initializeApp(context, options)
    }

    companion object {
        private const val TAG = "UdhaarOS"
        const val DEMO_PROJECT = "demo-udhaaros"
    }
}
