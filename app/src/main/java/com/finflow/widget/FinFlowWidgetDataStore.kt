package com.finflow.widget

import android.content.Context
import com.finflow.data.local.LocalCacheDataSource
import com.finflow.di.RepositoryModule
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.domain.model.Wallet
import com.google.firebase.auth.FirebaseAuth

data class WidgetOverviewData(
    val isLoggedIn: Boolean,
    val currentBalance: Double,
    val totalIncome: Double,
    val totalExpense: Double,
    val latestTransactions: List<Transaction>
)

object FinFlowWidgetDataStore {

    fun extractWidgetSummary(
        transactions: List<Transaction>,
        wallets: List<Wallet>,
        fallbackBalance: Double,
        isLoggedIn: Boolean = true
    ): WidgetOverviewData {
        val totalBalance = if (wallets.isNotEmpty()) wallets.sumOf { it.balance } else fallbackBalance
        val regularTransactions = transactions
            .filter {
                it.type != TransactionType.TRANSFER &&
                    !it.categoryName.equals("Hutang", ignoreCase = true) &&
                    !it.categoryName.equals("Bon", ignoreCase = true)
            }
            .sortedWith(Transaction.chronoComparator)
        val totalIncome = regularTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = regularTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        return WidgetOverviewData(
            isLoggedIn = isLoggedIn,
            currentBalance = totalBalance,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            latestTransactions = regularTransactions.take(3)
        )
    }

    fun loadForWidgets(context: Context): WidgetOverviewData {
        val firestore = RepositoryModule.firestoreDataSource
        if (firestore.userProfile.value != null) {
            return extractWidgetSummary(
                transactions = firestore.transactions.value,
                wallets = firestore.wallets.value,
                fallbackBalance = firestore.currentBalance.value,
                isLoggedIn = true
            )
        }
        val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            return WidgetOverviewData(
                isLoggedIn = false,
                currentBalance = 0.0,
                totalIncome = 0.0,
                totalExpense = 0.0,
                latestTransactions = emptyList()
            )
        }
        val cache = LocalCacheDataSource().apply { init(context.applicationContext) }
        val snapshot = cache.load(uid) ?: return WidgetOverviewData(
            isLoggedIn = true,
            currentBalance = 0.0,
            totalIncome = 0.0,
            totalExpense = 0.0,
            latestTransactions = emptyList()
        )
        return extractWidgetSummary(
            transactions = snapshot.transactions.map { it.toDomain() },
            wallets = snapshot.wallets.map { it.toDomain() },
            fallbackBalance = snapshot.profile?.current_balance ?: 0.0,
            isLoggedIn = true
        )
    }
}
