package com.mayank.udhaaros.data.firebase

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.mayank.udhaaros.data.repo.LedgerRepository
import com.mayank.udhaaros.data.repo.WriteResult
import com.mayank.udhaaros.domain.Customer
import com.mayank.udhaaros.domain.LedgerMath
import com.mayank.udhaaros.domain.LedgerTxn
import com.mayank.udhaaros.domain.Money
import com.mayank.udhaaros.domain.TxnType
import com.mayank.udhaaros.domain.Validators
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

/**
 * Firestore layout (see docs/FIRESTORE_SCHEMA.md):
 *   users/{uid}                              shop profile
 *   users/{uid}/customers/{customerId}       customer + running totals
 *   users/{uid}/transactions/{txnId}         immutable ledger entries
 *
 * Every ledger write is ONE atomic batch: the new entry + FieldValue.increment
 * on the customer's totals (+ reversedBy stamp on the original for reversals).
 * firestore.rules re-checks the arithmetic server-side, so totals cannot drift.
 */
class FirestoreLedgerRepository(
    private val db: FirebaseFirestore,
    private val uidProvider: () -> String?,
) : LedgerRepository {

    private fun uid(): String = uidProvider() ?: throw IllegalStateException("Not signed in")
    private fun userDoc() = db.collection(USERS).document(uid())
    private fun customers() = userDoc().collection(CUSTOMERS)
    private fun txns() = userDoc().collection(TRANSACTIONS)

    override fun observeCustomers(): Flow<List<Customer>> =
        queryFlow(customers().whereEqualTo(F_ARCHIVED, false)) { it.toCustomer() }

    override fun observeCustomer(customerId: String): Flow<Customer?> = callbackFlow {
        val reg = customers().document(customerId).addSnapshotListener { snap, err ->
            if (err != null) { close(err); return@addSnapshotListener }
            trySend(snap?.takeIf { it.exists() }?.toCustomer())
        }
        awaitClose { reg.remove() }
    }

    override fun observeCustomerTxns(customerId: String): Flow<List<LedgerTxn>> =
        queryFlow(
            txns().whereEqualTo(F_CUSTOMER_ID, customerId).orderBy(F_OCCURRED_AT, Query.Direction.DESCENDING)
        ) { it.toTxn() }

    override fun observeRecentTxns(limit: Long): Flow<List<LedgerTxn>> =
        queryFlow(txns().orderBy(F_OCCURRED_AT, Query.Direction.DESCENDING).limit(limit)) { it.toTxn() }

    override suspend fun txnsBetween(fromMillis: Long, toMillisExclusive: Long): List<LedgerTxn> =
        txns()
            .whereGreaterThanOrEqualTo(F_OCCURRED_AT, Timestamp(Date(fromMillis)))
            .whereLessThan(F_OCCURRED_AT, Timestamp(Date(toMillisExclusive)))
            .orderBy(F_OCCURRED_AT, Query.Direction.DESCENDING)
            .get().await()
            .documents.mapNotNull { it.toTxn() }

    override fun observeTxnsBetween(fromMillis: Long, toMillisExclusive: Long): Flow<List<LedgerTxn>> =
        queryFlow(
            txns()
                .whereGreaterThanOrEqualTo(F_OCCURRED_AT, Timestamp(Date(fromMillis)))
                .whereLessThan(F_OCCURRED_AT, Timestamp(Date(toMillisExclusive)))
                .orderBy(F_OCCURRED_AT, Query.Direction.DESCENDING)
        ) { it.toTxn() }

    override suspend fun addCustomer(name: String, phone: String, address: String): String {
        val ref = customers().document()
        val data = hashMapOf<String, Any>(
            F_NAME to name.trim(),
            F_NAME_LOWER to name.trim().lowercase(),
            F_PHONE to (Validators.normalizeIndianMobile(phone) ?: ""),
            F_ADDRESS to address.trim(),
            F_TOTAL_CREDIT to 0L,
            F_TOTAL_PAYMENT to 0L,
            F_BALANCE to 0L,
            F_TXN_COUNT to 0L,
            F_LAST_TXN_ID to "",
            F_ARCHIVED to false,
            F_CREATED_AT to FieldValue.serverTimestamp(),
            F_UPDATED_AT to FieldValue.serverTimestamp(),
            F_LAST_ACTIVITY_AT to FieldValue.serverTimestamp(),
        )
        ref.set(data).awaitOrQueued()
        return ref.id
    }

    override suspend fun updateCustomer(customerId: String, name: String, phone: String, address: String): WriteResult =
        customers().document(customerId).update(
            mapOf(
                F_NAME to name.trim(),
                F_NAME_LOWER to name.trim().lowercase(),
                F_PHONE to (Validators.normalizeIndianMobile(phone) ?: ""),
                F_ADDRESS to address.trim(),
                F_UPDATED_AT to FieldValue.serverTimestamp(),
            )
        ).awaitOrQueued()

    override suspend fun archiveCustomer(customerId: String): WriteResult =
        customers().document(customerId).update(
            mapOf(F_ARCHIVED to true, F_UPDATED_AT to FieldValue.serverTimestamp())
        ).awaitOrQueued()

    override suspend fun addEntry(
        customer: Customer,
        type: TxnType,
        amountPaise: Long,
        note: String,
        occurredAtMillis: Long,
    ): String {
        require(amountPaise in 1..Money.MAX_ENTRY_PAISE) { "Invalid amount" }
        require(!customer.archived) { "Customer is deleted" }
        val txnRef = txns().document()
        val delta = LedgerMath.deltaFor(type, amountPaise, isReversal = false)
        val batch = db.batch()
        batch.set(txnRef, txnData(customer.id, customer.name, type, amountPaise, note, occurredAtMillis, null))
        batch.update(customers().document(customer.id), totalsUpdate(delta.creditPaise, delta.paymentPaise, txnRef.id))
        batch.commit().awaitOrQueued()
        return txnRef.id
    }

    override suspend fun reverseEntry(original: LedgerTxn, note: String): String {
        LedgerMath.reversalBlocker(original)?.let { throw IllegalStateException(it) }
        val txnRef = txns().document()
        val delta = LedgerMath.deltaFor(original.type, original.amountPaise, isReversal = true)
        val batch = db.batch()
        batch.set(
            txnRef,
            txnData(
                original.customerId, original.customerName, original.type, original.amountPaise,
                note, System.currentTimeMillis(), original.id
            )
        )
        batch.update(txns().document(original.id), mapOf(F_REVERSED_BY to txnRef.id))
        batch.update(
            customers().document(original.customerId),
            totalsUpdate(delta.creditPaise, delta.paymentPaise, txnRef.id)
        )
        batch.commit().awaitOrQueued()
        return txnRef.id
    }

    override suspend fun deleteAllShopData() {
        val user = userDoc()
        // Rules only allow deleting ledger history once deletion is requested.
        user.set(mapOf(F_DELETION_REQUESTED to true), SetOptions.merge()).await()
        deleteCollection(user.collection(TRANSACTIONS))
        deleteCollection(user.collection(CUSTOMERS))
        user.delete().await()
    }

    private suspend fun deleteCollection(col: com.google.firebase.firestore.CollectionReference) {
        while (true) {
            val page = col.limit(400).get().await()
            if (page.isEmpty) return
            val batch = db.batch()
            page.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
    }

    private fun txnData(
        customerId: String, customerName: String, type: TxnType, amountPaise: Long,
        note: String, occurredAtMillis: Long, reversalOf: String?,
    ): Map<String, Any?> = hashMapOf(
        F_CUSTOMER_ID to customerId,
        F_CUSTOMER_NAME to customerName.take(Validators.NAME_MAX),
        F_TYPE to type.name,
        F_AMOUNT to amountPaise,
        F_NOTE to note.trim().take(Validators.NOTE_MAX),
        F_OCCURRED_AT to Timestamp(Date(occurredAtMillis)),
        F_CREATED_AT to FieldValue.serverTimestamp(),
        F_REVERSAL_OF to reversalOf,
        F_REVERSED_BY to null,
    )

    private fun totalsUpdate(creditDelta: Long, paymentDelta: Long, txnId: String): Map<String, Any> = mapOf(
        F_TOTAL_CREDIT to FieldValue.increment(creditDelta),
        F_TOTAL_PAYMENT to FieldValue.increment(paymentDelta),
        F_BALANCE to FieldValue.increment(creditDelta - paymentDelta),
        F_TXN_COUNT to FieldValue.increment(1),
        F_LAST_TXN_ID to txnId,
        F_LAST_ACTIVITY_AT to FieldValue.serverTimestamp(),
        F_UPDATED_AT to FieldValue.serverTimestamp(),
    )

    private fun <T> queryFlow(query: Query, map: (DocumentSnapshot) -> T?): Flow<List<T>> = callbackFlow {
        val reg: ListenerRegistration = query.addSnapshotListener { snap, err ->
            if (err != null) { close(err); return@addSnapshotListener }
            trySend(snap?.documents?.mapNotNull(map).orEmpty())
        }
        awaitClose { reg.remove() }
    }

    companion object {
        const val USERS = "users"
        const val CUSTOMERS = "customers"
        const val TRANSACTIONS = "transactions"

        const val F_NAME = "name"
        const val F_NAME_LOWER = "nameLower"
        const val F_PHONE = "phone"
        const val F_ADDRESS = "address"
        const val F_TOTAL_CREDIT = "totalCreditPaise"
        const val F_TOTAL_PAYMENT = "totalPaymentPaise"
        const val F_BALANCE = "balancePaise"
        const val F_TXN_COUNT = "txnCount"
        const val F_LAST_TXN_ID = "lastTxnId"
        const val F_LAST_ACTIVITY_AT = "lastActivityAt"
        const val F_ARCHIVED = "archived"
        const val F_CREATED_AT = "createdAt"
        const val F_UPDATED_AT = "updatedAt"
        const val F_CUSTOMER_ID = "customerId"
        const val F_CUSTOMER_NAME = "customerName"
        const val F_TYPE = "type"
        const val F_AMOUNT = "amountPaise"
        const val F_NOTE = "note"
        const val F_OCCURRED_AT = "occurredAt"
        const val F_REVERSAL_OF = "reversalOf"
        const val F_REVERSED_BY = "reversedBy"
        const val F_DELETION_REQUESTED = "deletionRequested"

        private val ESTIMATE = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

        fun DocumentSnapshot.millis(field: String): Long =
            getTimestamp(field, ESTIMATE)?.toDate()?.time ?: 0L

        fun DocumentSnapshot.toCustomer(): Customer? {
            val name = getString(F_NAME) ?: return null
            return Customer(
                id = id,
                name = name,
                phone = getString(F_PHONE).orEmpty(),
                address = getString(F_ADDRESS).orEmpty(),
                totalCreditPaise = getLong(F_TOTAL_CREDIT) ?: 0,
                totalPaymentPaise = getLong(F_TOTAL_PAYMENT) ?: 0,
                balancePaise = getLong(F_BALANCE) ?: 0,
                txnCount = getLong(F_TXN_COUNT) ?: 0,
                lastActivityAtMillis = millis(F_LAST_ACTIVITY_AT),
                createdAtMillis = millis(F_CREATED_AT),
                archived = getBoolean(F_ARCHIVED) ?: false,
            )
        }

        fun DocumentSnapshot.toTxn(): LedgerTxn? {
            val type = getString(F_TYPE)?.let { runCatching { TxnType.valueOf(it) }.getOrNull() } ?: return null
            val amount = getLong(F_AMOUNT) ?: return null
            return LedgerTxn(
                id = id,
                customerId = getString(F_CUSTOMER_ID).orEmpty(),
                customerName = getString(F_CUSTOMER_NAME).orEmpty(),
                type = type,
                amountPaise = amount,
                note = getString(F_NOTE).orEmpty(),
                occurredAtMillis = millis(F_OCCURRED_AT),
                createdAtMillis = millis(F_CREATED_AT),
                reversalOf = getString(F_REVERSAL_OF),
                reversedBy = getString(F_REVERSED_BY),
            )
        }
    }
}
