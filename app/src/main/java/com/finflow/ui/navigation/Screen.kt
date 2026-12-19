package com.finflow.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Dashboard : Screen("dashboard")
    data object DebtReport : Screen("debt")
    data object Report : Screen("report")
    data object ManageWallets : Screen("wallets")
    data object WalletTransfer : Screen("transfer")
    data object ReviewTransaction : Screen("review_transaction")
    data object TransactionHistory : Screen("transaction_history")
    data object Settings : Screen("settings")
    data object WidgetSetup : Screen("widget_setup")
    data object AiModelSetup : Screen("ai_model_setup")
}
