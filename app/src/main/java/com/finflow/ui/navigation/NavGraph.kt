package com.finflow.ui.navigation

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finflow.di.RepositoryModule
import com.finflow.ui.components.finFlowScreenTransition
import com.finflow.ui.screens.auth.AuthViewModel
import com.finflow.ui.screens.dashboard.DashboardViewModel
import com.finflow.ui.screens.debt.DebtViewModel
import com.finflow.ui.screens.report.ReportViewModel
import com.finflow.ui.screens.transaction.TransactionViewModel
import com.finflow.ui.screens.wallet.WalletViewModel
import com.finflow.utils.BitmapUtils
import com.finflow.widget.FinFlowWidgetUpdater

private val TAB_ROUTES = setOf(
    Screen.Dashboard.route,
    Screen.DebtReport.route,
    Screen.Report.route,
    Screen.ManageWallets.route
)

@Composable
fun FinFlowNavGraph(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    walletViewModel: WalletViewModel,
    transactionViewModel: TransactionViewModel,
    debtViewModel: DebtViewModel,
    reportViewModel: ReportViewModel,
    modifier: Modifier = Modifier,
    widgetLaunchIntent: Intent? = null,
    onConsumeWidgetIntent: () -> Unit = {}
) {
    val context = LocalContext.current
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()

    val backStack = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) {
        mutableStateListOf(if (isLoggedIn) Screen.Dashboard.route else Screen.Login.route)
    }
    val currentRoute = backStack.lastOrNull() ?: Screen.Dashboard.route
    var historyCategoryFilter by remember { mutableStateOf<String?>(null) }
    var historyIncomeFilter by remember { mutableStateOf<Boolean?>(null) }
    var isNavigatingBack by remember { mutableStateOf(false) }

    fun dismissAllPopups() {
        authViewModel.closeForgotPassword()
        reportViewModel.closeMonthPicker()
        reportViewModel.closeExportSheet()
        walletViewModel.closeAddWalletSheet()
        transactionViewModel.closeAddTransactionSheet()
        transactionViewModel.closeMediaSourceSheet()
        transactionViewModel.closeVoiceCommandPopup()
    }

    fun navigateTo(route: String, popUpToStart: Boolean = false) {
        dismissAllPopups()
        isNavigatingBack = false
        if (popUpToStart) {
            backStack.clear()
            backStack.add(route)
        } else if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    fun popBack() {
        dismissAllPopups()
        if (backStack.size > 1) {
            isNavigatingBack = true
            backStack.removeAt(backStack.lastIndex)
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn && currentRoute in setOf(Screen.Login.route, Screen.Register.route)) {
            navigateTo(Screen.Dashboard.route, popUpToStart = true)
        } else if (!isLoggedIn && currentRoute !in setOf(Screen.Login.route, Screen.Register.route)) {
            navigateTo(Screen.Login.route, popUpToStart = true)
        }
    }

    LaunchedEffect(widgetLaunchIntent, isLoggedIn) {
        val action = widgetLaunchIntent?.getStringExtra(FinFlowWidgetUpdater.EXTRA_WIDGET_ACTION) ?: return@LaunchedEffect
        if (!isLoggedIn) return@LaunchedEffect
        when (action) {
            FinFlowWidgetUpdater.ACTION_OPEN_SCAN -> {
                navigateTo(Screen.Dashboard.route, popUpToStart = true)
                transactionViewModel.onScanReceiptOptionClick()
            }
            FinFlowWidgetUpdater.ACTION_OPEN_MANUAL -> {
                transactionViewModel.openManualEntryReview { navigateTo(Screen.ReviewTransaction.route) }
            }
            FinFlowWidgetUpdater.ACTION_OPEN_VOICE_REVIEW -> {
                val transcript = widgetLaunchIntent.getStringExtra(FinFlowWidgetUpdater.EXTRA_VOICE_TRANSCRIPT).orEmpty()
                if (transcript.isNotBlank()) {
                    transactionViewModel.onVoiceTranscriptChange(transcript)
                    transactionViewModel.proceedFromVoicePopupToReview { navigateTo(Screen.ReviewTransaction.route) }
                }
            }
            FinFlowWidgetUpdater.ACTION_EDIT_TX -> {
                val txId = widgetLaunchIntent.getStringExtra(FinFlowWidgetUpdater.EXTRA_TX_ID).orEmpty()
                val tx = RepositoryModule.firestoreDataSource.transactions.value.firstOrNull { it.id == txId }
                if (tx != null) {
                    transactionViewModel.openEditTransaction(tx) { navigateTo(Screen.ReviewTransaction.route) }
                }
            }
        }
        onConsumeWidgetIntent()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val bmp = BitmapUtils.uriToBitmap(context, uri)
        transactionViewModel.simulateOrScanReceipt(bmp) { navigateTo(Screen.ReviewTransaction.route) }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        transactionViewModel.simulateOrScanReceipt(bmp) { navigateTo(Screen.ReviewTransaction.route) }
    }

    val launchGoogleSignIn = rememberGoogleSignInLauncher(
        context = context,
        authViewModel = authViewModel,
        onSuccessNavigate = { navigateTo(Screen.Dashboard.route, true) }
    )

    val launchVoiceRecognizer = rememberVoiceRecognizerLauncher(
        context = context,
        onSpeechResult = transactionViewModel::onVoiceTranscriptChange,
        onListeningStateChange = transactionViewModel::onVoiceListeningChange,
        onRmsChanged = transactionViewModel::onVoiceLevelChange
    )

    val showBottomBar = currentRoute in TAB_ROUTES

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = { finFlowScreenTransition(TAB_ROUTES, isNavigatingBack) },
                label = "navContentTransition"
            ) { targetRoute ->
                NavScreenContent(
                    targetRoute = targetRoute,
                    authViewModel = authViewModel,
                    dashboardViewModel = dashboardViewModel,
                    walletViewModel = walletViewModel,
                    transactionViewModel = transactionViewModel,
                    debtViewModel = debtViewModel,
                    reportViewModel = reportViewModel,
                    historyCategoryFilter = historyCategoryFilter,
                    historyIncomeFilter = historyIncomeFilter,
                    onOpenTransactionHistory = { category, isIncome ->
                        historyCategoryFilter = category
                        historyIncomeFilter = isIncome
                        navigateTo(Screen.TransactionHistory.route)
                    },
                    launchGoogleSignIn = launchGoogleSignIn,
                    onNavigate = ::navigateTo,
                    onPopBack = ::popBack
                )
            }

            AnimatedVisibility(
                visible = showBottomBar,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 2 }
            ) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navigateTo(route) },
                    onFabClick = { transactionViewModel.openAddTransactionSheet() }
                )
            }

            FinFlowModalOverlays(
                authViewModel = authViewModel,
                reportViewModel = reportViewModel,
                walletViewModel = walletViewModel,
                transactionViewModel = transactionViewModel,
                backStackSize = backStack.size,
                onPopBack = ::popBack,
                onStartVoiceRecognition = launchVoiceRecognizer,
                onPhotoLibraryClick = {
                    runCatching { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        .onFailure { transactionViewModel.simulateOrScanReceipt(null) { navigateTo(Screen.ReviewTransaction.route) } }
                },
                onTakePhotoClick = {
                    runCatching { takePictureLauncher.launch(null) }
                        .onFailure { transactionViewModel.simulateOrScanReceipt(null) { navigateTo(Screen.ReviewTransaction.route) } }
                },
                onChooseFileClick = { transactionViewModel.simulateOrScanReceipt(null) { navigateTo(Screen.ReviewTransaction.route) } },
                onManualEntryClick = { transactionViewModel.openManualEntryReview { navigateTo(Screen.ReviewTransaction.route) } },
                onVoiceReviewClick = { transactionViewModel.proceedFromVoicePopupToReview { navigateTo(Screen.ReviewTransaction.route) } }
            )
        }
    }
}
