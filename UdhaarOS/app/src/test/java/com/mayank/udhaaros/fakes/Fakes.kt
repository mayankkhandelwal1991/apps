package com.mayank.udhaaros.fakes

import android.app.Activity
import com.mayank.udhaaros.data.repo.AuthError
import com.mayank.udhaaros.data.repo.AuthException
import com.mayank.udhaaros.data.repo.AuthRepository
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.data.repo.OtpEvent
import com.mayank.udhaaros.data.repo.ProfileRepository
import com.mayank.udhaaros.data.repo.WriteResult
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.LedgerMath
import com.mayank.udhaaros.domain.LedgerTxn
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.domain.TxnType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** In-memory ledger with the same invariants as Firestore + rules. */
class FakeLedgerRepository : LedgerRepository {
    val customers = MutableStateFlow<Map<String, Customer>>(emptyMap())
    val txns = MutableStateFlow<List<LedgerTxn>>(emptyList())
    var failWith: Exception? = null
    var failReads: Exception? = null
    private var seq = 0
    var now = 1_000L

    private fun <T> guard(f: Flow<T>): Flow<T> = failReads?.let { e -> flow { throw e } } ?: f

    override fun observeCustomers() = guard(customers.map { m -> m.values.filterNot { it.archived } })
    override fun observeCustomer(customerId: String) = guard(customers.map { it[customerId] })
    override fun observeCustomerTxns(customerId: String) = guard(txns.map { l -> l.filter { it.customerId == customerId }.sortedByDescending { it.occurredAtMillis } })
    override fun observeRecentTxns(limit: Long) = guard(txns.map { l -> l.sortedByDescending { it.occurredAtMillis }.take(limit.toInt()) })
    override suspend fun txnsBetween(fromMillis: Long, toMillisExclusive: Long) =
        txns.value.filter { it.occurredAtMillis in fromMillis until toMillisExclusive }
    override fun observeTxnsBetween(fromMillis: Long, toMillisExclusive: Long) =
        guard(txns.map { l -> l.filter { it.occurredAtMillis in fromMillis until toMillisExclusive } })

    override suspend fun addCustomer(name: String, phone: String, address: String): String {
        failWith?.let { throw it }
        val id = "c${++seq}"
        customers.update { it + (id to Customer(id, name.trim(), phone, address, createdAtMillis = now)) }
        return id
    }

    override suspend fun updateCustomer(customerId: String, name: String, phone: String, address: String): WriteResult {
        failWith?.let { throw it }
        customers.update { m -> m + (customerId to m.getValue(customerId).copy(name = name.trim(), phone = phone, address = address)) }
        return WriteResult.SYNCED
    }

    override suspend fun archiveCustomer(customerId: String): WriteResult {
        failWith?.let { throw it }
        customers.update { m -> m + (customerId to m.getValue(customerId).copy(archived = true)) }
        return WriteResult.SYNCED
    }

    override suspend fun addEntry(customer: Customer, type: TxnType, amountPaise: Long, note: String, occurredAtMillis: Long): String {
        failWith?.let { throw it }
        require(amountPaise in 1..Money.MAX_ENTRY_PAISE)
        val t = LedgerTxn("t${++seq}", customer.id, customer.name, type, amountPaise, note, occurredAtMillis)
        apply(t)
        return t.id
    }

    override suspend fun reverseEntry(original: LedgerTxn, note: String): String {
        failWith?.let { throw it }
        LedgerMath.reversalBlocker(original)?.let { throw IllegalStateException(it) }
        val stored = txns.value.first { it.id == original.id }
        check(stored.reversedBy == null)
        val r = LedgerTxn("t${++seq}", original.customerId, original.customerName, original.type, original.amountPaise, note, now, reversalOf = original.id)
        txns.update { l -> l.map { if (it.id == original.id) it.copy(reversedBy = r.id) else it } }
        apply(r)
        return r.id
    }

    private fun apply(t: LedgerTxn) {
        val d = LedgerMath.deltaFor(t)
        customers.update { m ->
            val c = m.getValue(t.customerId)
            check(!c.archived)
            m + (c.id to c.copy(
                totalCreditPaise = c.totalCreditPaise + d.creditPaise,
                totalPaymentPaise = c.totalPaymentPaise + d.paymentPaise,
                balancePaise = c.balancePaise + d.balancePaise,
                txnCount = c.txnCount + 1,
                lastActivityAtMillis = now,
            ))
        }
        txns.update { it + t }
    }

    override suspend fun deleteAllShopData() { customers.value = emptyMap(); txns.value = emptyList() }
}

class FakeAuthRepository(uid: String? = null) : AuthRepository {
    val uidFlow = MutableStateFlow(uid)
    var nextOtpEvent: OtpEvent = OtpEvent.CodeSent("vid-1", null)
    var validCode = "123456"
    var reauthed = false
    var deleted = false
    override val uid: Flow<String?> = uidFlow
    override val currentUid: String? get() = uidFlow.value
    override val currentPhone: String? get() = "+919876543210"
    override val currentEmail: String? get() = null
    override val isGoogleUser: Boolean get() = false
    var googleUid = "g1"
    override suspend fun signInWithGoogle(idToken: String) {
        if (idToken.isBlank()) throw AuthException(AuthError.GOOGLE_FAILED)
        uidFlow.value = googleUid
    }
    override suspend fun reauthenticateWithGoogle(idToken: String) {
        if (idToken.isBlank()) throw AuthException(AuthError.GOOGLE_FAILED)
        reauthed = true
    }
    override fun sendOtp(activity: Activity, e164Phone: String, resendToken: Any?): Flow<OtpEvent> = flowOf(nextOtpEvent)
    override suspend fun verifyOtp(verificationId: String, code: String) {
        if (code != validCode) throw AuthException(AuthError.INVALID_CODE)
        uidFlow.value = "u1"
    }
    override suspend fun reauthenticate(verificationId: String, code: String) {
        if (code != validCode) throw AuthException(AuthError.INVALID_CODE)
        reauthed = true
    }
    override fun signOut() { uidFlow.value = null }
    override suspend fun deleteAuthUser() { deleted = true; uidFlow.value = null }
}

class FakeProfileRepository : ProfileRepository {
    val profiles = MutableStateFlow<Map<String, ShopProfile>>(emptyMap())
    override fun observeProfile(uid: String): Flow<ShopProfile?> = profiles.map { it[uid] }
    override suspend fun saveProfile(profile: ShopProfile): WriteResult {
        profiles.update { it + (profile.uid to profile) }
        return WriteResult.SYNCED
    }
}
