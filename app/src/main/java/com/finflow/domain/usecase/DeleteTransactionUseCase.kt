package com.finflow.domain.usecase

import com.finflow.domain.repository.TransactionRepository

class DeleteTransactionUseCase(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(transactionId: String): Result<Unit> {
        return transactionRepository.deleteTransaction(transactionId)
    }
}
