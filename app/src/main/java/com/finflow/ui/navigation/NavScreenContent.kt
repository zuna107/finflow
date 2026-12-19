package com.finflow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finflow.ui.screens.auth.AuthViewModel
import com.finflow.ui.screens.auth.LoginScreen
import com.finflow.ui.screens.auth.RegisterScreen
import com.finflow.ui.screens.dashboard.DashboardScreen
import com.finflow.ui.screens.dashboard.DashboardViewModel
import com.finflow.ui.screens.debt.DebtReportScreen
import com.finflow.ui.screens.debt.DebtViewModel
import com.finflow.ui.screens.report.ReportScreen
import com.finflow.ui.screens.report.ReportViewModel
import com.finflow.ui.screens.settings.AiModelSetupScreen
import com.finflow.ui.screens.settings.SettingsScreen
import com.finflow.ui.screens.settings.WidgetSetupScreen
import com.finflow.ui.screens.transaction.ReviewTransactionScreen
import com.finflow.ui.screens.transaction.TransactionHistoryScreen
import com.finflow.ui.screens.transaction.TransactionViewModel
import com.finflow.ui.screens.wallet.ManageWalletsScreen
import com.finflow.ui.screens.wallet.WalletTransferSheet
import com.finflow.ui.screens.wallet.WalletViewModel
import com.finflow.widget.FinFlowWidgetUpdater

