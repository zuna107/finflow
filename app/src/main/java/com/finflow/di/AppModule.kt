package com.finflow.di

import com.finflow.domain.usecase.AddTransactionUseCase
import com.finflow.domain.usecase.DeleteTransactionUseCase
import com.finflow.domain.usecase.GetDashboardDataUseCase
import com.finflow.domain.usecase.GetMonthlyAnalyticsUseCase
import com.finflow.domain.usecase.ScanReceiptUseCase
import com.finflow.domain.usecase.TransferBetweenWalletsUseCase
import com.finflow.domain.usecase.UpdateTransactionUseCase

object AppModule {
    val addTransactionUseCase: AddTransactionUseCase by lazy {
        AddTransactionUseCase(
            transactionRepository = RepositoryModule.transactionRepository,
            walletRepository = RepositoryModule.walletRepository,
            categoryRepository = RepositoryModule.categoryRepository
        )
    }

    val updateTransactionUseCase: UpdateTransactionUseCase by lazy {
        UpdateTransactionUseCase(
            transactionRepository = RepositoryModule.transactionRepository,
            walletRepository = RepositoryModule.walletRepository,
            categoryRepository = RepositoryModule.categoryRepository
        )
    }

    val deleteTransactionUseCase: DeleteTransactionUseCase by lazy {
        DeleteTransactionUseCase(RepositoryModule.transactionRepository)
    }

    val transferBetweenWalletsUseCase: TransferBetweenWalletsUseCase by lazy {
        TransferBetweenWalletsUseCase(RepositoryModule.transactionRepository)
    }

    val getDashboardDataUseCase: GetDashboardDataUseCase by lazy {
        GetDashboardDataUseCase(RepositoryModule.transactionRepository)
    }

    val getMonthlyAnalyticsUseCase: GetMonthlyAnalyticsUseCase by lazy {
        GetMonthlyAnalyticsUseCase()
    }

    val scanReceiptUseCase: ScanReceiptUseCase by lazy {
        ScanReceiptUseCase(RepositoryModule.receiptScannerRepository)
    }
}
