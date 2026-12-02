package com.mayank.udhaaros.data.firebase

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.mayank.udhaaros.data.repo.AuthError
import com.mayank.udhaaros.data.repo.AuthException
import com.mayank.udhaaros.data.repo.AuthRepository
import com.mayank.udhaaros.data.repo.OtpEvent
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

/** Firebase authentication: phone number (SMS OTP) or Google. No fake OTP paths exist here. */
class FirebaseAuthRepository(private val auth: FirebaseAuth) : AuthRepository {

    override val uid: Flow<String?> = callbackFlow {
        val l = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(l)
        awaitClose { auth.removeAuthStateListener(l) }
    }

    override val currentUid: String? get() = auth.currentUser?.uid
    override val currentPhone: String? get() = auth.currentUser?.phoneNumber?.takeIf { it.isNotBlank() }
    override val currentEmail: String? get() = auth.currentUser?.email?.takeIf { it.isNotBlank() }
    override val isGoogleUser: Boolean
        get() = auth.currentUser?.providerData?.any { it.providerId == GoogleAuthProvider.PROVIDER_ID } == true

    override suspend fun signInWithGoogle(idToken: String) {
        try {
            auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        } catch (e: Exception) {
            throw AuthException(map(e), e)
        }
    }

    override suspend fun reauthenticateWithGoogle(idToken: String) {
        val user = auth.currentUser ?: throw AuthException(AuthError.UNKNOWN)
        try {
            user.reauthenticate(GoogleAuthProvider.getCredential(idToken, null)).await()
        } catch (e: Exception) {
            throw AuthException(map(e), e)
        }
    }

    override fun sendOtp(activity: Activity, e164Phone: String, resendToken: Any?): Flow<OtpEvent> = callbackFlow {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                launch {
                    try {
                        signIn(credential)
                        trySend(OtpEvent.AutoVerified)
                    } catch (e: Exception) {
                        trySend(OtpEvent.Failed(map(e)))
                    }
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                trySend(OtpEvent.Failed(map(e)))
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                trySend(OtpEvent.CodeSent(verificationId, token))
            }
        }
        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        (resendToken as? PhoneAuthProvider.ForceResendingToken)?.let { builder.setForceResendingToken(it) }
        try {
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        } catch (e: Exception) {
            trySend(OtpEvent.Failed(map(e)))
        }
        awaitClose { }
    }

    override suspend fun verifyOtp(verificationId: String, code: String) {
        try {
            signIn(PhoneAuthProvider.getCredential(verificationId, code))
        } catch (e: Exception) {
            throw AuthException(map(e), e)
        }
    }

    override suspend fun reauthenticate(verificationId: String, code: String) {
        val user = auth.currentUser ?: throw AuthException(AuthError.UNKNOWN)
        try {
            user.reauthenticate(PhoneAuthProvider.getCredential(verificationId, code)).await()
        } catch (e: Exception) {
            throw AuthException(map(e), e)
        }
    }

    private suspend fun signIn(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential).await()
    }

    override fun signOut() = auth.signOut()

    override suspend fun deleteAuthUser() {
        val user = auth.currentUser ?: return
        try {
            user.delete().await()
        } catch (e: Exception) {
            throw AuthException(map(e), e)
        }
    }

    companion object {
        fun map(e: Throwable): AuthError = when (e) {
            is AuthException -> e.error
            is FirebaseAuthRecentLoginRequiredException -> AuthError.RECENT_LOGIN_REQUIRED
            is FirebaseAuthInvalidCredentialsException -> when (e.errorCode) {
                "ERROR_INVALID_PHONE_NUMBER" -> AuthError.INVALID_PHONE
                "ERROR_SESSION_EXPIRED" -> AuthError.CODE_EXPIRED
                else -> AuthError.INVALID_CODE
            }
            is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS
            is FirebaseNetworkException -> AuthError.NETWORK
            is FirebaseException -> when {
                e.message?.contains("quota", true) == true -> AuthError.QUOTA
                e.message?.contains("CONFIGURATION_NOT_FOUND") == true ||
                    e.message?.contains("not enabled", true) == true ||
                    e.message?.contains("BILLING", true) == true -> AuthError.NOT_CONFIGURED
                else -> AuthError.UNKNOWN
            }
            else -> AuthError.UNKNOWN
        }
    }
}
