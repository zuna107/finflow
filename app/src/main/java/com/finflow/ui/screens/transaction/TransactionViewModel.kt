package com.finflow.ui.screens.transaction

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finflow.data.model.ReceiptExtractionResult
import com.finflow.data.model.ScanUiState
import com.finflow.di.AppModule
import com.finflow.di.RepositoryModule
import com.finflow.domain.model.Category
import com.finflow.domain.model.CategoryType
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.domain.model.Wallet
import com.finflow.domain.repository.CategoryRepository
import com.finflow.domain.repository.WalletRepository
import com.finflow.domain.usecase.AddTransactionUseCase
import com.finflow.domain.usecase.DeleteTransactionUseCase
import com.finflow.domain.usecase.ScanReceiptUseCase
import com.finflow.domain.usecase.UpdateTransactionUseCase
import com.finflow.utils.BitmapUtils
import com.finflow.utils.CurrencyFormatter
import com.finflow.utils.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.roundToLong

class TransactionViewModel(
    private val addTransactionUseCase: AddTransactionUseCase = AppModule.addTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase = AppModule.updateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase = AppModule.deleteTransactionUseCase,
    private val scanReceiptUseCase: ScanReceiptUseCase = AppModule.scanReceiptUseCase,
    private val walletRepository: WalletRepository = RepositoryModule.walletRepository,
    private val categoryRepository: CategoryRepository = RepositoryModule.categoryRepository
) : ViewModel() {

    private val _showAddSheet = MutableStateFlow(false)
    private val _showMediaSheet = MutableStateFlow(false)
    private val _voicePopup = MutableStateFlow(VoicePopupState())
    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    private val _reviewForm = MutableStateFlow(ReviewFormState())

    val uiState: StateFlow<TransactionUiState> = combine(
        _showAddSheet,
        _showMediaSheet,
        _voicePopup,
        _scanUiState,
        _reviewForm,
        walletRepository.wallets,
        categoryRepository.categories
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        TransactionUiState(
            showAddTransactionSheet = values[0] as Boolean,
            showMediaSourceSheet = values[1] as Boolean,
            voicePopup = values[2] as VoicePopupState,
            scanUiState = values[3] as ScanUiState,
            reviewForm = values[4] as ReviewFormState,
            wallets = values[5] as List<Wallet>,
            categories = values[6] as List<Category>
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionUiState()
    )

    fun openAddTransactionSheet() { _showAddSheet.value = true }
    fun closeAddTransactionSheet() { _showAddSheet.value = false }

    fun onScanReceiptOptionClick() {
        _showAddSheet.value = false
        _showMediaSheet.value = true
    }

    fun closeMediaSourceSheet() { _showMediaSheet.value = false }

    fun onVoiceCommandOptionClick() {
        _showAddSheet.value = false
        _voicePopup.value = VoicePopupState(
            isVisible = true,
            isListening = true,
            voiceLevel = 0f,
            transcript = "",
            parsedResult = null
        )
    }

    fun onVoiceListeningChange(isListening: Boolean) {
        _voicePopup.update {
            it.copy(
                isListening = isListening,
                voiceLevel = if (isListening) it.voiceLevel else 0f
            )
        }
    }

    fun onVoiceLevelChange(rmsDb: Float) {
        val level = normalizeVoiceRmsDb(rmsDb)
        _voicePopup.update { state ->
            if (!state.isListening) state.copy(voiceLevel = 0f)
            else state.copy(voiceLevel = level)
        }
    }

    fun onVoiceTranscriptChange(newTranscript: String) {
        val clean = newTranscript.trim()
        if (clean.isBlank()) return
        val instant = scanReceiptUseCase.parseVoiceCommand(clean)
        _voicePopup.update { it.copy(isListening = false, voiceLevel = 0f, transcript = clean, parsedResult = instant) }
        if (RepositoryModule.aiSettingsStore.currentMode.value == com.finflow.data.local.AiEngineMode.ON_DEVICE_OFFLINE) {
            viewModelScope.launch {
                val refined = scanReceiptUseCase.parseVoiceCommandSmart(clean)
                _voicePopup.update { cur -> if (cur.transcript == clean) cur.copy(parsedResult = refined) else cur }
            }
        }
    }

    fun closeVoiceCommandPopup() {
        _voicePopup.update { it.copy(isVisible = false, isListening = false, voiceLevel = 0f) }
    }

    fun proceedFromVoicePopupToReview(onNavigateToReview: () -> Unit) {
        val parsed = _voicePopup.value.parsedResult ?: return
        _voicePopup.update { it.copy(isVisible = false, isListening = false) }
        _reviewForm.value = buildVoiceReviewFormState(parsed)
        onNavigateToReview()
    }

    fun openManualEntryReview(onNavigateToReview: () -> Unit) {
        _showAddSheet.value = false
        val defaultWallet = walletRepository.wallets.value.firstOrNull()?.name
        val defaultCategory = categoryRepository.categories.value.firstOrNull()?.name ?: "Food"
        _reviewForm.value = ReviewFormState(
            mode = ReviewMode.CREATE,
            source = TransactionSource.MANUAL,
            selectedWalletName = defaultWallet,
            selectedCategoryName = defaultCategory,
            dateInput = DateUtils.formatDayMonthYear(LocalDate.now())
        )
        onNavigateToReview()
    }

    fun openEditTransaction(transaction: Transaction, onNavigateToReview: () -> Unit) {
        _reviewForm.value = buildEditTransactionFormState(transaction)
        onNavigateToReview()
    }

    fun openSettleDebtReview(
        debtTx: Transaction,
        remainingAmount: Double,
        isBon: Boolean,
        onNavigateToReview: () -> Unit
    ) {
        _reviewForm.value = buildSettleDebtFormState(debtTx, remainingAmount, isBon)
        onNavigateToReview()
    }

    fun simulateOrScanReceipt(bitmapOrNull: Bitmap?, onNavigateToReview: () -> Unit) {
        _showMediaSheet.value = false
        if (bitmapOrNull == null) return
        viewModelScope.launch {
            _scanUiState.value = ScanUiState.Scanning
            val isOffline = RepositoryModule.aiSettingsStore.currentMode.value ==
                com.finflow.data.local.AiEngineMode.ON_DEVICE_OFFLINE
            val jpegBytes = withContext(Dispatchers.IO) {
                val maxDim = if (isOffline) 1600 else BitmapUtils.DEFAULT_MAX_DIMENSION_PX
                val quality = if (isOffline) 95 else BitmapUtils.DEFAULT_JPEG_QUALITY
                val scaled = BitmapUtils.downscaleBitmap(bitmapOrNull, maxDimension = maxDim)
                try {
                    BitmapUtils.compressToJpegBytes(scaled, quality = quality)
                } finally {
                    if (scaled !== bitmapOrNull) scaled.recycle()
                }
            }
            scanReceiptUseCase(jpegBytes).onSuccess { extracted ->
                _scanUiState.value = ScanUiState.Idle
                if (!extracted.is_receipt) {
                    val reason = extracted.raw_note?.takeIf { it.isNotBlank() }
                        ?: "Gambar bukan merupakan struk pembayaran."
                    _reviewForm.value = ReviewFormState(
                        mode = ReviewMode.CREATE,
                        source = TransactionSource.MANUAL,
                        errorMessage = reason
                    )
                } else {
                    applyExtractedReceiptToForm(extracted)
                }
                onNavigateToReview()
            }.onFailure { err ->
                _scanUiState.value = ScanUiState.Idle
                _reviewForm.value = ReviewFormState(
                    mode = ReviewMode.CREATE,
                    source = TransactionSource.MANUAL,
                    errorMessage = "Gagal memindai struk dengan AI: ${err.localizedMessage ?: "Terjadi kesalahan"}. Silakan isi manual."
                )
                onNavigateToReview()
            }
        }
    }

    private fun applyExtractedReceiptToForm(extracted: ReceiptExtractionResult) {
        _reviewForm.value = buildReceiptReviewFormState(extracted)
    }

    fun onToggleIncomeExpenseTab(isIncome: Boolean) { _reviewForm.update { it.copy(isIncomeTab = isIncome) } }
    fun onTitleChange(title: String) { _reviewForm.update { it.copy(title = title, errorMessage = null) } }
    fun onAmountChange(amount: String) {
        val digitsOnly = amount.filter { it.isDigit() }.take(15)
        _reviewForm.update { it.copy(amountInput = digitsOnly, errorMessage = null) }
    }
    fun onDateChange(date: String) { _reviewForm.update { it.copy(dateInput = date) } }
    fun onSelectWallet(walletName: String?) { _reviewForm.update { it.copy(selectedWalletName = walletName) } }
    fun onToggleCategoryDropdown() { _reviewForm.update { it.copy(isCategoryDropdownExpanded = !it.isCategoryDropdownExpanded) } }
    fun onNoteChange(note: String) { _reviewForm.update { it.copy(note = note) } }

    fun onCategorySearchQueryChange(query: String) {
        _reviewForm.update {
            val nextSelected = if (query.isNotBlank() &&
                categoryRepository.categories.value.none { c -> c.name.contains(query.trim(), ignoreCase = true) }
            ) "Select category" else it.selectedCategoryName
            it.copy(categorySearchQuery = query, selectedCategoryName = nextSelected, isCategoryDropdownExpanded = true)
        }
    }

    fun onSelectCategory(category: Category) {
        _reviewForm.update {
            val nextWallet = resolveWalletOnCategorySelect(it, category.name, walletRepository.wallets.value)
            it.copy(
                selectedCategoryName = category.name,
                selectedWalletName = nextWallet,
                isCategoryDropdownExpanded = false,
                categorySearchQuery = "",
                errorMessage = null
            )
        }
    }

    fun onCreateAndSelectCustomCategory(name: String) {
        viewModelScope.launch {
            val type = if (_reviewForm.value.isIncomeTab) CategoryType.INCOME else CategoryType.EXPENSE
            categoryRepository.addCustomCategory(name, type).getOrNull()?.let { created ->
                _reviewForm.update {
                    it.copy(
                        selectedCategoryName = created.name,
                        isCategoryDropdownExpanded = false,
                        categorySearchQuery = ""
                    )
                }
            }
        }
    }

    fun saveVoiceTransactionDirectly(onSaved: () -> Unit, onError: (String) -> Unit) {
        val parsed = _voicePopup.value.parsedResult ?: return
        val quickForm = buildQuickVoiceFormState(parsed, walletRepository.wallets.value)
        persistForm(
            form = quickForm,
            onSaved = { closeVoiceCommandPopup(); onSaved() },
            onValidationOrSaveError = onError
        )
    }

    fun saveReviewedTransaction(onSaved: () -> Unit) {
        persistForm(_reviewForm.value, onSaved) { msg -> _reviewForm.update { it.copy(errorMessage = msg) } }
    }

    private fun persistForm(form: ReviewFormState, onSaved: () -> Unit, onValidationOrSaveError: (String) -> Unit) {
        val payload = resolveTransactionFormPayload(form, walletRepository.wallets.value)
        if (payload.validationError != null) {
            onValidationOrSaveError(payload.validationError)
            return
        }
        viewModelScope.launch {
            val result = if (form.mode == ReviewMode.EDIT && form.editingTransaction != null) {
                updateTransactionUseCase(
                    form.editingTransaction, payload.type, form.title, payload.amount,
                    payload.date, form.selectedWalletName, payload.categoryName, form.note
                )
            } else {
                addTransactionUseCase(
                    payload.type, form.title, payload.amount, payload.date,
                    form.selectedWalletName, payload.categoryName, form.note, form.source
                )
            }
            result.onSuccess { onSaved() }
                .onFailure { err -> onValidationOrSaveError(err.message ?: "Gagal menyimpan transaksi") }
        }
    }

    fun deleteEditingTransaction(onDeleted: () -> Unit) {
        val target = _reviewForm.value.editingTransaction ?: return
        viewModelScope.launch {
            deleteTransactionUseCase(target.id)
            onDeleted()
        }
    }
}
