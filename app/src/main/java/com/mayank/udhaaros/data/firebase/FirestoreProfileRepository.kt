package com.mayank.udhaaros.data.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.SetOptions
import com.mayank.udhaaros.data.repo.ProfileRepository
import com.mayank.udhaaros.data.repo.WriteResult
import com.mayank.udhaaros.domain.ShopProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreProfileRepository(private val db: FirebaseFirestore) : ProfileRepository {

    override fun observeProfile(uid: String): Flow<ShopProfile?> = callbackFlow {
        val reg = db.collection(FirestoreLedgerRepository.USERS).document(uid).addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
            if (err != null) { close(err); return@addSnapshotListener }
            // A missing doc in the local cache doesn't mean "no profile" (fresh install):
            // wait for the server's answer before sending the user to onboarding.
            if (snap != null && !snap.exists() && snap.metadata.isFromCache) return@addSnapshotListener
            val shop = snap?.getString("shopName")
            trySend(
                if (snap == null || !snap.exists() || shop.isNullOrBlank()) null
                else ShopProfile(
                    uid = uid,
                    ownerName = snap.getString("ownerName").orEmpty(),
                    shopName = shop,
                    phone = snap.getString("phone").orEmpty(),
                    language = snap.getString("language") ?: "en",
                )
            )
        }
        awaitClose { reg.remove() }
    }

    override suspend fun saveProfile(profile: ShopProfile): WriteResult {
        val ref = db.collection(FirestoreLedgerRepository.USERS).document(profile.uid)
        val data = hashMapOf<String, Any>(
            "ownerName" to profile.ownerName.trim(),
            "shopName" to profile.shopName.trim(),
            "phone" to profile.phone,
            "language" to profile.language,
            "updatedAt" to FieldValue.serverTimestamp(),
            "schemaVersion" to 1L,
        )
        return ref.set(data, SetOptions.merge()).awaitOrQueued()
    }
}
