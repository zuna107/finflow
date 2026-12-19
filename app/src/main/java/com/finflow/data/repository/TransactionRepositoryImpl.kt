package com.finflow.data.repository

import com.finflow.data.remote.FirestoreDataSource
import com.finflow.domain.model.Transaction
import com.finflow.domain.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class TransactionRepositoryImpl(
    private val firestoreDataSource: FirestoreDataSource
) : TransactionRepository {

    override val transactions: StateFlow<List<Transaction>> = firestoreDataSource.transactions
    override val currentBalance: StateFlow<Double> = firestoreDataSource.currentBalance

    override suspend fun addTransaction(transaction: Transaction): Result<Transaction> =
        withContext(Dispatchers.IO) {
            runCatching {
                firestoreDataSource.executeCreateTransactionBatch(transaction)
            }
        }

    override suspend fun updateTransaction(updated: Transaction): Result<Transaction> =
        withContext(Dispatchers.IO) {
            runCatching {
                firestoreDataSource.executeUpdateTransactionBatch(updated)
            }
        }

    override suspend fun deleteTransaction(transactionId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                firestoreDataSource.executeDeleteTransactionBatch(transactionId)
            }
        }

    override suspend fun transferBetweenWallets(
        sourceWalletId: String,
        destinationWalletId: String,
        amount: Double,
        note: String?
    ): Result<Transaction> = withContext(Dispatchers.IO) {
        runCatching {
            firestoreDataSource.executeTransferBatch(
                sourceWalletId = sourceWalletId,
                destinationWalletId = destinationWalletId,
                amount = amount,
                note = note
            )
        }
    }
}
