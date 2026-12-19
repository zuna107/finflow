package com.finflow

import com.finflow.data.remote.FirebaseAuthDataSource
import com.finflow.data.remote.FirestoreDataSource
import com.finflow.data.repository.CategoryRepositoryImpl
import com.finflow.data.repository.ReceiptScannerRepositoryImpl
import com.finflow.data.repository.TransactionRepositoryImpl
import com.finflow.data.repository.WalletRepositoryImpl
import com.finflow.di.NetworkModule
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.domain.model.WalletType
import com.finflow.domain.usecase.AddTransactionUseCase
import com.finflow.domain.usecase.DeleteTransactionUseCase
import com.finflow.domain.usecase.GetDashboardDataUseCase
import com.finflow.domain.usecase.GetMonthlyAnalyticsUseCase
import com.finflow.domain.usecase.TransferBetweenWalletsUseCase
import com.finflow.domain.usecase.UpdateTransactionUseCase
import com.finflow.utils.CurrencyFormatter
import com.finflow.utils.DateUtils
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {

    @Test
    fun initialState_isCleanAndEmpty() {
        val dataSource = FirestoreDataSource()
        val authDataSource = FirebaseAuthDataSource(dataSource)

        assertFalse("App should start logged out", authDataSource.isLoggedIn.value)
        assertNull("User profile should be null on clean start", dataSource.userProfile.value)
        assertEquals(0, dataSource.wallets.value.size)
        assertEquals(0, dataSource.transactions.value.size)
        assertEquals(0.0, dataSource.currentBalance.value, 0.01)

        val dashboardUseCase = GetDashboardDataUseCase(TransactionRepositoryImpl(dataSource))
        val summary = dashboardUseCase(dataSource.transactions.value, dataSource.currentBalance.value)
        assertEquals(0.0, summary.currentBalance, 0.01)
        assertEquals(0.0, summary.totalIncomeMonth, 0.01)
        assertEquals(0.0, summary.totalExpenseMonth, 0.01)
        assertEquals(0, summary.monthlyTransactionCount)
        assertTrue(summary.todayTransactions.isEmpty())
    }

    @Test
    fun authInputValidation_rejectsInvalidCredentialsAndMissingToken() = runBlocking {
        val dataSource = FirestoreDataSource()
        val authDataSource = FirebaseAuthDataSource(dataSource)

        val blankName = authDataSource.registerWithEmail("", "budi@finflow.id", "password123", "IDR")
        assertTrue(blankName.isFailure)

        val shortPwdReg = authDataSource.registerWithEmail("Budi", "budi@finflow.id", "1234", "IDR")
        assertTrue(shortPwdReg.isFailure)

        val badEmailLogin = authDataSource.signInWithEmail("invalid-email", "password123")
        assertTrue(badEmailLogin.isFailure)

        val shortPwdLogin = authDataSource.signInWithEmail("budi@finflow.id", "123")
        assertTrue(shortPwdLogin.isFailure)

        val missingGoogleToken = authDataSource.signInWithGoogle(
            displayName = "Advan Developer",
            email = "advan@gmail.com",
            idToken = null
        )
        assertTrue(missingGoogleToken.isFailure)

        val badReset = authDataSource.sendPasswordReset("not-an-email")
        assertTrue(badReset.isFailure)
    }

    @Test
    fun addDeleteAndUpdateTransaction_mutatesWalletAndGlobalBalanceAtomically() = runBlocking {
        val dataSource = FirestoreDataSource()
        val txRepo = TransactionRepositoryImpl(dataSource)
        val walletRepo = WalletRepositoryImpl(dataSource)
        val catRepo = CategoryRepositoryImpl(dataSource)

        // 1. Create initial Cash wallet
        val cashWallet = dataSource.createWallet(
            name = "Cash",
            subtitle = "Fisik di Dompet",
            type = WalletType.CASH,
            initialBalance = 100000.0,
            colorHex = "#1E2530"
        )
        assertEquals(100000.0, dataSource.currentBalance.value, 0.01)

        val addUseCase = AddTransactionUseCase(txRepo, walletRepo, catRepo)
        val updateUseCase = UpdateTransactionUseCase(txRepo, walletRepo, catRepo)
        val deleteUseCase = DeleteTransactionUseCase(txRepo)

        // 2. Add Expense Rp 10.000 from Cash
        val created = addUseCase(
            type = TransactionType.EXPENSE,
            title = "Kopi",
            amount = 10000.0,
            date = LocalDate.of(2026, 3, 15),
            walletNameOrNull = "Cash",
            categoryName = "Food",
            note = "Bayar kopi 10.000 cash",
            source = TransactionSource.VOICE_COMMAND
        ).getOrThrow()

        assertEquals(90000.0, dataSource.currentBalance.value, 0.01)
        assertEquals(90000.0, dataSource.wallets.value.first { it.id == cashWallet.id }.balance, 0.01)

        // 3. Update Expense from Rp 10.000 to Rp 15.000
        val updated = updateUseCase(
            existing = created,
            type = TransactionType.EXPENSE,
            title = "Kopi Besar",
            amount = 15000.0,
            date = LocalDate.of(2026, 3, 15),
            walletNameOrNull = "Cash",
            categoryName = "Food",
            note = "Upgrade ukuran"
        ).getOrThrow()

        assertEquals(85000.0, dataSource.currentBalance.value, 0.01)
        assertEquals(85000.0, dataSource.wallets.value.first { it.id == cashWallet.id }.balance, 0.01)

        // 4. Delete Transaction -> restores Cash wallet & global balance
        deleteUseCase(updated.id).getOrThrow()
        assertEquals(100000.0, dataSource.currentBalance.value, 0.01)
        assertEquals(100000.0, dataSource.wallets.value.first { it.id == cashWallet.id }.balance, 0.01)
    }

    @Test
    fun bonRecordAndPayment_followsAccountingRules() = runBlocking {
        val dataSource = FirestoreDataSource()
        val txRepo = TransactionRepositoryImpl(dataSource)
        val walletRepo = WalletRepositoryImpl(dataSource)
        val catRepo = CategoryRepositoryImpl(dataSource)

        dataSource.createWallet("Cash", "Dompet", WalletType.CASH, 50000.0, "#1E2530")
        val addUseCase = AddTransactionUseCase(txRepo, walletRepo, catRepo)

        // 1. Initial Bon ("Aku bon ke Toko C 10.000") -> wallet = null, no balance change
        val bonRecord = addUseCase(
            type = TransactionType.BON_RECORD,
            title = "Bon",
            amount = 10000.0,
            date = LocalDate.of(2026, 11, 8),
            walletNameOrNull = null,
            categoryName = "Bon",
            note = "Aku bon ke Toko C 10.000"
        ).getOrThrow()

        assertTrue(bonRecord.isBonInitialRecord)
        assertNull(bonRecord.walletName)
        assertEquals(50000.0, dataSource.currentBalance.value, 0.01)

        // 2. Paying Bon ("Aku bayar bon ke Toko C cash") -> deducts from Cash wallet
        val bonPayment = addUseCase(
            type = TransactionType.EXPENSE,
            title = "Bon",
            amount = 10000.0,
            date = LocalDate.of(2026, 11, 8),
            walletNameOrNull = "Cash",
            categoryName = "Bon",
            note = "Aku bayar bon ke Toko C cash"
        ).getOrThrow()

        assertFalse(bonPayment.isBonInitialRecord)
        assertEquals(40000.0, dataSource.currentBalance.value, 0.01)
        assertEquals(40000.0, dataSource.wallets.value.first { it.name == "Cash" }.balance, 0.01)
    }

    @Test
    fun transferBetweenWallets_movesFundsWithoutChangingGlobalBalance() = runBlocking {
        val dataSource = FirestoreDataSource()
        val txRepo = TransactionRepositoryImpl(dataSource)
        val walletRepo = WalletRepositoryImpl(dataSource)
        val transferUseCase = TransferBetweenWalletsUseCase(txRepo)

        val bca = dataSource.createWallet("Bank BCA", "Debit", WalletType.BANK, 1500000.0, "#03396C")
        val gopay = dataSource.createWallet("GoPay", "E-Wallet", WalletType.E_WALLET, 250000.0, "#0081A7")
        val initialGlobal = dataSource.currentBalance.value

        transferUseCase(
            sourceWalletId = bca.id,
            destinationWalletId = gopay.id,
            amount = 150000.0,
            note = "Top up saldo GoPay"
        ).getOrThrow()

        assertEquals(1350000.0, dataSource.wallets.value.first { it.id == bca.id }.balance, 0.01)
        assertEquals(400000.0, dataSource.wallets.value.first { it.id == gopay.id }.balance, 0.01)
        assertEquals(initialGlobal, dataSource.currentBalance.value, 0.01)
    }

    @Test
    fun voiceParserAndDynamicAnalytics_produceExpectedResults() = runBlocking {
        val scannerRepo = ReceiptScannerRepositoryImpl(NetworkModule.geminiReceiptScanner)

        val kopi = scannerRepo.parseVoiceCommand("Bayar kopi 10.000 cash")
        assertEquals("Kopi", kopi.merchant)
        assertEquals(10000.0, kopi.total_amount, 0.01)
        assertEquals("Food", kopi.category)

        val hutang = scannerRepo.parseVoiceCommand("A hutang 100.000 dari cash")
        assertEquals("Hutang", hutang.category)
        assertEquals(100000.0, hutang.total_amount, 0.01)

        val dataSource = FirestoreDataSource()
        val txRepo = TransactionRepositoryImpl(dataSource)
        val walletRepo = WalletRepositoryImpl(dataSource)
        val catRepo = CategoryRepositoryImpl(dataSource)
        val addUseCase = AddTransactionUseCase(txRepo, walletRepo, catRepo)
        val analytics = GetMonthlyAnalyticsUseCase()

        dataSource.createWallet("Cash", "Dompet", WalletType.CASH, 200000.0, "#1E2530")
        addUseCase(TransactionType.EXPENSE, "Makan Siang", 50000.0, LocalDate.of(2026, 3, 10), "Cash", "Food", null).getOrThrow()
        addUseCase(TransactionType.EXPENSE, "Ojek", 20000.0, LocalDate.of(2026, 3, 11), "Cash", "Transport", null).getOrThrow()

        val marReport = analytics(2026, 3, false, dataSource.transactions.value)
        assertEquals(70000.0, marReport.totalAmount, 0.01)
        assertEquals(2, marReport.categoryBreakdown.size)
        assertEquals("Food", marReport.categoryBreakdown[0].categoryName)
        assertEquals(50000.0, marReport.categoryBreakdown[0].amount, 0.01)
    }

    @Test
    fun edgeCaseValidation_rejectsInvalidInputsAndSameWalletTransfer() = runBlocking {
        val dataSource = FirestoreDataSource()
        val txRepo = TransactionRepositoryImpl(dataSource)
        val walletRepo = WalletRepositoryImpl(dataSource)
        val catRepo = CategoryRepositoryImpl(dataSource)
        val addUseCase = AddTransactionUseCase(txRepo, walletRepo, catRepo)
        val transferUseCase = TransferBetweenWalletsUseCase(txRepo)

        val bca = dataSource.createWallet("Bank BCA", "Debit", WalletType.BANK, 500000.0, "#03396C")

        // Blank title rejected
        val blankTitleResult = addUseCase(TransactionType.EXPENSE, "   ", 10000.0, LocalDate.of(2026, 3, 15), "Bank BCA", "Food", null)
        assertTrue(blankTitleResult.isFailure)

        // Zero amount rejected
        val zeroAmountResult = addUseCase(TransactionType.EXPENSE, "Kopi", 0.0, LocalDate.of(2026, 3, 15), "Bank BCA", "Food", null)
        assertTrue(zeroAmountResult.isFailure)

        // Same wallet transfer rejected
        val sameWalletResult = transferUseCase(bca.id, bca.id, 50000.0, null)
        assertTrue(sameWalletResult.isFailure)
    }
}
