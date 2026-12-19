package com.finflow.ui.screens.wallet

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finflow.di.AppModule
import com.finflow.di.RepositoryModule
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import com.finflow.domain.repository.WalletRepository
import com.finflow.domain.usecase.TransferBetweenWalletsUseCase
import com.finflow.utils.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AddWalletFormState(
    val isVisible: Boolean = false,
    val selectedType: WalletType = WalletType.CASH,
    val walletName: String = "",
    val initialBalanceInput: String = "",
    val selectedColorHex: String = Wallet.COLOR_TOKENS.first()
)

@Immutable
data class TransferFormState(
    val sourceWalletId: String = "",
    val destinationWalletId: String = "",
    val amount: Double = 0.0,
    val amountInput: String = "",
    val note: String = "",
    val errorMessage: String? = null
)

@Immutable
data class WalletUiState(
    val wallets: List<Wallet> = emptyList(),
    val totalAssets: Double = 0.0,
    val addWalletForm: AddWalletFormState = AddWalletFormState(),
    val transferForm: TransferFormState = TransferFormState()
)

class WalletViewModel(
    private val walletRepository: WalletRepository = RepositoryModule.walletRepository,
    private val transferBetweenWalletsUseCase: TransferBetweenWalletsUseCase = AppModule.transferBetweenWalletsUseCase
) : ViewModel() {

    private val _addWalletForm = MutableStateFlow(AddWalletFormState())
    private val _transferForm = MutableStateFlow(TransferFormState())

    val uiState: StateFlow<WalletUiState> = combine(
        walletRepository.wallets,
        _addWalletForm,
        _transferForm
    ) { wallets, addForm, transferForm ->
        WalletUiState(
            wallets = wallets,
            totalAssets = wallets.sumOf { it.balance },
            addWalletForm = addForm,
            transferForm = transferForm
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WalletUiState()
    )

    fun openAddWalletSheet() {
        _addWalletForm.value = AddWalletFormState(
            isVisible = true,
            selectedType = WalletType.CASH,
            walletName = "",
            initialBalanceInput = "",
            selectedColorHex = Wallet.COLOR_TOKENS.first()
        )
    }

    fun closeAddWalletSheet() {
        _addWalletForm.update { it.copy(isVisible = false) }
    }

    fun selectWalletType(type: WalletType) {
        _addWalletForm.update { it.copy(selectedType = type) }
    }

    fun onWalletNameChange(name: String) {
        _addWalletForm.update { it.copy(walletName = name) }
    }

    fun onInitialBalanceChange(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(15)
        _addWalletForm.update { it.copy(initialBalanceInput = digitsOnly) }
    }

    fun onSelectColorHex(colorHex: String) {
        _addWalletForm.update { it.copy(selectedColorHex = colorHex) }
    }

    fun saveNewWallet() {
        val form = _addWalletForm.value
        val balance = CurrencyFormatter.parseIdrInput(form.initialBalanceInput)
        val subtitle = when (form.selectedType) {
            WalletType.E_WALLET -> "E-Wallet"
            WalletType.BANK -> "Rekening Bank"
            WalletType.CASH -> "Fisik di Dompet"
        }
        viewModelScope.launch {
            walletRepository.addWallet(
                name = form.walletName.ifBlank { "Dompet Baru" },
                subtitle = subtitle,
                type = form.selectedType,
                initialBalance = balance,
                colorHex = form.selectedColorHex
            )
            _addWalletForm.update { it.copy(isVisible = false) }
        }
    }

    fun swapTransferWallets() {
        _transferForm.update {
            it.copy(
                sourceWalletId = it.destinationWalletId,
                destinationWalletId = it.sourceWalletId,
                errorMessage = null
            )
        }
    }

    fun selectSourceWallet(walletId: String) {
        _transferForm.update {
            val dest = if (it.destinationWalletId == walletId) it.sourceWalletId else it.destinationWalletId
            it.copy(sourceWalletId = walletId, destinationWalletId = dest, errorMessage = null)
        }
    }

    fun selectDestinationWallet(walletId: String) {
        _transferForm.update {
            val src = if (it.sourceWalletId == walletId) it.destinationWalletId else it.sourceWalletId
            it.copy(sourceWalletId = src, destinationWalletId = walletId, errorMessage = null)
        }
    }

    fun setTransferAmount(amount: Double) {
        val digits = if (amount > 0.0) amount.toLong().toString() else ""
        _transferForm.update { it.copy(amount = amount, amountInput = digits, errorMessage = null) }
    }

    fun onTransferAmountInputChange(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(15)
        val numeric = CurrencyFormatter.parseIdrInput(digitsOnly)
        _transferForm.update { it.copy(amountInput = digitsOnly, amount = numeric, errorMessage = null) }
    }

    fun onTransferNoteChange(note: String) {
        _transferForm.update { it.copy(note = note) }
    }

    fun confirmTransfer(onSuccess: () -> Unit) {
        val form = _transferForm.value
        viewModelScope.launch {
            transferBetweenWalletsUseCase(
                sourceWalletId = form.sourceWalletId,
                destinationWalletId = form.destinationWalletId,
                amount = form.amount,
                note = form.note
            ).onSuccess {
                _transferForm.update {
                    it.copy(amount = 0.0, amountInput = "", note = "", errorMessage = null)
                }
                onSuccess()
            }.onFailure { err ->
                _transferForm.update { it.copy(errorMessage = err.message) }
            }
        }
    }
}
