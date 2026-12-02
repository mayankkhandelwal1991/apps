package com.mayank.udhaaros

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.mayank.udhaaros.data.firebase.FirestoreLedgerRepository
import com.mayank.udhaaros.data.firebase.FirestoreLedgerRepository.Companion.toCustomer
import com.mayank.udhaaros.data.firebase.FirestoreLedgerRepository.Companion.toTxn
import com.mayank.udhaaros.domain.LedgerMath
import com.mayank.udhaaros.domain.ShopProfile
import com.mayank.udhaaros.domain.TxnType
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Real Firestore SDK + real security rules (via the emulator). Verifies the
 * repository's atomic writes, offline queueing, audit consistency and isolation.
 */
@RunWith(AndroidJUnit4::class)
class FirestoreLedgerRepositoryTest {
    private val c get() = EmulatorSupport.container
    private val repo get() = c.ledgerRepository
    private val db get() = c.firestore

    @Before fun setUp() = runBlocking {
        assumeTrue("needs emulator build", BuildConfig.USE_FIREBASE_EMULATOR)
        EmulatorSupport.resetAll()
        c.auth.signOut()
        c.auth.signInAnonymously().await()
        c.profileRepository.saveProfile(ShopProfile(c.auth.currentUser!!.uid, "Ramesh", "Ramesh Kirana", "+919876543210"))
        Unit
    }

    private suspend fun customer(id: String) =
        db.collection("users").document(c.auth.currentUser!!.uid).collection("customers").document(id).get(Source.SERVER).await().toCustomer()!!

    private suspend fun history() =
        db.collection("users").document(c.auth.currentUser!!.uid).collection("transactions").get(Source.SERVER).await().documents.mapNotNull { it.toTxn() }

    @Test fun creditPaymentReversalAreExactAndAuditable() = runBlocking {
        val id = repo.addCustomer("Sita Devi", "+91 98765 00001", "Ward 4")
        var cust = customer(id)
        assertEquals("9876500001", cust.phone)
        repo.addEntry(cust, TxnType.CREDIT, 125050, "rice, oil", System.currentTimeMillis() - 60_000)
        repo.addEntry(customer(id), TxnType.PAYMENT, 50000, "cash", System.currentTimeMillis())
        cust = customer(id)
        assertEquals(125050L, cust.totalCreditPaise)
        assertEquals(50000L, cust.totalPaymentPaise)
        assertEquals(75050L, cust.balancePaise)

        val payment = history().first { it.type == TxnType.PAYMENT }
        repo.reverseEntry(payment, "entered twice")
        cust = customer(id)
        assertEquals(125050L, cust.balancePaise)
        val h = history()
        assertEquals(3, h.size)
        assertTrue(h.single { it.id == payment.id }.isReversed)
        assertTrue(LedgerMath.isConsistent(cust, h))

        // Double reversal is refused by the security rules (server side).
        try {
            repo.reverseEntry(payment.copy(reversedBy = null), "again"); fail("double reversal accepted")
        } catch (e: FirebaseFirestoreException) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, e.code)
        }
        assertEquals(125050L, customer(id).balancePaise)
    }

    @Test fun concurrentEntriesNeverLoseUpdates() = runBlocking {
        val id = repo.addCustomer("Bulk", "", "")
        val cust = customer(id)
        (1..20).map { i -> async { repo.addEntry(cust, if (i % 4 == 0) TxnType.PAYMENT else TxnType.CREDIT, i * 100L, "", System.currentTimeMillis()) } }.awaitAll()
        val after = customer(id)
        assertEquals(20L, after.txnCount)
        assertTrue(LedgerMath.isConsistent(after, history()))
        val expectedCredit = (1..20).filter { it % 4 != 0 }.sumOf { it * 100L }
        assertEquals(expectedCredit, after.totalCreditPaise)
    }

    @Test fun offlineEntryIsSavedLocallyThenSyncs() = runBlocking {
        val id = repo.addCustomer("Offline", "", "")
        val cust = customer(id)
        db.disableNetwork().await()
        try {
            withTimeout(10_000) { repo.addEntry(cust, TxnType.CREDIT, 9900, "offline", System.currentTimeMillis()) }
            val local = repo.observeCustomer(id).first { it != null && it.balancePaise == 9900L }
            assertEquals(9900L, local!!.totalCreditPaise)
        } finally {
            db.enableNetwork().await()
        }
        db.waitForPendingWrites().await()
        assertEquals(9900L, customer(id).balancePaise)
    }

    @Test fun anotherShopCannotReadMyData() = runBlocking {
        val id = repo.addCustomer("Private", "", "")
        val ownerUid = c.auth.currentUser!!.uid
        c.auth.signOut()
        c.auth.signInAnonymously().await()
        try {
            db.collection("users").document(ownerUid).collection("customers").document(id).get(Source.SERVER).await()
            fail("read of another shop's customer succeeded")
        } catch (e: FirebaseFirestoreException) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, e.code)
        }
    }

    @Test fun accountDeletionErasesEverything() = runBlocking {
        val id = repo.addCustomer("Gone", "", "")
        repo.addEntry(customer(id), TxnType.CREDIT, 100, "", System.currentTimeMillis())
        repo.deleteAllShopData()
        val uid = c.auth.currentUser!!.uid
        assertTrue(db.collection("users").document(uid).collection("customers").get(Source.SERVER).await().isEmpty)
        assertTrue(db.collection("users").document(uid).collection("transactions").get(Source.SERVER).await().isEmpty)
        assertTrue(!db.collection("users").document(uid).get(Source.SERVER).await().exists())
    }
}
