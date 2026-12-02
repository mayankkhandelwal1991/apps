package com.mayank.udhaaros.ui.screens.auth

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.mayank.udhaaros.BuildConfig
import com.mayank.udhaaros.data.repo.AuthError

/** Result of asking the user to pick a Google account. */
sealed interface GoogleTokenResult {
    data class Token(val idToken: String) : GoogleTokenResult
    data object Cancelled : GoogleTokenResult
    data class Failed(val error: AuthError) : GoogleTokenResult
}

/** Shows the "Sign in with Google" account picker (Credential Manager) and returns a Google ID token. */
object GoogleSignIn {
    suspend fun requestIdToken(activity: Activity): GoogleTokenResult {
        val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
        if (clientId.isBlank()) return GoogleTokenResult.Failed(AuthError.NOT_CONFIGURED)
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()
        return try {
            val credential = CredentialManager.create(activity).getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                GoogleTokenResult.Token(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                GoogleTokenResult.Failed(AuthError.GOOGLE_FAILED)
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleTokenResult.Cancelled
        } catch (e: GetCredentialException) {
            GoogleTokenResult.Failed(AuthError.GOOGLE_FAILED)
        } catch (e: Exception) {
            GoogleTokenResult.Failed(AuthError.GOOGLE_FAILED)
        }
    }
}
