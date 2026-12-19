package com.finflow.ui.screens.transaction

import androidx.compose.runtime.Immutable
import com.finflow.data.model.ReceiptExtractionResult
import com.finflow.data.model.ScanUiState
import com.finflow.domain.model.Category
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import com.finflow.utils.CurrencyFormatter
import com.finflow.utils.DateUtils
import java.time.LocalDate
import kotlin.math.roundToLong

enum class ReviewMode {
    CREATE,
    EDIT,
    DEBT_REVIEW
}

@Immutable
data class ReviewFormState(
    val mode: ReviewMode = ReviewMode.CREATE,
    val editingTransaction: Transaction? = null,
    val isIncomeTab: Boolean = false,
    val title: String = "",
    val amountInput: String = "",
    val dateInput: String = "",
    val selectedWalletName: String? = null,
    val selectedCategoryName: String = "",
    val isCategoryDropdownExpanded: Boolean = false,
    val categorySearchQuery: String = "",
    val note: String = "",
    val source: TransactionSource = TransactionSource.MANUAL,
    val errorMessage: String? = null
)

const val VOICE_SPEAKING_THRESHOLD = 0.16f

fun normalizeVoiceRmsDb(rmsDb: Float): Float = ((rmsDb + 2f) / 12f).coerceIn(0f, 1f)

@Immutable
data class VoicePopupState(
    val isVisible: Boolean = false,
    val isListening: Boolean = false,
    val voiceLevel: Float = 0f,
    val transcript: String = "",
    val parsedResult: ReceiptExtractionResult? = null
)

@Immutable
data class TransactionUiState(
    val showAddTransactionSheet: Boolean = false,
    val showMediaSourceSheet: Boolean = false,
    val voicePopup: VoicePopupState = VoicePopupState(),
    val scanUiState: ScanUiState = ScanUiState.Idle,
    val reviewForm: ReviewFormState = ReviewFormState(),
    val wallets: List<Wallet> = emptyList(),
    val categories: List<Category> = emptyList()
)

internal fun buildVoiceReviewFormState(parsed: ReceiptExtractionResult): ReviewFormState {
    val isDebtOrBon = parsed.category.equals("Hutang", ignoreCase = true) ||
        parsed.category.equals("Bon", ignoreCase = true)
    return ReviewFormState(
        mode = if (isDebtOrBon) ReviewMode.DEBT_REVIEW else ReviewMode.CREATE,
        editingTransaction = null,
        isIncomeTab = parsed.is_income || parsed.raw_note?.lowercase()?.contains("bayar hutang") == true,
        title = parsed.merchant,
        amountInput = parsed.total_amount.roundToLong().takeIf { it > 0 }?.toString().orEmpty(),
        dateInput = DateUtils.formatDayMonthYear(DateUtils.parseIsoOrDefault(parsed.date)),
        selectedWalletName = parsed.suggested_wallet,
        selectedCategoryName = parsed.category,
        isCategoryDropdownExpanded = false,
        categorySearchQuery = "",
        note = parsed.raw_note ?: "",
        source = TransactionSource.VOICE_COMMAND
    )
}

internal fun buildSettleDebtFormState(
    debtTx: Transaction,
    remainingAmount: Double,
    isBon: Boolean
): ReviewFormState = ReviewFormState(
    mode = ReviewMode.DEBT_REVIEW,
    editingTransaction = null,
    isIncomeTab = !isBon,
    title = if (isBon) "Bayar ${debtTx.title}" else "Pelunasan ${debtTx.title}",
    amountInput = remainingAmount.roundToLong().takeIf { it > 0 }?.toString().orEmpty(),
    dateInput = DateUtils.formatDayMonthYear(LocalDate.now()),
    selectedWalletName = debtTx.walletName ?: "Cash",
    selectedCategoryName = if (isBon) "Bon" else "Hutang",
    isCategoryDropdownExpanded = false,
    categorySearchQuery = "",
    note = debtTx.note ?: debtTx.title,
    source = TransactionSource.MANUAL
)

internal fun buildEditTransactionFormState(tx: Transaction): ReviewFormState = ReviewFormState(
    mode = ReviewMode.EDIT,
    editingTransaction = tx,
    isIncomeTab = tx.type == TransactionType.INCOME,
    title = tx.title,
    amountInput = tx.amount.roundToLong().takeIf { it > 0 }?.toString().orEmpty(),
    dateInput = DateUtils.formatDayMonthYear(tx.date),
    selectedWalletName = tx.walletName,
    selectedCategoryName = tx.categoryName,
    isCategoryDropdownExpanded = false,
    categorySearchQuery = "",
    note = tx.note ?: "",
    source = tx.source
)

internal fun buildReceiptReviewFormState(extracted: ReceiptExtractionResult): ReviewFormState {
    val customCat = extracted.suggested_custom_category
    val categoryToUse = if (extracted.category == "Others" && !customCat.isNullOrBlank()) customCat else extracted.category
    return ReviewFormState(
        mode = ReviewMode.CREATE,
        title = extracted.merchant,
        amountInput = extracted.total_amount.roundToLong().takeIf { it > 0 }?.toString().orEmpty(),
        dateInput = DateUtils.formatDayMonthYear(DateUtils.parseIsoOrDefault(extracted.date)),
        selectedWalletName = extracted.suggested_wallet ?: "Cash",
        selectedCategoryName = categoryToUse,
        isCategoryDropdownExpanded = false,
        note = extracted.raw_note ?: "Pembelian ${extracted.merchant}",
        source = TransactionSource.AI_RECEIPT
    )
}

