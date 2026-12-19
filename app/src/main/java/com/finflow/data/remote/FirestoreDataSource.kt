package com.finflow.data.remote

import com.finflow.data.local.LocalCacheDataSource
import com.finflow.domain.model.Category
import com.finflow.domain.model.CategoryType
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.UserProfile
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class FirestoreDataSource(
    private val localCache: LocalCacheDataSource = LocalCacheDataSource()
) {
    private val remoteSync = FirestoreRemoteSync()

    @Volatile
    private var activeUid: String? = null

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _currentBalance = MutableStateFlow(0.0)
    val currentBalance: StateFlow<Double> = _currentBalance.asStateFlow()

    private val _wallets = MutableStateFlow<List<Wallet>>(emptyList())
    val wallets: StateFlow<List<Wallet>> = _wallets.asStateFlow()

    private val _categories = MutableStateFlow(FirestoreSeedData.seedCategories())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    @Synchronized
    fun bindUserSession(uid: String, fallbackProfile: UserProfile) {
        if (activeUid == uid && _userProfile.value != null) return
        activeUid = uid

        val cached = localCache.load(uid)
        val cachedWallets = cached?.wallets?.map { it.toDomain() }.orEmpty()
        val cachedTxs = cached?.transactions?.map { it.toDomain() }.orEmpty()
            .sortedWith(Transaction.chronoComparator)
        val cachedCats = cached?.categories?.map { it.toDomain() }.orEmpty()
        val mergedCats = if (cachedCats.isNotEmpty()) {
            (FirestoreSeedData.seedCategories() + cachedCats).distinctBy { it.id.lowercase() }
        } else {
            FirestoreSeedData.seedCategories()
        }

        val resolvedBalance = if (cachedWallets.isNotEmpty()) {
            cachedWallets.sumOf { it.balance }
        } else {
            cached?.profile?.current_balance ?: fallbackProfile.currentBalance
        }
        val baseProfile = (cached?.profile?.toDomain() ?: fallbackProfile).let { existing ->
            existing.copy(
                uid = uid,
                email = fallbackProfile.email.ifBlank { existing.email },
                displayName = fallbackProfile.displayName.ifBlank { existing.displayName },
                photoUrl = fallbackProfile.photoUrl ?: existing.photoUrl,
                currentBalance = resolvedBalance
            )
        }

        _wallets.value = cachedWallets
        _transactions.value = cachedTxs
        _categories.value = mergedCats
        _currentBalance.value = resolvedBalance
        _userProfile.value = baseProfile

        persistLocalSnapshot()
        remoteSync.upsertProfile(uid, baseProfile)
        remoteSync.attach(
            uid = uid,
            seedCategories = FirestoreSeedData.seedCategories(),
            onProfileLoaded = { remoteProfile ->
                synchronized(this) {
                    if (activeUid != uid) return@synchronized
                    val balance = if (_wallets.value.isNotEmpty()) _wallets.value.sumOf { it.balance } else remoteProfile.currentBalance
                    _currentBalance.value = balance
                    _userProfile.value = remoteProfile.copy(currentBalance = balance)
                    persistLocalSnapshot()
                }
            },
            onWalletsLoaded = { remoteWallets ->
                synchronized(this) {
                    if (activeUid != uid) return@synchronized
                    _wallets.value = remoteWallets
                    syncTotalBalance()
                    persistLocalSnapshot()
                }
            },
            onCategoriesLoaded = { merged ->
                synchronized(this) {
                    if (activeUid != uid) return@synchronized
                    _categories.value = merged
                    persistLocalSnapshot()
                }
            },
            onTransactionsLoaded = { remoteTxs ->
                synchronized(this) {
                    if (activeUid != uid) return@synchronized
                    _transactions.value = remoteTxs
                    persistLocalSnapshot()
                }
            }
        )
    }

    @Synchronized
    fun clearSession() {
        activeUid = null
        remoteSync.detach()
        _userProfile.value = null
        _currentBalance.value = 0.0
        _wallets.value = emptyList()
        _categories.value = FirestoreSeedData.seedCategories()
        _transactions.value = emptyList()
    }

    @Synchronized
    fun updateUserProfile(profile: UserProfile?) {
        _userProfile.value = profile
        if (profile != null) {
            _currentBalance.value = profile.currentBalance
            activeUid?.let { uid ->
                remoteSync.upsertProfile(uid, profile)
                persistLocalSnapshot()
            }
        }
    }

    @Synchronized
    fun createWallet(
        name: String,
        subtitle: String,
        type: WalletType,
        initialBalance: Double,
        colorHex: String
    ): Wallet {
        val safeName = name.trim().take(60)
        require(safeName.isNotEmpty()) { "Wallet name cannot be blank" }
        require(initialBalance.isFinite()) { "Wallet balance must be finite" }
        val icon = when (type) {
            WalletType.BANK -> "building_bank"
            WalletType.E_WALLET -> "wallet"
            WalletType.CASH -> "banknote"
        }
        val slug = safeName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
            .ifEmpty { UUID.randomUUID().toString() }
        val uniqueId = if (_wallets.value.any { it.id == slug }) "${slug}_${UUID.randomUUID().toString().take(4)}" else slug
        val newWallet = Wallet(
            id = uniqueId,
            name = safeName,
            subtitle = subtitle.trim().take(80).ifEmpty { type.label },
            type = type,
            balance = initialBalance,
            colorHex = colorHex,
            iconName = icon
        )
        _wallets.value = _wallets.value + newWallet
        syncTotalBalance()
        persistLocalSnapshot()
        activeUid?.let { uid -> remoteSync.upsertWallet(uid, newWallet, _userProfile.value) }
        return newWallet
    }

    @Synchronized
    fun getOrProvisionWallet(name: String): Wallet {
        val existing = _wallets.value.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
        if (existing != null) return existing
        return createWallet(
            name = name.trim(),
            subtitle = "Auto-provisioned Wallet",
            type = WalletType.E_WALLET,
            initialBalance = 0.0,
            colorHex = "#1E2530"
        )
    }

    @Synchronized
    fun addCustomCategory(name: String, type: CategoryType): Category {
        val trimmed = name.trim()
        val existing = _categories.value.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
        if (existing != null) return existing
        val slug = trimmed.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
            .ifEmpty { UUID.randomUUID().toString() }
        val newCat = Category(
            id = slug,
            name = trimmed,
            type = type,
            iconName = "grid",
            colorHex = "#EDE9FE",
            isCustom = true
        )
        _categories.value = _categories.value + newCat
        persistLocalSnapshot()
        activeUid?.let { uid -> remoteSync.upsertCategory(uid, newCat) }
        return newCat
    }

    @Synchronized
    fun executeCreateTransactionBatch(transaction: Transaction): Transaction {
        val res = FirestoreTransactionOps.create(transaction, _wallets.value, _transactions.value)
        _wallets.value = res.updatedWallets
        _transactions.value = res.updatedTransactions
        syncTotalBalance()
        persistLocalSnapshot()
        activeUid?.let { uid ->
            remoteSync.commitTransactionWithWallets(uid, transaction, res.affectedWallets, _userProfile.value)
        }
        return transaction
    }

    @Synchronized
    fun executeDeleteTransactionBatch(transactionId: String) {
        val res = FirestoreTransactionOps.delete(transactionId, _wallets.value, _transactions.value) ?: return
        _wallets.value = res.updatedWallets
        _transactions.value = res.updatedTransactions
        syncTotalBalance()
        persistLocalSnapshot()
        activeUid?.let { uid ->
            remoteSync.deleteTransactionWithWallets(uid, transactionId, res.affectedWallets, _userProfile.value)
        }
    }

    @Synchronized
    fun executeUpdateTransactionBatch(updated: Transaction): Transaction {
        val res = FirestoreTransactionOps.update(updated, _wallets.value, _transactions.value)
        _wallets.value = res.updatedWallets
        _transactions.value = res.updatedTransactions
        syncTotalBalance()
        persistLocalSnapshot()
        activeUid?.let { uid ->
            remoteSync.commitTransactionWithWallets(uid, updated, res.affectedWallets, _userProfile.value)
        }
        return updated
    }

    @Synchronized
    fun executeTransferBatch(
        sourceWalletId: String,
        destinationWalletId: String,
        amount: Double,
        note: String?
    ): Transaction {
        val res = FirestoreTransactionOps.transfer(
            sourceWalletId, destinationWalletId, amount, note, _wallets.value, _transactions.value
        )
        val transferTx = res.mutatedTransaction!!
        _wallets.value = res.updatedWallets
        _transactions.value = res.updatedTransactions
        persistLocalSnapshot()
        activeUid?.let { uid ->
            remoteSync.commitTransactionWithWallets(uid, transferTx, res.affectedWallets, _userProfile.value)
        }
        return transferTx
    }

    private fun syncTotalBalance() {
        val total = _wallets.value.sumOf { it.balance }
        _currentBalance.value = total
        _userProfile.value = _userProfile.value?.copy(currentBalance = total)
    }

    private fun persistLocalSnapshot() {
        val uid = activeUid ?: return
        localCache.save(
            uid = uid,
            profile = _userProfile.value,
            wallets = _wallets.value,
            categories = _categories.value,
            transactions = _transactions.value
        )
    }
}