@Composable
internal fun NavScreenContent(
    targetRoute: String,
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    walletViewModel: WalletViewModel,
    transactionViewModel: TransactionViewModel,
    debtViewModel: DebtViewModel,
    reportViewModel: ReportViewModel,
    historyCategoryFilter: String?,
    historyIncomeFilter: Boolean?,
    onOpenTransactionHistory: (String?, Boolean?) -> Unit,
    launchGoogleSignIn: () -> Unit,
    onNavigate: (String, Boolean) -> Unit,
    onPopBack: () -> Unit
) {
    when (targetRoute) {
        Screen.Login.route -> {
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            LoginScreen(
                uiState = authState,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onTogglePasswordVisibility = authViewModel::togglePasswordVisibility,
                onForgotPasswordClick = authViewModel::openForgotPassword,
                onSignInClick = { authViewModel.signIn { onNavigate(Screen.Dashboard.route, true) } },
                onGoogleSignInClick = launchGoogleSignIn,
                onSwitchToRegister = { onNavigate(Screen.Register.route, false) },
                onResetEmailChange = authViewModel::onResetEmailChange,
                onSendResetLink = authViewModel::submitPasswordReset,
                onDismissForgotPassword = authViewModel::closeForgotPassword
            )
        }

        Screen.Register.route -> {
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()
            RegisterScreen(
                uiState = authState,
                onFullNameChange = authViewModel::onFullNameChange,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onCurrencyChange = authViewModel::onCurrencyChange,
                onTogglePasswordVisibility = authViewModel::togglePasswordVisibility,
                onRegisterClick = { authViewModel.register { onNavigate(Screen.Dashboard.route, true) } },
                onGoogleSignUpClick = launchGoogleSignIn,
                onSwitchToLogin = { onNavigate(Screen.Login.route, true) }
            )
        }

        Screen.Dashboard.route -> {
            val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
            DashboardScreen(
                uiState = dashboardState,
                onDetailWalletsClick = { onNavigate(Screen.ManageWallets.route, false) },
                onDetailTransactionsClick = { onOpenTransactionHistory(null, null) },
                onTransactionClick = { tx ->
                    transactionViewModel.openEditTransaction(tx) { onNavigate(Screen.ReviewTransaction.route, false) }
                },
                onDeleteTransactionClick = dashboardViewModel::requestDeleteConfirmation,
                onConfirmDelete = dashboardViewModel::confirmDeleteTransaction,
                onCancelDelete = dashboardViewModel::dismissDeleteConfirmation,
                onSettingsClick = { onNavigate(Screen.Settings.route, false) }
            )
        }

        Screen.DebtReport.route -> {
            val debtState by debtViewModel.uiState.collectAsStateWithLifecycle()
            DebtReportScreen(
                uiState = debtState,
                onSelectTab = debtViewModel::selectTab,
                onTransactionClick = { tx ->
                    transactionViewModel.openEditTransaction(tx) { onNavigate(Screen.ReviewTransaction.route, false) }
                },
                onSettleDebt = { tx, remaining, isBon ->
                    transactionViewModel.openSettleDebtReview(tx, remaining, isBon) {
                        onNavigate(Screen.ReviewTransaction.route, false)
                    }
                },
                onDeleteTransaction = debtViewModel::deleteDebtTransaction
            )
        }

        Screen.Report.route -> {
            val reportState by reportViewModel.uiState.collectAsStateWithLifecycle()
            ReportScreen(
                uiState = reportState,
                onPreviousMonth = reportViewModel::previousMonth,
                onNextMonth = reportViewModel::nextMonth,
                onOpenMonthPicker = reportViewModel::openMonthPicker,
                onToggleTab = reportViewModel::toggleTab,
                onSelectBarMonth = reportViewModel::selectMonthFromBar,
                onCategoryClick = { categoryName ->
                    onOpenTransactionHistory(categoryName, reportState.isIncomeTab)
                },
                onExportReport = reportViewModel::openExportSheet
            )
        }

        Screen.ManageWallets.route -> {
            val walletState by walletViewModel.uiState.collectAsStateWithLifecycle()
            ManageWalletsScreen(
                uiState = walletState,
                onOpenAddWallet = walletViewModel::openAddWalletSheet,
                onWalletCardClick = { wallet ->
                    walletViewModel.selectSourceWallet(wallet.id)
                    onNavigate(Screen.WalletTransfer.route, false)
                }
            )
        }

        Screen.WalletTransfer.route -> {
            val walletState by walletViewModel.uiState.collectAsStateWithLifecycle()
            WalletTransferSheet(
                uiState = walletState,
                onBackClick = onPopBack,
                onSwapWallets = walletViewModel::swapTransferWallets,
                onSelectSourceWallet = walletViewModel::selectSourceWallet,
                onSelectDestinationWallet = walletViewModel::selectDestinationWallet,
                onAmountInputChange = walletViewModel::onTransferAmountInputChange,
                onSelectAmount = walletViewModel::setTransferAmount,
                onNoteChange = walletViewModel::onTransferNoteChange,
                onConfirmTransfer = { walletViewModel.confirmTransfer(onPopBack) }
            )
        }

        Screen.ReviewTransaction.route -> {
            val transactionState by transactionViewModel.uiState.collectAsStateWithLifecycle()
            ReviewTransactionScreen(
                formState = transactionState.reviewForm,
                wallets = transactionState.wallets,
                categories = transactionState.categories,
                onCloseClick = onPopBack,
                onToggleIncomeExpense = transactionViewModel::onToggleIncomeExpenseTab,
                onTitleChange = transactionViewModel::onTitleChange,
                onAmountChange = transactionViewModel::onAmountChange,
                onDateChange = transactionViewModel::onDateChange,
                onSelectWallet = transactionViewModel::onSelectWallet,
                onToggleCategoryDropdown = transactionViewModel::onToggleCategoryDropdown,
                onCategorySearchQueryChange = transactionViewModel::onCategorySearchQueryChange,
                onSelectCategory = transactionViewModel::onSelectCategory,
                onCreateCustomCategory = transactionViewModel::onCreateAndSelectCustomCategory,
                onNoteChange = transactionViewModel::onNoteChange,
                onSaveClick = { transactionViewModel.saveReviewedTransaction(onPopBack) },
                onDeleteClick = { transactionViewModel.deleteEditingTransaction(onPopBack) }
            )
        }

        Screen.TransactionHistory.route -> {
            val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
            TransactionHistoryScreen(
                uiState = dashboardState,
                initialCategoryFilter = historyCategoryFilter,
                initialIsIncome = historyIncomeFilter,
                onBackClick = onPopBack,
                onTransactionClick = { tx ->
                    transactionViewModel.openEditTransaction(tx) { onNavigate(Screen.ReviewTransaction.route, false) }
                },
                onDeleteTransactionClick = dashboardViewModel::requestDeleteConfirmation,
                onConfirmDelete = dashboardViewModel::confirmDeleteTransaction,
                onCancelDelete = dashboardViewModel::dismissDeleteConfirmation
            )
        }

        Screen.Settings.route -> {
            val context = LocalContext.current
            val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
            SettingsScreen(
                uiState = dashboardState,
                onBackClick = onPopBack,
                onOpenWidgetSetup = { onNavigate(Screen.WidgetSetup.route, false) },
                onOpenAiSetup = { onNavigate(Screen.AiModelSetup.route, false) },
                onLogoutClick = {
                    authViewModel.signOut()
                    FinFlowWidgetUpdater.updateAllWidgets(context)
                    onNavigate(Screen.Login.route, true)
                }
            )
        }

        Screen.WidgetSetup.route -> {
            val dashboardState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
            WidgetSetupScreen(
                uiState = dashboardState,
                onBackClick = onPopBack
            )
        }

        Screen.AiModelSetup.route -> {
            AiModelSetupScreen(onBackClick = onPopBack)
        }
    }
}
