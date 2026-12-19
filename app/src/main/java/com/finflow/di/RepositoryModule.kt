package com.finflow.di

import android.content.Context
import com.finflow.data.local.AiSettingsStore
import com.finflow.data.local.LocalCacheDataSource
import com.finflow.data.local.OnDeviceReceiptScanner
import com.finflow.data.remote.FirebaseAuthDataSource
import com.finflow.data.remote.FirestoreDataSource
import com.finflow.data.remote.LocalModelDownloader
import com.finflow.data.repository.AuthRepositoryImpl
import com.finflow.data.repository.CategoryRepositoryImpl
import com.finflow.data.repository.ReceiptScannerRepositoryImpl
import com.finflow.data.repository.TransactionRepositoryImpl
import com.finflow.data.repository.WalletRepositoryImpl
import com.finflow.domain.repository.AuthRepository
import com.finflow.domain.repository.CategoryRepository
import com.finflow.domain.repository.ReceiptScannerRepository
import com.finflow.domain.repository.TransactionRepository
import com.finflow.domain.repository.WalletRepository

object RepositoryModule {
    val localCacheDataSource: LocalCacheDataSource by lazy {
        LocalCacheDataSource()
    }

    val firestoreDataSource: FirestoreDataSource by lazy {
        FirestoreDataSource(localCacheDataSource)
    }

    val firebaseAuthDataSource: FirebaseAuthDataSource by lazy {
        FirebaseAuthDataSource(firestoreDataSource)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(firebaseAuthDataSource)
    }

    val walletRepository: WalletRepository by lazy {
        WalletRepositoryImpl(firestoreDataSource)
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepositoryImpl(firestoreDataSource)
    }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepositoryImpl(firestoreDataSource)
    }

    val aiSettingsStore: AiSettingsStore by lazy {
        AiSettingsStore()
    }

    val localModelDownloader: LocalModelDownloader by lazy {
        LocalModelDownloader(aiSettingsStore)
    }

    val onDeviceReceiptScanner: OnDeviceReceiptScanner by lazy {
        OnDeviceReceiptScanner(aiSettingsStore)
    }

    val receiptScannerRepository: ReceiptScannerRepository by lazy {
        ReceiptScannerRepositoryImpl(
            geminiReceiptScanner = NetworkModule.geminiReceiptScanner,
            aiSettingsStore = aiSettingsStore,
            onDeviceReceiptScanner = onDeviceReceiptScanner
        )
    }

    fun init(context: Context) {
        val appContext = context.applicationContext
        localCacheDataSource.init(appContext)
        localCacheDataSource.onSavedListener = {
            com.finflow.widget.FinFlowWidgetUpdater.updateAllWidgets(appContext)
        }
        aiSettingsStore.init(appContext)
        onDeviceReceiptScanner.init(appContext)
        localModelDownloader.refreshStatus()
        firebaseAuthDataSource.initialize()
    }
}
