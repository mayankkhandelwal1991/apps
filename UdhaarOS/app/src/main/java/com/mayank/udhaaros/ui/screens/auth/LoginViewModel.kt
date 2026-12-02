package com.mayank.udhaaros.ui.screens.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mayank.udhaaros.data.repo.AuthException
import com.mayank.udhaaros.data.repo.AuthRepository
import com.mayank.udhaaros.data.repo.OtpEvent
import com.mayank.udhaaros.domain.Validators
import com.mayank.udhaaros.util.toMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val phone: String = "",
    val phoneErrorRes: Int? = null,
    val step: Step = Step.PHONE,
    val sending: Boolean = false,
    val code: String = "",
    val verifying: Boolean = false,
    val resendSeconds: Int = 0,
    val errorRes: Int? = null,
    val signedIn: Boolean = false,
    val googleLoading: Boolean = false,
) {
    enum class Step { PHONE, CODE }
    val e164: String? get() = Validators.toE164India(phone)
}

/**
 * Phone OTP login. Also used for re-verification before account deletion
 * ([reauthMode] = true), where the code re-authenticates the current user.
 */
class LoginViewModel(private val auth: AuthRepository, private val reauthMode: Boolean = false) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private var verificationId: String? = null
    private var resendToken: Any? = null
    private var otpJob: Job? = null
    private var timerJob: Job? = null

    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v.filter { c -> c.isDigit() }.take(10), phoneErrorRes = null, errorRes = null) }
    fun onCodeChange(v: String) = _state.update { it.copy(code = v.filter { c -> c.isDigit() }.take(6), errorRes = null) }
    fun changeNumber() { otpJob?.cancel(); timerJob?.cancel(); _state.update { it.copy(step = LoginUiState.Step.PHONE, code = "", errorRes = null, sending = false) } }

    fun prefillPhone(phone: String) = onPhoneChange(Validators.normalizeIndianMobile(phone) ?: phone)

    fun sendOtp(activity: Activity, resend: Boolean = false) {
        val e164 = _state.value.e164
        if (e164 == null) { _state.update { it.copy(phoneErrorRes = com.mayank.udhaaros.R.string.val_phone) }; return }
        otpJob?.cancel()
        _state.update { it.copy(sending = true, errorRes = null) }
        otpJob = viewModelScope.launch {
            auth.sendOtp(activity, e164, if (resend) resendToken else null).collect { ev ->
                when (ev) {
                    is OtpEvent.CodeSent -> {
                        verificationId = ev.verificationId
                        resendToken = ev.resendToken
                        _state.update { it.copy(sending = false, step = LoginUiState.Step.CODE) }
                        startTimer()
                    }
                    OtpEvent.AutoVerified -> _state.update { it.copy(sending = false, verifying = false, signedIn = true) }
                    is OtpEvent.Failed -> _state.update { it.copy(sending = false, verifying = false, errorRes = ev.error.toMessageRes()) }
                }
            }
        }
    }

    fun verify() {
        val id = verificationId ?: return
        val code = _state.value.code
        if (code.length != 6) { _state.update { it.copy(errorRes = com.mayank.udhaaros.R.string.auth_err_invalid_code) }; return }
        _state.update { it.copy(verifying = true, errorRes = null) }
        viewModelScope.launch {
            try {
                if (reauthMode) auth.reauthenticate(id, code) else auth.verifyOtp(id, code)
                _state.update { it.copy(verifying = false, signedIn = true) }
            } catch (e: AuthException) {
                _state.update { it.copy(verifying = false, errorRes = e.error.toMessageRes()) }
            } catch (e: Exception) {
                _state.update { it.copy(verifying = false, errorRes = e.toMessageRes()) }
            }
        }
    }

    /** Google sign-in: the screen shows the account picker and hands the result here. */
    fun onGoogleStarted() = _state.update { it.copy(googleLoading = true, errorRes = null) }

    fun onGoogleResult(result: GoogleTokenResult) {
        when (result) {
            GoogleTokenResult.Cancelled -> _state.update { it.copy(googleLoading = false) }
            is GoogleTokenResult.Failed -> _state.update { it.copy(googleLoading = false, errorRes = result.error.toMessageRes()) }
            is GoogleTokenResult.Token -> viewModelScope.launch {
                try {
                    if (reauthMode) auth.reauthenticateWithGoogle(result.idToken) else auth.signInWithGoogle(result.idToken)
                    _state.update { it.copy(googleLoading = false, signedIn = true) }
                } catch (e: AuthException) {
                    _state.update { it.copy(googleLoading = false, errorRes = e.error.toMessageRes()) }
                } catch (e: Exception) {
                    _state.update { it.copy(googleLoading = false, errorRes = e.toMessageRes()) }
                }
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (s in 60 downTo 0) {
                _state.update { it.copy(resendSeconds = s) }
                delay(1_000)
            }
        }
    }
}
