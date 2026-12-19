package com.finflow.domain.usecase

import com.finflow.domain.model.Transaction
import com.finflow.domain.repository.TransactionRepository

class TransferBetweenWalletsUseCase(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(
        sourceWalletId: String,
        destinationWalletId: String,
        amount: Double,
        note: String?
    ): Result<Transaction> {
        if (sourceWalletId == destinationWalletId) {
            return Result.failure(IllegalArgumentException("Dompet sumber dan tujuan tidak boleh sama"))
        }
        if (amount <= 0.0) {
            return Result.failure(IllegalArgumentException("Nominal transfer harus lebih dari 0"))
        }
        return transactionRepository.transferBetweenWallets(
            sourceWalletId = sourceWalletId,
            destinationWalletId = destinationWalletId,
            amount = amount,
            note = note
        )
    }
}
