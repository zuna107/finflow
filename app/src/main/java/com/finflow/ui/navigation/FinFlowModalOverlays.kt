package com.finflow.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finflow.data.local.AiEngineMode
import com.finflow.data.model.ScanUiState
import com.finflow.di.RepositoryModule
import com.finflow.ui.components.AnimatedFadeOverlay
import com.finflow.ui.components.AnimatedModalOverlay
import com.finflow.ui.components.ScanningPopup
import com.finflow.ui.screens.auth.AuthViewModel
import com.finflow.ui.screens.report.ExportReportSheet
import com.finflow.ui.screens.report.MonthPickerSheet
import com.finflow.ui.screens.report.ReportViewModel
import com.finflow.ui.screens.transaction.AddTransactionSheet
import com.finflow.ui.screens.transaction.MediaSourceSheet
import com.finflow.ui.screens.transaction.TransactionViewModel
import com.finflow.ui.screens.transaction.VoiceCommandPopup
import com.finflow.ui.screens.wallet.AddWalletSheet
import com.finflow.ui.screens.wallet.WalletViewModel

@Composable
fun FinFlowModalOverlays(
    authViewModel: AuthViewModel,
    reportViewModel: ReportViewModel,
    walletViewModel: WalletViewModel,
    transactionViewModel: TransactionViewModel,
    backStackSize: Int,
    onPopBack: () -> Unit,
    onStartVoiceRecognition: () -> Unit,
    onPhotoLibraryClick: () -> Unit,
    onTakePhotoClick: () -> Unit,
    onChooseFileClick: () -> Unit,
    onManualEntryClick: () -> Unit,
    onVoiceReviewClick: () -> Unit
) {
    val context = LocalContext.current
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val reportState by reportViewModel.uiState.collectAsStateWithLifecycle()
    val walletState by walletViewModel.uiState.collectAsStateWithLifecycle()
    val transactionState by transactionViewModel.uiState.collectAsStateWithLifecycle()
    val aiMode by RepositoryModule.aiSettingsStore.currentMode.collectAsStateWithLifecycle()

    val hasOpenModal = authState.showForgotPasswordSheet ||
        reportState.showMonthPickerSheet ||
        reportState.showExportSheet ||
        walletState.addWalletForm.isVisible ||
        transactionState.showAddTransactionSheet ||
        transactionState.showMediaSourceSheet ||
        transactionState.voicePopup.isVisible

    BackHandler(enabled = hasOpenModal || backStackSize > 1) {
        when {
            authState.showForgotPasswordSheet -> authViewModel.closeForgotPassword()
            reportState.showExportSheet -> reportViewModel.closeExportSheet()
            reportState.showMonthPickerSheet -> reportViewModel.closeMonthPicker()
            walletState.addWalletForm.isVisible -> walletViewModel.closeAddWalletSheet()
            transactionState.showMediaSourceSheet -> transactionViewModel.closeMediaSourceSheet()
            transactionState.voicePopup.isVisible -> transactionViewModel.closeVoiceCommandPopup()
            transactionState.showAddTransactionSheet -> transactionViewModel.closeAddTransactionSheet()
            else -> onPopBack()
        }
    }

    AnimatedModalOverlay(visible = reportState.showMonthPickerSheet) {
        MonthPickerSheet(
            pickerYear = reportState.pickerYear,
            pickerMonth = reportState.pickerMonth,
            onYearDelta = reportViewModel::changePickerYear,
            onSelectMonth = reportViewModel::selectPickerMonth,
            onConfirm = reportViewModel::confirmPickerSelection,
            onDismiss = reportViewModel::closeMonthPicker
        )
    }

    AnimatedModalOverlay(visible = reportState.showExportSheet) {
        ExportReportSheet(
            year = reportState.selectedYear,
            month = reportState.selectedMonth,
            onSelectScope = { scope -> reportViewModel.exportReport(context, scope) },
            onDismiss = reportViewModel::closeExportSheet
        )
    }

    AnimatedModalOverlay(visible = walletState.addWalletForm.isVisible) {
        AddWalletSheet(
            formState = walletState.addWalletForm,
            onSelectType = walletViewModel::selectWalletType,
            onNameChange = walletViewModel::onWalletNameChange,
            onBalanceChange = walletViewModel::onInitialBalanceChange,
            onSelectColor = walletViewModel::onSelectColorHex,
            onSaveWallet = walletViewModel::saveNewWallet,
            onDismiss = walletViewModel::closeAddWalletSheet
        )
    }

    AnimatedModalOverlay(visible = transactionState.showAddTransactionSheet) {
        AddTransactionSheet(
            onScanReceiptClick = transactionViewModel::onScanReceiptOptionClick,
            onVoiceCommandClick = {
                transactionViewModel.onVoiceCommandOptionClick()
                onStartVoiceRecognition()
            },
            onManualEntryClick = onManualEntryClick,
            onDismiss = transactionViewModel::closeAddTransactionSheet
        )
    }

    AnimatedModalOverlay(visible = transactionState.showMediaSourceSheet) {
        MediaSourceSheet(
            onPhotoLibraryClick = onPhotoLibraryClick,
            onTakePhotoClick = onTakePhotoClick,
            onChooseFileClick = onChooseFileClick,
            onDismiss = transactionViewModel::closeMediaSourceSheet
        )
    }

    AnimatedModalOverlay(visible = transactionState.voicePopup.isVisible) {
        VoiceCommandPopup(
            voiceState = transactionState.voicePopup,
            onStartListeningClick = onStartVoiceRecognition,
            onTranscriptPresetClick = transactionViewModel::onVoiceTranscriptChange,
            onReviewTransactionClick = onVoiceReviewClick,
            onDismiss = transactionViewModel::closeVoiceCommandPopup
        )
    }

    AnimatedFadeOverlay(visible = transactionState.scanUiState is ScanUiState.Scanning) {
        ScanningPopup(isOfflineMode = aiMode == AiEngineMode.ON_DEVICE_OFFLINE)
    }
}
