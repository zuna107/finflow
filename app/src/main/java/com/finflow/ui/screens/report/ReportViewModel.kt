package com.finflow.ui.screens.report

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finflow.di.AppModule
import com.finflow.di.RepositoryModule
import com.finflow.domain.model.MonthlyReport
import com.finflow.domain.repository.TransactionRepository
import com.finflow.domain.usecase.GetMonthlyAnalyticsUseCase
import com.finflow.utils.ExportScope
import com.finflow.utils.ReportExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

@Immutable
data class ReportUiState(
    val selectedYear: Int = LocalDate.now().year,
    val selectedMonth: Int = LocalDate.now().monthValue,
    val isIncomeTab: Boolean = false,
    val showMonthPickerSheet: Boolean = false,
    val showExportSheet: Boolean = false,
    val pickerYear: Int = LocalDate.now().year,
    val pickerMonth: Int = LocalDate.now().monthValue,
    val report: MonthlyReport = GetMonthlyAnalyticsUseCase()(LocalDate.now().year, LocalDate.now().monthValue, false, emptyList()),
    val exportMessage: String? = null
)

class ReportViewModel(
    private val transactionRepository: TransactionRepository = RepositoryModule.transactionRepository,
    private val getMonthlyAnalyticsUseCase: GetMonthlyAnalyticsUseCase = AppModule.getMonthlyAnalyticsUseCase
) : ViewModel() {

    private val _selectedYear = MutableStateFlow(LocalDate.now().year)
    private val _selectedMonth = MutableStateFlow(LocalDate.now().monthValue)
    private val _isIncomeTab = MutableStateFlow(false)
    private val _showPicker = MutableStateFlow(false)
    private val _showExportSheet = MutableStateFlow(false)
    private val _pickerYear = MutableStateFlow(LocalDate.now().year)
    private val _pickerMonth = MutableStateFlow(LocalDate.now().monthValue)
    private val _exportMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ReportUiState> = combine(
        _selectedYear,
        _selectedMonth,
        _isIncomeTab,
        _showPicker,
        _showExportSheet,
        _pickerYear,
        _pickerMonth,
        _exportMessage,
        transactionRepository.transactions
    ) { values ->
        val year = values[0] as Int
        val month = values[1] as Int
        val isIncome = values[2] as Boolean
        val showPicker = values[3] as Boolean
        val showExport = values[4] as Boolean
        val pYear = values[5] as Int
        val pMonth = values[6] as Int
        val exportMsg = values[7] as String?
        @Suppress("UNCHECKED_CAST")
        val txs = values[8] as List<com.finflow.domain.model.Transaction>

        val reportData = getMonthlyAnalyticsUseCase(year, month, isIncome, txs)
        ReportUiState(
            selectedYear = year,
            selectedMonth = month,
            isIncomeTab = isIncome,
            showMonthPickerSheet = showPicker,
            showExportSheet = showExport,
            pickerYear = pYear,
            pickerMonth = pMonth,
            report = reportData,
            exportMessage = exportMsg
        )
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReportUiState()
    )

    fun previousMonth() {
        val currentMonth = _selectedMonth.value
        if (currentMonth > 1) {
            _selectedMonth.value = currentMonth - 1
        } else {
            _selectedMonth.value = 12
            _selectedYear.update { it - 1 }
        }
        _exportMessage.value = null
    }

    fun nextMonth() {
        val currentMonth = _selectedMonth.value
        if (currentMonth < 12) {
            _selectedMonth.value = currentMonth + 1
        } else {
            _selectedMonth.value = 1
            _selectedYear.update { it + 1 }
        }
        _exportMessage.value = null
    }

    fun selectMonthFromBar(monthIndex: Int) {
        _selectedMonth.value = monthIndex.coerceIn(1, 12)
        _exportMessage.value = null
    }

    fun toggleTab(isIncome: Boolean) {
        _isIncomeTab.value = isIncome
        _exportMessage.value = null
    }

    fun openMonthPicker() {
        _pickerYear.value = _selectedYear.value
        _pickerMonth.value = _selectedMonth.value
        _showPicker.value = true
    }

    fun closeMonthPicker() {
        _showPicker.value = false
    }

    fun changePickerYear(delta: Int) {
        _pickerYear.update { it + delta }
    }

    fun selectPickerMonth(month: Int) {
        _pickerMonth.value = month.coerceIn(1, 12)
    }

    fun confirmPickerSelection() {
        _selectedYear.value = _pickerYear.value
        _selectedMonth.value = _pickerMonth.value
        _showPicker.value = false
        _exportMessage.value = null
    }

    fun openExportSheet() {
        _showExportSheet.value = true
    }

    fun closeExportSheet() {
        _showExportSheet.value = false
    }

    fun exportReport(context: Context, scope: ExportScope) {
        val state = uiState.value
        val allTxs = transactionRepository.transactions.value
        val expenseReport = getMonthlyAnalyticsUseCase(state.selectedYear, state.selectedMonth, false, allTxs)
        val incomeReport = getMonthlyAnalyticsUseCase(state.selectedYear, state.selectedMonth, true, allTxs)
        val result = ReportExporter.exportAndShareCsv(
            context = context,
            expenseReport = expenseReport,
            incomeReport = incomeReport,
            transactions = allTxs,
            scope = scope,
            year = state.selectedYear,
            month = state.selectedMonth
        )
        _showExportSheet.value = false
        _exportMessage.value = result.getOrElse { err ->
            "Gagal mengekspor laporan: ${err.localizedMessage ?: "Terjadi kesalahan"}"
        }
    }
}
