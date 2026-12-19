package com.finflow

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.finflow.di.RepositoryModule
import com.finflow.ui.navigation.FinFlowNavGraph
import com.finflow.ui.screens.auth.AuthViewModel
import com.finflow.ui.screens.dashboard.DashboardViewModel
import com.finflow.ui.screens.debt.DebtViewModel
import com.finflow.ui.screens.report.ReportViewModel
import com.finflow.ui.screens.transaction.TransactionViewModel
import com.finflow.ui.screens.wallet.WalletViewModel
import com.finflow.ui.theme.FinFlowTheme

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val walletViewModel: WalletViewModel by viewModels()
    private val transactionViewModel: TransactionViewModel by viewModels()
    private val debtViewModel: DebtViewModel by viewModels()
    private val reportViewModel: ReportViewModel by viewModels()

    private var widgetLaunchIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RepositoryModule.init(applicationContext)
        widgetLaunchIntent = intent
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        setContent {
            FinFlowTheme {
                FinFlowNavGraph(
                    authViewModel = authViewModel,
                    dashboardViewModel = dashboardViewModel,
                    walletViewModel = walletViewModel,
                    transactionViewModel = transactionViewModel,
                    debtViewModel = debtViewModel,
                    reportViewModel = reportViewModel,
                    widgetLaunchIntent = widgetLaunchIntent,
                    onConsumeWidgetIntent = { widgetLaunchIntent = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        widgetLaunchIntent = intent
    }
}
