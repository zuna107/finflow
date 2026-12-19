package com.finflow.domain.usecase

import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.domain.repository.TransactionRepository

data class DashboardSummary(
    val currentBalance: Double,
    val totalIncomeMonth: Double,
    val totalExpenseMonth: Double,
    val monthlyTransactionCount: Int,
    val todayTransactions: List<Transaction>,
    val todayTotalDelta: Double
)

class GetDashboardDataUseCase(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(allTransactions: List<Transaction>, currentBalance: Double): DashboardSummary {
        val regularTransactions = allTransactions.filter {
            it.type != TransactionType.TRANSFER &&
                !it.categoryName.equals("Hutang", ignoreCase = true) &&
                !it.categoryName.equals("Bon", ignoreCase = true)
        }

        val totalIncome = regularTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }

        val totalExpense = regularTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val todayDelta = totalIncome - totalExpense

        return DashboardSummary(
            currentBalance = currentBalance,
            totalIncomeMonth = totalIncome,
            totalExpenseMonth = totalExpense,
            monthlyTransactionCount = regularTransactions.size,
            todayTransactions = regularTransactions,
            todayTotalDelta = todayDelta
        )
    }
}
