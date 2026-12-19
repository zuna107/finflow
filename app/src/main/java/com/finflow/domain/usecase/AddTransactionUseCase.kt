package com.finflow.domain.usecase

import com.finflow.domain.model.CategoryType
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.domain.repository.CategoryRepository
import com.finflow.domain.repository.TransactionRepository
import com.finflow.domain.repository.WalletRepository
import java.time.LocalDate

class AddTransactionUseCase(
    private val transactionRepository: TransactionRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(
        type: TransactionType,
        title: String,
        amount: Double,
        date: LocalDate,
        walletNameOrNull: String?,
        categoryName: String,
        note: String?,
        source: TransactionSource = TransactionSource.MANUAL
    ): Result<Transaction> {
        if (title.trim().isEmpty()) {
            return Result.failure(IllegalArgumentException("Judul transaksi wajib diisi"))
        }
        if (amount <= 0.0) {
            return Result.failure(IllegalArgumentException("Nominal harus lebih dari 0"))
        }

        val resolvedCategory = categoryRepository.categories.value
            .firstOrNull { it.name.equals(categoryName.trim(), ignoreCase = true) }
            ?: categoryRepository.addCustomCategory(
                name = categoryName.trim().ifEmpty { "Others" },
                type = if (type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
            ).getOrElse { categoryRepository.findByNameOrDefault("Others") }

        val isDebtCategory = resolvedCategory.name.equals("Bon", ignoreCase = true) ||
            resolvedCategory.name.equals("Hutang", ignoreCase = true)
        val isNoWalletDebt = isDebtCategory &&
            type != TransactionType.INCOME &&
            (type == TransactionType.BON_RECORD || walletNameOrNull.isNullOrBlank())

        val resolvedWallet = if (isNoWalletDebt) {
            null
        } else {
            val targetName = walletNameOrNull?.trim().takeUnless { it.isNullOrEmpty() } ?: "Cash"
            walletRepository.getOrProvisionWalletByName(targetName)
        }

        val finalType = if (isNoWalletDebt) TransactionType.BON_RECORD else type

        val tx = Transaction(
            id = Transaction.nextSortableId("tx"),
            type = finalType,
            title = title.trim(),
            amount = amount,
            date = date,
            walletId = resolvedWallet?.id,
            walletName = resolvedWallet?.name,
            categoryId = resolvedCategory.id,
            categoryName = resolvedCategory.name,
            categoryIcon = resolvedCategory.iconName,
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            source = source
        )
        return transactionRepository.addTransaction(tx)
    }
}
