package com.mayank.udhaaros.util

import androidx.annotation.StringRes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.mayank.udhaaros.R
import com.mayank.udhaaros.data.repo.AuthError
import com.mayank.udhaaros.data.repo.AuthException
import com.mayank.udhaaros.domain.Validators

@StringRes
fun Throwable.toMessageRes(): Int = when (this) {
    is AuthException -> error.toMessageRes()
    is FirebaseNetworkException -> R.string.error_network
    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE, FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> R.string.error_network
        FirebaseFirestoreException.Code.PERMISSION_DENIED, FirebaseFirestoreException.Code.UNAUTHENTICATED -> R.string.error_permission
        else -> R.string.error_generic
    }
    else -> R.string.error_generic
}

@StringRes
fun AuthError.toMessageRes(): Int = when (this) {
    AuthError.INVALID_PHONE -> R.string.auth_err_invalid_phone
    AuthError.INVALID_CODE -> R.string.auth_err_invalid_code
    AuthError.CODE_EXPIRED -> R.string.auth_err_expired
    AuthError.TOO_MANY_REQUESTS -> R.string.auth_err_too_many
    AuthError.NETWORK -> R.string.error_network
    AuthError.QUOTA -> R.string.auth_err_quota
    AuthError.NOT_CONFIGURED -> R.string.auth_err_not_configured
    AuthError.RECENT_LOGIN_REQUIRED -> R.string.auth_err_recent_login
    AuthError.GOOGLE_FAILED -> R.string.auth_err_google
    AuthError.UNKNOWN -> R.string.error_generic
}

@StringRes
fun Validators.Error.toMessageRes(): Int = when (this) {
    Validators.Error.REQUIRED -> R.string.val_required
    Validators.Error.TOO_LONG -> R.string.val_too_long
    Validators.Error.INVALID_PHONE -> R.string.val_phone
    Validators.Error.INVALID_AMOUNT -> R.string.val_amount
    Validators.Error.FUTURE_DATE -> R.string.val_future_date
}
