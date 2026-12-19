package com.finflow.domain.repository

import com.finflow.domain.model.Transaction
import kotlinx.coroutines.flow.StateFlow

interface TransactionRepository {
    val transactions: StateFlow<List<Transaction>>
    val currentBalance: StateFlow<Double>

    suspend fun addTransaction(transaction: Transaction): Result<Transaction>
    suspend fun updateTransaction(updated: Transaction): Result<Transaction>
    suspend fun deleteTransaction(transactionId: String): Result<Unit>
    suspend fun transferBetweenWallets(
        sourceWalletId: String,
        destinationWalletId: String,
        amount: Double,
        note: String?
    ): Result<Transaction>
}
