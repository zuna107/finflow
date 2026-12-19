package com.finflow.data.remote

import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.domain.model.Wallet
import java.time.LocalDate
import java.util.UUID

internal data class BatchMutationResult(
    val updatedWallets: List<Wallet>,
    val updatedTransactions: List<Transaction>,
    val affectedWallets: List<Wallet>,
    val mutatedTransaction: Transaction?
)

internal object FirestoreTransactionOps {

    fun create(
        transaction: Transaction,
        wallets: List<Wallet>,
        transactions: List<Transaction>
    ): BatchMutationResult {
        require(transaction.amount.isFinite() && transaction.amount > 0.0) {
            "Transaction amount must be positive and finite"
        }
        val delta = computeBalanceDelta(transaction)
        val affected = mutableListOf<Wallet>()
        val nextWallets = if (delta != 0.0 && transaction.walletId != null) {
            wallets.map { w ->
                if (w.id == transaction.walletId) w.copy(balance = w.balance + delta).also(affected::add) else w
            }
        } else {
            wallets
        }
        return BatchMutationResult(
            updatedWallets = nextWallets,
            updatedTransactions = (listOf(transaction) + transactions).sortedWith(Transaction.chronoComparator),
            affectedWallets = affected,
            mutatedTransaction = transaction
        )
    }

    fun delete(
        transactionId: String,
        wallets: List<Wallet>,
        transactions: List<Transaction>
    ): BatchMutationResult? {
        val target = transactions.firstOrNull { it.id == transactionId } ?: return null
        val affected = mutableListOf<Wallet>()
        val nextWallets = if (target.type == TransactionType.TRANSFER) {
            wallets.map { w ->
                when (w.id) {
                    target.walletId -> w.copy(balance = w.balance + target.amount).also(affected::add)
                    target.destinationWalletId -> w.copy(balance = w.balance - target.amount).also(affected::add)
                    else -> w
                }
            }
        } else {
            val revertDelta = -computeBalanceDelta(target)
            if (revertDelta != 0.0 && target.walletId != null) {
                wallets.map { w ->
                    if (w.id == target.walletId) w.copy(balance = w.balance + revertDelta).also(affected::add) else w
                }
            } else wallets
        }
        return BatchMutationResult(
            updatedWallets = nextWallets,
            updatedTransactions = transactions.filterNot { it.id == transactionId },
            affectedWallets = affected,
            mutatedTransaction = target
        )
    }

    fun update(
        updated: Transaction,
        wallets: List<Wallet>,
        transactions: List<Transaction>
    ): BatchMutationResult {
        val old = transactions.firstOrNull { it.id == updated.id }
            ?: return create(updated, wallets, transactions)
        val oldDelta = computeBalanceDelta(old)
        val newDelta = computeBalanceDelta(updated)
        val affected = mutableListOf<Wallet>()
        val nextWallets = wallets.map { wallet ->
            var nextBalance = wallet.balance
            if (old.walletId != null && wallet.id == old.walletId) nextBalance -= oldDelta
            if (updated.walletId != null && wallet.id == updated.walletId) nextBalance += newDelta
            if (nextBalance != wallet.balance) wallet.copy(balance = nextBalance).also(affected::add) else wallet
        }
        return BatchMutationResult(
            updatedWallets = nextWallets,
            updatedTransactions = transactions.map { if (it.id == updated.id) updated else it }.sortedWith(Transaction.chronoComparator),
            affectedWallets = affected,
            mutatedTransaction = updated
        )
    }

    fun transfer(
        sourceWalletId: String,
        destinationWalletId: String,
        amount: Double,
        note: String?,
        wallets: List<Wallet>,
        transactions: List<Transaction>
    ): BatchMutationResult {
        require(sourceWalletId != destinationWalletId) { "Source and destination wallets must differ" }
        require(amount > 0.0) { "Transfer amount must be positive" }
        val source = wallets.firstOrNull { it.id == sourceWalletId }
            ?: throw IllegalArgumentException("Source wallet not found")
        val dest = wallets.firstOrNull { it.id == destinationWalletId }
            ?: throw IllegalArgumentException("Destination wallet not found")

        val affected = mutableListOf<Wallet>()
        val nextWallets = wallets.map { w ->
            when (w.id) {
                sourceWalletId -> w.copy(balance = w.balance - amount).also(affected::add)
                destinationWalletId -> w.copy(balance = w.balance + amount).also(affected::add)
                else -> w
            }
        }
        val transferTx = Transaction(
            id = Transaction.nextSortableId("tx_transfer"),
            type = TransactionType.TRANSFER,
            title = "Transfer ${source.name} -> ${dest.name}",
            amount = amount,
            date = LocalDate.now(),
            walletId = source.id,
            walletName = source.name,
            destinationWalletId = dest.id,
            destinationWalletName = dest.name,
            categoryId = "transfer",
            categoryName = "Transfer",
            categoryIcon = "wallet",
            note = note,
            source = TransactionSource.MANUAL
        )
        return BatchMutationResult(
            updatedWallets = nextWallets,
            updatedTransactions = (listOf(transferTx) + transactions).sortedWith(Transaction.chronoComparator),
            affectedWallets = affected,
            mutatedTransaction = transferTx
        )
    }

    private fun computeBalanceDelta(tx: Transaction): Double {
        if (tx.isBonInitialRecord || tx.walletId == null) return 0.0
        return when (tx.type) {
            TransactionType.INCOME -> tx.amount
            TransactionType.EXPENSE -> -tx.amount
            TransactionType.BON_RECORD, TransactionType.TRANSFER -> 0.0
        }
    }
}
