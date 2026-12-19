package com.finflow.data.repository

import com.finflow.data.remote.FirestoreDataSource
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import com.finflow.domain.repository.WalletRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class WalletRepositoryImpl(
    private val firestoreDataSource: FirestoreDataSource
) : WalletRepository {

    override val wallets: StateFlow<List<Wallet>> = firestoreDataSource.wallets

    override suspend fun addWallet(
        name: String,
        subtitle: String,
        type: WalletType,
        initialBalance: Double,
        colorHex: String
    ): Result<Wallet> = withContext(Dispatchers.IO) {
        runCatching {
            require(name.trim().isNotEmpty()) { "Nama dompet wajib diisi" }
            firestoreDataSource.createWallet(
                name = name,
                subtitle = subtitle,
                type = type,
                initialBalance = initialBalance,
                colorHex = colorHex
            )
        }
    }

    override suspend fun getOrProvisionWalletByName(name: String): Wallet =
        withContext(Dispatchers.IO) {
            firestoreDataSource.getOrProvisionWallet(name)
        }
}
