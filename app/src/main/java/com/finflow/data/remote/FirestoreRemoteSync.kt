package com.finflow.data.remote

import android.util.Log
import com.finflow.data.model.toCategoryDomain
import com.finflow.data.model.toDto
import com.finflow.data.model.toFirestoreMap
import com.finflow.data.model.toTransactionDomain
import com.finflow.data.model.toUserProfileDomain
import com.finflow.data.model.toWalletDomain
import com.finflow.domain.model.Category
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.UserProfile
import com.finflow.domain.model.Wallet
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.WriteBatch

internal class FirestoreRemoteSync {

    private val db: FirebaseFirestore?
        get() = runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    private val listeners = mutableListOf<ListenerRegistration>()
    private var syncedWalletsFromServer = false
    private var syncedTransactionsFromServer = false

    fun attach(
        uid: String,
        seedCategories: List<Category>,
        onProfileLoaded: (UserProfile) -> Unit,
        onWalletsLoaded: (List<Wallet>) -> Unit,
        onCategoriesLoaded: (List<Category>) -> Unit,
        onTransactionsLoaded: (List<Transaction>) -> Unit
    ) {
        detach()
        val firestore = db ?: return
        val userDoc = firestore.collection("users").document(uid)

        listeners += userDoc.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Profile listener error: ${error.message}")
                return@addSnapshotListener
            }
            snapshot?.toUserProfileDomain()?.let(onProfileLoaded)
        }

        listeners += userDoc.collection("wallets").addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Wallets listener error: ${error.message}")
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener
            val remoteWallets = snapshot.documents.map { it.toWalletDomain() }
            if (remoteWallets.isNotEmpty() || (!snapshot.metadata.isFromCache && syncedWalletsFromServer)) {
                syncedWalletsFromServer = true
                onWalletsLoaded(remoteWallets)
            } else if (!snapshot.metadata.isFromCache) {
                syncedWalletsFromServer = true
            }
        }

        listeners += userDoc.collection("categories").addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Categories listener error: ${error.message}")
                return@addSnapshotListener
            }
            val customCats = snapshot?.documents?.map { it.toCategoryDomain() }.orEmpty()
            if (customCats.isNotEmpty()) {
                val merged = (seedCategories + customCats).distinctBy { it.id.lowercase() }
                onCategoriesLoaded(merged)
            }
        }

        listeners += userDoc.collection("transactions").addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Transactions listener error: ${error.message}")
                return@addSnapshotListener
            }
            if (snapshot == null) return@addSnapshotListener
            val remoteTxs = snapshot.documents.map { it.toTransactionDomain() }
                .sortedWith(Transaction.chronoComparator)
            if (remoteTxs.isNotEmpty() || (!snapshot.metadata.isFromCache && syncedTransactionsFromServer)) {
                syncedTransactionsFromServer = true
                onTransactionsLoaded(remoteTxs)
            } else if (!snapshot.metadata.isFromCache) {
                syncedTransactionsFromServer = true
            }
        }
    }

    fun detach() {
        listeners.forEach { runCatching { it.remove() } }
        listeners.clear()
        syncedWalletsFromServer = false
        syncedTransactionsFromServer = false
    }

    fun upsertProfile(uid: String, profile: UserProfile) {
        val firestore = db ?: return
        firestore.collection("users").document(uid)
            .set(profile.toDto().toFirestoreMap(), SetOptions.merge())
            .addOnFailureListener { Log.w(TAG, "upsertProfile failed: ${it.message}") }
    }

    fun upsertWallet(uid: String, wallet: Wallet, profile: UserProfile?) {
        commitBatch(uid) { batch, userRef ->
            batch.set(userRef.collection("wallets").document(wallet.id), wallet.toDto().toFirestoreMap())
            profile?.let {
                batch.set(userRef, it.toDto().toFirestoreMap(), SetOptions.merge())
            }
        }
    }

    fun upsertCategory(uid: String, category: Category) {
        val firestore = db ?: return
        firestore.collection("users").document(uid)
            .collection("categories").document(category.id)
            .set(category.toDto().toFirestoreMap())
            .addOnFailureListener { Log.w(TAG, "upsertCategory failed: ${it.message}") }
    }

    fun commitTransactionWithWallets(
        uid: String,
        transaction: Transaction,
        affectedWallets: List<Wallet>,
        profile: UserProfile?
    ) {
        commitBatch(uid) { batch, userRef ->
            batch.set(
                userRef.collection("transactions").document(transaction.id),
                transaction.toDto().toFirestoreMap()
            )
            affectedWallets.forEach { w ->
                batch.set(userRef.collection("wallets").document(w.id), w.toDto().toFirestoreMap())
            }
            profile?.let {
                batch.set(userRef, it.toDto().toFirestoreMap(), SetOptions.merge())
            }
        }
    }

    fun deleteTransactionWithWallets(
        uid: String,
        transactionId: String,
        affectedWallets: List<Wallet>,
        profile: UserProfile?
    ) {
        commitBatch(uid) { batch, userRef ->
            batch.delete(userRef.collection("transactions").document(transactionId))
            affectedWallets.forEach { w ->
                batch.set(userRef.collection("wallets").document(w.id), w.toDto().toFirestoreMap())
            }
            profile?.let {
                batch.set(userRef, it.toDto().toFirestoreMap(), SetOptions.merge())
            }
        }
    }

    private fun commitBatch(
        uid: String,
        block: (WriteBatch, com.google.firebase.firestore.DocumentReference) -> Unit
    ) {
        val firestore = db ?: return
        val userRef = firestore.collection("users").document(uid)
        val batch = firestore.batch()
        block(batch, userRef)
        batch.commit().addOnFailureListener {
            Log.w(TAG, "Firestore batch commit failed: ${it.message}")
        }
    }

    private companion object {
        const val TAG = "FirestoreRemoteSync"
    }
}
