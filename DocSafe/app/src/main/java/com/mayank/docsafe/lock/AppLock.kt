package com.mayank.docsafe.lock

import android.content.Context
import android.os.SystemClock
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Optional app lock using the phone's own fingerprint, face or screen lock (PIN / pattern / password).
 * DocSafe never sees or stores the PIN or fingerprint. Locks when the app starts and after it has been
 * in the background for more than [RELOCK_MS].
 */
class AppLock(private val context: Context) {
    private val prefs = context.getSharedPreferences("app_lock", Context.MODE_PRIVATE)
    private val _enabled = MutableStateFlow(prefs.getBoolean(KEY, false))
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()
    private val _locked = MutableStateFlow(_enabled.value)
    val locked: StateFlow<Boolean> = _locked.asStateFlow()
    private var backgroundAt = 0L

    init {
        // A restored backup can carry "on" to a phone without a screen lock: never lock the user out.
        if (_enabled.value && !available()) setEnabled(false)
    }

    /** True when the phone has a screen lock or biometrics set up. */
    fun available(): Boolean =
        BiometricManager.from(context).canAuthenticate(BIOMETRIC_WEAK or DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS

    fun setEnabled(on: Boolean) {
        prefs.edit().putBoolean(KEY, on).apply()
        _enabled.value = on
        if (!on) _locked.value = false
    }

    fun onBackground() { backgroundAt = SystemClock.elapsedRealtime() }

    fun onForeground() {
        if (_enabled.value && backgroundAt > 0 && SystemClock.elapsedRealtime() - backgroundAt > RELOCK_MS) _locked.value = true
        backgroundAt = 0
    }

    /** Asks for fingerprint / face / screen lock; calls [onSuccess] when it passes. */
    fun authenticate(activity: FragmentActivity, title: String, onSuccess: () -> Unit) {
        val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { onSuccess() }
        })
        prompt.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle(title).setAllowedAuthenticators(BIOMETRIC_WEAK or DEVICE_CREDENTIAL).build())
    }

    fun unlock() { _locked.value = false }

    private companion object {
        const val KEY = "enabled"
        const val RELOCK_MS = 60_000L
    }
}
