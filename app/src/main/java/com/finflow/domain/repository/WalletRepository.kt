package com.finflow.domain.repository

import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import kotlinx.coroutines.flow.StateFlow

interface WalletRepository {
    val wallets: StateFlow<List<Wallet>>

    suspend fun addWallet(
        name: String,
        subtitle: String,
        type: WalletType,
        initialBalance: Double,
        colorHex: String
    ): Result<Wallet>

    suspend fun getOrProvisionWalletByName(name: String): Wallet
}