internal fun validateDebtAndCashBalance(
    txType: TransactionType,
    categoryName: String,
    walletName: String?,
    amount: Double,
    wallets: List<Wallet>,
    editingTx: Transaction?
): String? {
    if (txType != TransactionType.EXPENSE || walletName.isNullOrBlank()) return null
    val targetWallet = wallets.firstOrNull { it.name.equals(walletName, ignoreCase = true) } ?: return null
    val oldRefundOnSameWallet = if (editingTx != null &&
        editingTx.walletId == targetWallet.id &&
        editingTx.type == TransactionType.EXPENSE &&
        !editingTx.isBonInitialRecord
    ) editingTx.amount else if (editingTx != null &&
        editingTx.walletId == targetWallet.id &&
        editingTx.type == TransactionType.INCOME
    ) -editingTx.amount else 0.0

    val available = targetWallet.balance + oldRefundOnSameWallet
    val isCashWallet = targetWallet.type == WalletType.CASH || targetWallet.name.equals("Cash", ignoreCase = true)
    val isDebtCat = categoryName.equals("Hutang", ignoreCase = true) || categoryName.equals("Bon", ignoreCase = true)

    if (available < amount && (isCashWallet || isDebtCat)) {
        val availText = CurrencyFormatter.formatIdr(available.coerceAtLeast(0.0), useDotSeparator = true)
        return if (isDebtCat) {
            "Saldo ${targetWallet.name} ($availText) tidak cukup dan tidak boleh minus. Untuk hutang lama/tempo dulu, ubah WALLET ke \"Tanpa Wallet\"."
        } else {
            "Saldo ${targetWallet.name} ($availText) tidak mencukupi untuk pengeluaran ini."
        }
    }
    return null
}

internal fun resolveWalletOnCategorySelect(
    form: ReviewFormState,
    categoryName: String,
    wallets: List<Wallet>
): String? {
    val isPayingBon = form.note.contains("bayar", ignoreCase = true) ||
        form.title.contains("bayar", ignoreCase = true)
    val parsedDate = DateUtils.parseIsoOrDefault(form.dateInput, LocalDate.now())
    val amount = CurrencyFormatter.parseIdrInput(form.amountInput)
    val currentWalletBalance = wallets
        .firstOrNull { w -> w.name.equals(form.selectedWalletName, ignoreCase = true) }?.balance ?: 0.0
    val shouldDefaultNoWalletHutang = categoryName.equals("Hutang", ignoreCase = true) &&
        !form.isIncomeTab &&
        (parsedDate.isBefore(LocalDate.now()) || (form.selectedWalletName != null && amount > currentWalletBalance))

    return when {
        categoryName.equals("Bon", ignoreCase = true) && !isPayingBon -> null
        shouldDefaultNoWalletHutang -> null
        else -> form.selectedWalletName
    }
}

internal data class ResolvedTransactionPayload(
    val type: TransactionType,
    val amount: Double,
    val date: LocalDate,
    val categoryName: String,
    val validationError: String?
)

internal fun resolveTransactionFormPayload(
    form: ReviewFormState,
    wallets: List<Wallet>
): ResolvedTransactionPayload {
    val amount = CurrencyFormatter.parseIdrInput(form.amountInput)
    val parsedDate = DateUtils.parseIsoOrDefault(form.dateInput, LocalDate.now())
    val isNoWalletDebt = (form.selectedCategoryName.equals("Bon", ignoreCase = true) ||
        form.selectedCategoryName.equals("Hutang", ignoreCase = true)) &&
        !form.isIncomeTab &&
        form.selectedWalletName == null
    val txType = when {
        isNoWalletDebt -> TransactionType.BON_RECORD
        form.isIncomeTab -> TransactionType.INCOME
        else -> TransactionType.EXPENSE
    }
    val catName = if (form.selectedCategoryName == "Select category" || form.selectedCategoryName.isBlank()) {
        form.categorySearchQuery.trim().ifEmpty { "Food" }
    } else form.selectedCategoryName
    val err = validateDebtAndCashBalance(
        txType = txType,
        categoryName = catName,
        walletName = form.selectedWalletName,
        amount = amount,
        wallets = wallets,
        editingTx = if (form.mode == ReviewMode.EDIT) form.editingTransaction else null
    )
    return ResolvedTransactionPayload(txType, amount, parsedDate, catName, err)
}

internal fun buildQuickVoiceFormState(
    parsed: ReceiptExtractionResult,
    wallets: List<Wallet>
): ReviewFormState {
    val base = buildVoiceReviewFormState(parsed)
    val fallbackWallet = if (base.selectedCategoryName.equals("Hutang", true) ||
        base.selectedCategoryName.equals("Bon", true)
    ) {
        base.selectedWalletName
    } else {
        base.selectedWalletName ?: wallets.firstOrNull()?.name ?: "Cash"
    }
    return base.copy(selectedWalletName = fallbackWallet)
}
