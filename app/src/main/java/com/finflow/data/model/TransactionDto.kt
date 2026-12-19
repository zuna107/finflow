package com.finflow.data.model

import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.utils.DateUtils
import kotlinx.serialization.Serializable

@Serializable
data class TransactionDto(
    val id: String = "",
    val type: String = "EXPENSE",
    val title: String = "",
    val amount: Double = 0.0,
    val date: String = "2026-03-15",
    val wallet_id: String? = null,
    val wallet_name: String? = null,
    val destination_wallet_id: String? = null,
    val destination_wallet_name: String? = null,
    val category_id: String = "others",
    val category_name: String = "Others",
    val category_icon: String = "grid",
    val note: String? = null,
    val source: String = "MANUAL"
) {
    fun toDomain() = Transaction(
        id = id,
        type = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE),
        title = title,
        amount = amount,
        date = DateUtils.parseIsoOrDefault(date),
        walletId = wallet_id,
        walletName = wallet_name,
        destinationWalletId = destination_wallet_id,
        destinationWalletName = destination_wallet_name,
        categoryId = category_id,
        categoryName = category_name,
        categoryIcon = category_icon,
        note = note,
        source = runCatching { TransactionSource.valueOf(source) }.getOrDefault(TransactionSource.MANUAL)
    )
}
