package com.finflow.domain.model

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER,
    BON_RECORD
}

enum class TransactionSource {
    MANUAL,
    AI_RECEIPT,
    VOICE_COMMAND
}

@Immutable
data class Transaction(
    val id: String,
    val type: TransactionType = TransactionType.EXPENSE,
    val title: String,
    val amount: Double,
    val date: LocalDate = LocalDate.now(),
    val walletId: String? = null,
    val walletName: String? = null,
    val destinationWalletId: String? = null,
    val destinationWalletName: String? = null,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String = "utensils",
    val note: String? = null,
    val source: TransactionSource = TransactionSource.MANUAL
) {
    val isBonInitialRecord: Boolean
        get() = categoryName.equals("Bon", ignoreCase = true) &&
            (type == TransactionType.BON_RECORD || walletId == null)

    val affectsWalletAndGlobalBalance: Boolean
        get() = type != TransactionType.BON_RECORD && type != TransactionType.TRANSFER && walletId != null

    /** Extracts monotonic epoch millis from sortable IDs (`tx_<millis>_<rand>`), defaulting to 0L for legacy IDs. */
    fun createdTimestampForSort(): Long =
        id.split('_').firstNotNullOfOrNull { it.toLongOrNull() } ?: 0L

    companion object {
        private val lastGeneratedMs = AtomicLong(0L)

        fun nextSortableId(prefix: String = "tx"): String {
            val ts = lastGeneratedMs.updateAndGet { prev ->
                val now = System.currentTimeMillis()
                if (now > prev) now else prev + 1L
            }
            return "${prefix}_${ts}_${UUID.randomUUID().toString().take(4)}"
        }

        val chronoComparator: Comparator<Transaction> =
            compareByDescending<Transaction> { it.date }
                .thenByDescending { it.createdTimestampForSort() }
    }
}
