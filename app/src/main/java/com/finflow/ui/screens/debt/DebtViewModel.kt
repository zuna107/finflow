package com.finflow.ui.screens.debt

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finflow.di.AppModule
import com.finflow.di.RepositoryModule
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.domain.repository.TransactionRepository
import com.finflow.domain.usecase.DeleteTransactionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DebtTab {
    HUTANG,
    BON
}

@Immutable
data class DebtUiState(
    val activeTab: DebtTab = DebtTab.HUTANG,
    val totalHutang: Double = 0.0,
    val totalBon: Double = 0.0,
    val hutangGroups: List<DebtViewModel.DebtGroupSummary> = emptyList(),
    val bonGroups: List<DebtViewModel.DebtGroupSummary> = emptyList(),
    val hutangTransactions: List<Transaction> = emptyList(),
    val bonTransactions: List<Transaction> = emptyList()
)

class DebtViewModel(
    private val transactionRepository: TransactionRepository = RepositoryModule.transactionRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase = AppModule.deleteTransactionUseCase
) : ViewModel() {

    private val _activeTab = MutableStateFlow(DebtTab.HUTANG)

    val uiState: StateFlow<DebtUiState> = combine(
        _activeTab,
        transactionRepository.transactions
    ) { tab, allTx ->
        val hutangList = allTx.filter { it.categoryName.equals("Hutang", ignoreCase = true) }
        val bonList = allTx.filter { it.categoryName.equals("Bon", ignoreCase = true) }

        val activeHutangGroups = settleDebtGroups(
            transactions = hutangList,
            isDebtCharge = { it.type != TransactionType.INCOME }
        )
        val computedTotalHutang = activeHutangGroups.values.sumOf { it.remaining }
        val activeHutangTxs = activeHutangGroups.values.flatMap { it.items }

        val activeBonGroups = settleDebtGroups(
            transactions = bonList,
            isDebtCharge = { it.isBonInitialRecord || it.type == TransactionType.INCOME }
        )
        val computedTotalBon = activeBonGroups.values.sumOf { it.remaining }
        val activeBonTxs = activeBonGroups.values.flatMap { it.items }

        DebtUiState(
            activeTab = tab,
            totalHutang = computedTotalHutang,
            totalBon = computedTotalBon,
            hutangGroups = activeHutangGroups.values.toList(),
            bonGroups = activeBonGroups.values.toList(),
            hutangTransactions = activeHutangTxs,
            bonTransactions = activeBonTxs
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DebtUiState()
    )

    fun selectTab(tab: DebtTab) {
        _activeTab.value = tab
    }

    fun deleteDebtTransaction(transactionId: String) {
        viewModelScope.launch {
            deleteTransactionUseCase(transactionId)
        }
    }

    @Immutable
    data class DebtGroupSummary(
        val key: String = "",
        val remaining: Double,
        val totalCharge: Double = remaining,
        val totalPaid: Double = 0.0,
        val primaryTransaction: Transaction? = null,
        val items: List<Transaction>
    )

    companion object {
        internal fun settleDebtGroups(
            transactions: List<Transaction>,
            isDebtCharge: (Transaction) -> Boolean
        ): Map<String, DebtGroupSummary> {
            if (transactions.isEmpty()) return emptyMap()

            val grouped = transactions.groupBy { extractDebtorKey(it) }
            val result = linkedMapOf<String, DebtGroupSummary>()

            grouped.forEach { (key, groupItems) ->
                if (key == "_general_") return@forEach
                val charge = groupItems.filter(isDebtCharge).sumOf { it.amount }
                val paid = groupItems.filterNot(isDebtCharge).sumOf { it.amount }
                val remaining = (charge - paid).coerceAtLeast(0.0)
                if (remaining > 0.0) {
                    result[key] = DebtGroupSummary(
                        key = key,
                        remaining = remaining,
                        totalCharge = charge,
                        totalPaid = paid,
                        primaryTransaction = groupItems.firstOrNull(isDebtCharge) ?: groupItems.first(),
                        items = groupItems
                    )
                }
            }

            // Apply generic/un-named payments FIFO or keep unmatched generic charges
            grouped["_general_"]?.let { generalItems ->
                val genCharge = generalItems.filter(isDebtCharge).sumOf { it.amount }
                var extraPayment = (generalItems.filterNot(isDebtCharge).sumOf { it.amount } - genCharge).coerceAtLeast(0.0)
                if (extraPayment > 0.0) {
                    result.keys.toList().forEach { k ->
                        if (extraPayment <= 0.0) return@forEach
                        val current = result[k] ?: return@forEach
                        val applied = minOf(current.remaining, extraPayment)
                        extraPayment -= applied
                        val nextRemaining = (current.remaining - applied).coerceAtLeast(0.0)
                        if (nextRemaining <= 0.0) {
                            result.remove(k)
                        } else {
                            result[k] = current.copy(
                                remaining = nextRemaining,
                                totalPaid = current.totalPaid + applied
                            )
                        }
                    }
                }
                val genRemaining = (genCharge - generalItems.filterNot(isDebtCharge).sumOf { it.amount }).coerceAtLeast(0.0)
                if (genRemaining > 0.0) {
                    result["_general_"] = DebtGroupSummary(
                        key = "_general_",
                        remaining = genRemaining,
                        totalCharge = genCharge,
                        totalPaid = generalItems.filterNot(isDebtCharge).sumOf { it.amount },
                        primaryTransaction = generalItems.firstOrNull(isDebtCharge) ?: generalItems.first(),
                        items = generalItems
                    )
                }
            }
            return result
        }

        private fun extractDebtorKey(tx: Transaction): String {
            val ignored = setOf(
                "hutang", "utang", "bayar", "pelunasan", "lunas", "lunasi", "cicil", "pinjam",
                "ngutang", "bon", "aku", "saya", "gue", "gw", "cash", "tunai", "dana", "gopay",
                "bca", "bri", "bni", "mandiri", "shopeepay", "ovo", "rp", "dari", "ke",
                "sebesar", "sama"
            )
            val tokens = "${tx.title} ${tx.note.orEmpty()}"
                .lowercase()
                .replace(Regex("[^a-z0-9\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() && it !in ignored && it.any(Char::isLetter) }
            return tokens.firstOrNull() ?: "_general_"
        }
    }
}
