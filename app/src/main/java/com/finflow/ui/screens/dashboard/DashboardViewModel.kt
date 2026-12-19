package com.finflow.ui.screens.dashboard

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finflow.di.AppModule
import com.finflow.di.RepositoryModule
import com.finflow.domain.model.Transaction
import com.finflow.domain.repository.AuthRepository
import com.finflow.domain.repository.TransactionRepository
import com.finflow.domain.usecase.DeleteTransactionUseCase
import com.finflow.domain.usecase.GetDashboardDataUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class DashboardUiState(
    val userGreeting: String = "Good Evening, User",
    val userFullName: String = "User",
    val userEmail: String = "",
    val userPhotoUrl: String? = null,
    val userInitial: String = "U",
    val currentBalance: Double = 0.0,
    val totalIncomeMonth: Double = 0.0,
    val totalExpenseMonth: Double = 0.0,
    val monthlyTransactionCount: Int = 0,
    val todayTransactions: List<Transaction> = emptyList(),
    val todayTotalDelta: Double = 0.0,
    val transactionToDelete: Transaction? = null
)

class DashboardViewModel(
    private val transactionRepository: TransactionRepository = RepositoryModule.transactionRepository,
    private val authRepository: AuthRepository = RepositoryModule.authRepository,
    private val getDashboardDataUseCase: GetDashboardDataUseCase = AppModule.getDashboardDataUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase = AppModule.deleteTransactionUseCase
) : ViewModel() {

    private val _transactionToDelete = MutableStateFlow<Transaction?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        transactionRepository.transactions,
        transactionRepository.currentBalance,
        authRepository.currentUser,
        _transactionToDelete
    ) { transactions, balance, user, txToDelete ->
        val summary = getDashboardDataUseCase(transactions, balance)
        val rawName = user?.displayName?.trim()?.ifEmpty { null } ?: "User"
        val firstName = rawName.split(" ").firstOrNull() ?: "User"
        val initial = firstName.firstOrNull()?.uppercase() ?: "U"

        val hour = java.time.LocalTime.now().hour
        val timeGreeting = when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }

        DashboardUiState(
            userGreeting = "$timeGreeting, $firstName",
            userFullName = rawName,
            userEmail = user?.email ?: "",
            userPhotoUrl = user?.photoUrl,
            userInitial = initial,
            currentBalance = summary.currentBalance,
            totalIncomeMonth = summary.totalIncomeMonth,
            totalExpenseMonth = summary.totalExpenseMonth,
            monthlyTransactionCount = summary.monthlyTransactionCount,
            todayTransactions = summary.todayTransactions,
            todayTotalDelta = summary.todayTotalDelta,
            transactionToDelete = txToDelete
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    fun requestDeleteConfirmation(transaction: Transaction) {
        _transactionToDelete.value = transaction
    }

    fun dismissDeleteConfirmation() {
        _transactionToDelete.value = null
    }

    fun confirmDeleteTransaction() {
        val target = _transactionToDelete.value ?: return
        viewModelScope.launch {
            deleteTransactionUseCase(target.id)
            _transactionToDelete.value = null
        }
    }
}
