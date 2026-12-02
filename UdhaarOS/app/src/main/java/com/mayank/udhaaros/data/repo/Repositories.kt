package com.mayank.udhaaros.data.repo

import android.app.Activity
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.LedgerTxn
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.domain.TxnType
import kotlinx.coroutines.flow.Flow

/** Outcome of a write: confirmed by the server, or queued locally while offline. */
enum class WriteResult { SYNCED, QUEUED_OFFLINE }

sealed interface OtpEvent {
    data class CodeSent(val verificationId: String, val resendToken: Any?) : OtpEvent
    /** Instant verification / auto-retrieval completed sign-in. */
    data object AutoVerified : OtpEvent
    data class Failed(val error: AuthError) : OtpEvent
}

enum class AuthError { INVALID_PHONE, INVALID_CODE, CODE_EXPIRED, TOO_MANY_REQUESTS, NETWORK, QUOTA, NOT_CONFIGURED, RECENT_LOGIN_REQUIRED, GOOGLE_FAILED, UNKNOWN }

class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(error.name, cause)

interface AuthRepository {
    /** Emits the signed-in uid, or null when signed out. */
    val uid: Flow<String?>
    val currentUid: String?
    val currentPhone: String?
    /** Email of a Google-signed-in user, else null. */
    val currentEmail: String?
    /** What the user logged in with (mobile number or Google email), for display. */
    val currentAccount: String? get() = currentPhone ?: currentEmail
    /** True when the current user signed in with Google (re-verify with Google, not OTP). */
    val isGoogleUser: Boolean
    suspend fun signInWithGoogle(idToken: String)
    suspend fun reauthenticateWithGoogle(idToken: String)
    fun sendOtp(activity: Activity, e164Phone: String, resendToken: Any? = null): Flow<OtpEvent>
    suspend fun verifyOtp(verificationId: String, code: String)
    /** Confirms identity again (needed before account deletion). */
    suspend fun reauthenticate(verificationId: String, code: String)
    fun signOut()
    suspend fun deleteAuthUser()
}

interface ProfileRepository {
    /** null = signed in but no profile yet (onboarding needed). */
    fun observeProfile(uid: String): Flow<ShopProfile?>
    suspend fun saveProfile(profile: ShopProfile): WriteResult
}

interface LedgerRepository {
    fun observeCustomers(): Flow<List<Customer>>
    fun observeCustomer(customerId: String): Flow<Customer?>
    fun observeCustomerTxns(customerId: String): Flow<List<LedgerTxn>>
    fun observeRecentTxns(limit: Long = 10): Flow<List<LedgerTxn>>
    suspend fun txnsBetween(fromMillis: Long, toMillisExclusive: Long): List<LedgerTxn>
    fun observeTxnsBetween(fromMillis: Long, toMillisExclusive: Long): Flow<List<LedgerTxn>>

    suspend fun addCustomer(name: String, phone: String, address: String): String
    suspend fun updateCustomer(customerId: String, name: String, phone: String, address: String): WriteResult
    suspend fun archiveCustomer(customerId: String): WriteResult

    /** Records a credit or payment atomically with the customer's totals. Returns the entry id. */
    suspend fun addEntry(
        customer: Customer,
        type: TxnType,
        amountPaise: Long,
        note: String,
        occurredAtMillis: Long,
    ): String

    /** Cancels [original] with a reversal entry. History is never edited or erased. */
    suspend fun reverseEntry(original: LedgerTxn, note: String): String

    /** Permanently erases all of the signed-in shop's data (account deletion). */
    suspend fun deleteAllShopData()
}
