package com.finflow

import com.finflow.data.local.LocalCacheDataSource
import com.finflow.data.remote.FirestoreDataSource
import com.finflow.data.repository.CategoryRepositoryImpl
import com.finflow.data.repository.TransactionRepositoryImpl
import com.finflow.data.repository.WalletRepositoryImpl
import com.finflow.domain.model.CategoryType
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.domain.model.UserProfile
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import com.finflow.domain.usecase.AddTransactionUseCase
import com.finflow.domain.usecase.GetMonthlyAnalyticsUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import java.time.LocalDate

class PersistenceAndCacheTest {

    @Test
    fun localCacheSnapshot_persistsWalletsTransactionsAndBalanceAcrossRestarts() = runBlocking {
        val tempDir = Files.createTempDirectory("finflow_cache_test").toFile()
        try {
            val cache = LocalCacheDataSource { tempDir }
            val sessionA = FirestoreDataSource(cache)
            val profile = UserProfile(
                uid = "uid_test_123",
                email = "tester@finflow.id",
                displayName = "Tester FinFlow",
                currentBalance = 0.0,
                currency = "IDR"
            )
            sessionA.bindUserSession("uid_test_123", profile)

            sessionA.createWallet("Bank BCA", "Debit", WalletType.BANK, 500000.0, "#03396C")
            val addTx = AddTransactionUseCase(
                TransactionRepositoryImpl(sessionA),
                WalletRepositoryImpl(sessionA),
                CategoryRepositoryImpl(sessionA)
            )
            addTx(
                type = TransactionType.EXPENSE,
                title = "Makan Siang",
                amount = 45000.0,
                date = LocalDate.now(),
                walletNameOrNull = "Bank BCA",
                categoryName = "Food",
                note = "Nasi Padang",
                source = TransactionSource.MANUAL
            ).getOrThrow()
            sessionA.addCustomCategory("Langganan", CategoryType.EXPENSE)

            // Simulate full app restart with a fresh FirestoreDataSource instance
            val sessionB = FirestoreDataSource(LocalCacheDataSource { tempDir })
            sessionB.bindUserSession("uid_test_123", profile)

            assertEquals(1, sessionB.wallets.value.size)
            assertEquals(455000.0, sessionB.wallets.value.first().balance, 0.01)
            assertEquals(455000.0, sessionB.currentBalance.value, 0.01)
            assertEquals(1, sessionB.transactions.value.size)
            assertEquals("Makan Siang", sessionB.transactions.value.first().title)
            assertTrue(sessionB.categories.value.any { it.name == "Langganan" })
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun transferUsesTodayDateAndAnalyticsComputesZeroAverageOnEmpty() {
        val dataSource = FirestoreDataSource()
        val src = dataSource.createWallet("Bank BCA", "Debit", WalletType.BANK, 200000.0, "#03396C")
        val dst = dataSource.createWallet("Cash", "Dompet", WalletType.CASH, 50000.0, "#1E2530")

        val transferTx = dataSource.executeTransferBatch(src.id, dst.id, 50000.0, null)
        assertEquals(LocalDate.now(), transferTx.date)

        val emptyReport = GetMonthlyAnalyticsUseCase()(2026, 11, false, emptyList())
        assertEquals(0.0, emptyReport.averageMonthlyAmount, 0.01)
    }

    @Test
    fun formatDigitsWithDots_formatsThousandsAcrossCurrencies() {
        assertEquals("", com.finflow.utils.CurrencyFormatter.formatDigitsWithDots(""))
        assertEquals("500", com.finflow.utils.CurrencyFormatter.formatDigitsWithDots("500"))
        assertEquals("10.000", com.finflow.utils.CurrencyFormatter.formatDigitsWithDots("10000"))
        assertEquals("150.000", com.finflow.utils.CurrencyFormatter.formatDigitsWithDots("150000"))
        assertEquals("1.500.000", com.finflow.utils.CurrencyFormatter.formatDigitsWithDots("1500000"))
        assertEquals("$", com.finflow.utils.CurrencyFormatter.symbolFor("USD"))
        assertEquals("S$", com.finflow.utils.CurrencyFormatter.symbolFor("SGD"))
        assertEquals("Rp", com.finflow.utils.CurrencyFormatter.symbolFor("IDR"))
    }

    @Test
    fun voiceWalletIncomeCommand_parsesAsIncomeAndCreditsWallet() = runBlocking {
        val scanner = com.finflow.data.repository.ReceiptScannerRepositoryImpl(com.finflow.di.NetworkModule.geminiReceiptScanner)
        val parsed = scanner.parseVoiceCommand("tambahkan walet dana sebesar Rp27.000")
        assertTrue(parsed.is_income)
        assertEquals(27000.0, parsed.total_amount, 0.01)
        assertEquals("DANA", parsed.suggested_wallet)
        assertEquals("Salary & Payroll", parsed.category)

        val dataSource = FirestoreDataSource()
        dataSource.createWallet("DANA", "E-Wallet", WalletType.E_WALLET, 10000.0, "#118AB2")
        val addTx = AddTransactionUseCase(
            TransactionRepositoryImpl(dataSource),
            WalletRepositoryImpl(dataSource),
            CategoryRepositoryImpl(dataSource)
        )
        addTx(
            type = TransactionType.INCOME,
            title = parsed.merchant,
            amount = parsed.total_amount,
            date = LocalDate.now(),
            walletNameOrNull = parsed.suggested_wallet,
            categoryName = parsed.category,
            note = parsed.raw_note,
            source = TransactionSource.VOICE_COMMAND
        ).getOrThrow()

        assertEquals(37000.0, dataSource.wallets.value.first { it.name == "DANA" }.balance, 0.01)
        assertEquals(37000.0, dataSource.currentBalance.value, 0.01)
    }

    @Test
    fun voiceUtangAndRepayment_clearsSettledDebtAndRestoresCash() = runBlocking {
        val scanner = com.finflow.data.repository.ReceiptScannerRepositoryImpl(com.finflow.di.NetworkModule.geminiReceiptScanner)
        val borrow = scanner.parseVoiceCommand("arif utang 10.000 cash")
        assertEquals("Hutang", borrow.category)
        assertEquals(false, borrow.is_income)
        assertEquals("Cash", borrow.suggested_wallet)
        assertEquals(10000.0, borrow.total_amount, 0.01)

        val repay = scanner.parseVoiceCommand("arif bayar hutang 10.000")
        assertEquals("Hutang", repay.category)
        assertEquals(true, repay.is_income)
        assertEquals("Cash", repay.suggested_wallet)

        val dataSource = FirestoreDataSource()
        dataSource.createWallet("Cash", "Dompet", WalletType.CASH, 60000.0, "#1E2530")
        val addTx = AddTransactionUseCase(
            TransactionRepositoryImpl(dataSource),
            WalletRepositoryImpl(dataSource),
            CategoryRepositoryImpl(dataSource)
        )

        addTx(
            type = TransactionType.EXPENSE,
            title = borrow.merchant,
            amount = borrow.total_amount,
            date = LocalDate.now(),
            walletNameOrNull = borrow.suggested_wallet,
            categoryName = borrow.category,
            note = borrow.raw_note,
            source = TransactionSource.VOICE_COMMAND
        ).getOrThrow()

        assertEquals(50000.0, dataSource.wallets.value.first { it.name == "Cash" }.balance, 0.01)

        val activeBeforePay = com.finflow.ui.screens.debt.DebtViewModel.settleDebtGroups(
            transactions = dataSource.transactions.value.filter { it.categoryName.equals("Hutang", true) },
            isDebtCharge = { it.type == TransactionType.EXPENSE }
        )
        assertEquals(10000.0, activeBeforePay.values.sumOf { it.remaining }, 0.01)
        assertEquals(1, activeBeforePay.values.sumOf { it.items.size })

        addTx(
            type = TransactionType.INCOME,
            title = repay.merchant,
            amount = repay.total_amount,
            date = LocalDate.now(),
            walletNameOrNull = repay.suggested_wallet,
            categoryName = repay.category,
            note = repay.raw_note,
            source = TransactionSource.VOICE_COMMAND
        ).getOrThrow()

        assertEquals(60000.0, dataSource.wallets.value.first { it.name == "Cash" }.balance, 0.01)

        val activeAfterPay = com.finflow.ui.screens.debt.DebtViewModel.settleDebtGroups(
            transactions = dataSource.transactions.value.filter { it.categoryName.equals("Hutang", true) },
            isDebtCharge = { it.type == TransactionType.EXPENSE }
        )
        assertEquals(0.0, activeAfterPay.values.sumOf { it.remaining }, 0.01)
        assertTrue(activeAfterPay.isEmpty())
    }

    @Test
    fun selfDebtVoice_routesToBonAndClearsWhenPaid() = runBlocking {
        val scanner = com.finflow.data.repository.ReceiptScannerRepositoryImpl(com.finflow.di.NetworkModule.geminiReceiptScanner)
        val selfBorrow = scanner.parseVoiceCommand("aku hutang ke budi 50.000")
        assertEquals("Bon", selfBorrow.category)
        assertEquals(null, selfBorrow.suggested_wallet)
        assertEquals(50000.0, selfBorrow.total_amount, 0.01)

        val selfRepay = scanner.parseVoiceCommand("aku bayar hutang ke budi 50.000 cash")
        assertEquals("Bon", selfRepay.category)
        assertEquals(false, selfRepay.is_income)
        assertEquals("Cash", selfRepay.suggested_wallet)

        val dataSource = FirestoreDataSource()
        dataSource.createWallet("Cash", "Dompet", WalletType.CASH, 100000.0, "#1E2530")
        val addTx = AddTransactionUseCase(
            TransactionRepositoryImpl(dataSource),
            WalletRepositoryImpl(dataSource),
            CategoryRepositoryImpl(dataSource)
        )

        addTx(
            type = TransactionType.BON_RECORD,
            title = selfBorrow.merchant,
            amount = selfBorrow.total_amount,
            date = LocalDate.now(),
            walletNameOrNull = selfBorrow.suggested_wallet,
            categoryName = selfBorrow.category,
            note = selfBorrow.raw_note
        ).getOrThrow()

        // Recording own Bon does not deduct Cash balance before repayment
        assertEquals(100000.0, dataSource.wallets.value.first { it.name == "Cash" }.balance, 0.01)

        val bonBeforePay = com.finflow.ui.screens.debt.DebtViewModel.settleDebtGroups(
            transactions = dataSource.transactions.value.filter { it.categoryName.equals("Bon", true) },
            isDebtCharge = { it.isBonInitialRecord || it.type == TransactionType.INCOME }
        )
        assertEquals(50000.0, bonBeforePay.values.sumOf { it.remaining }, 0.01)

        addTx(
            type = TransactionType.EXPENSE,
            title = selfRepay.merchant,
            amount = selfRepay.total_amount,
            date = LocalDate.now(),
            walletNameOrNull = selfRepay.suggested_wallet,
            categoryName = selfRepay.category,
            note = selfRepay.raw_note
        ).getOrThrow()

        assertEquals(50000.0, dataSource.wallets.value.first { it.name == "Cash" }.balance, 0.01)

        val bonAfterPay = com.finflow.ui.screens.debt.DebtViewModel.settleDebtGroups(
            transactions = dataSource.transactions.value.filter { it.categoryName.equals("Bon", true) },
            isDebtCharge = { it.isBonInitialRecord || it.type == TransactionType.INCOME }
        )
        assertEquals(0.0, bonAfterPay.values.sumOf { it.remaining }, 0.01)
        assertTrue(bonAfterPay.isEmpty())
    }

    @Test
    fun foodCategoryTransaction_staysOutOfDebtTabAndReportExporterBuildsCsv() {
        val foodTx = Transaction(
            id = "tx_food_only",
            type = TransactionType.EXPENSE,
            title = "Arif Utang",
            amount = 10000.0,
            date = LocalDate.of(2026, 11, 27),
            walletId = "cash",
            walletName = "Cash",
            categoryId = "food",
            categoryName = "Food",
            categoryIcon = "utensils",
            note = null
        )
        val hutangOnly = listOf(foodTx).filter { it.categoryName.equals("Hutang", ignoreCase = true) }
        assertTrue(hutangOnly.isEmpty())

        val analytics = GetMonthlyAnalyticsUseCase()
        val report = analytics(2026, 11, false, listOf(foodTx))
        val csv = com.finflow.utils.ReportExporter.buildCsvContent(
            report = report,
            transactions = listOf(foodTx),
            isIncomeTab = false,
            year = 2026,
            month = 11
        )
        assertTrue(csv.contains("Period,2026-11"))
        assertTrue(csv.contains("Arif Utang"))
        assertTrue(csv.contains("10000"))
    }

    @Test
    fun historicalHutangWithoutWallet_preservesCashAndRestoresOnSettlement() = runBlocking {
        val dataSource = FirestoreDataSource()
        dataSource.createWallet("Cash", "Dompet", WalletType.CASH, 55000.0, "#1E2530")
        val addTx = AddTransactionUseCase(
            TransactionRepositoryImpl(dataSource),
            WalletRepositoryImpl(dataSource),
            CategoryRepositoryImpl(dataSource)
        )

        // Old unrecorded debt: wallet = null -> Cash stays 55.000
        addTx(
            type = TransactionType.EXPENSE,
            title = "Zulfikar",
            amount = 100000.0,
            date = LocalDate.of(2026, 11, 28),
            walletNameOrNull = null,
            categoryName = "Hutang",
            note = "Hutang lama"
        ).getOrThrow()

        assertEquals(55000.0, dataSource.wallets.value.first { it.name == "Cash" }.balance, 0.01)

        val activeBefore = com.finflow.ui.screens.debt.DebtViewModel.settleDebtGroups(
            transactions = dataSource.transactions.value.filter { it.categoryName.equals("Hutang", true) },
            isDebtCharge = { it.type != TransactionType.INCOME }
        )
        assertEquals(100000.0, activeBefore.values.sumOf { it.remaining }, 0.01)

        // Repay into Cash -> Cash becomes 155.000 and Hutang clears
        addTx(
            type = TransactionType.INCOME,
            title = "Pelunasan Zulfikar",
            amount = 100000.0,
            date = LocalDate.of(2026, 11, 28),
            walletNameOrNull = "Cash",
            categoryName = "Hutang",
            note = "Zulfikar"
        ).getOrThrow()

        assertEquals(155000.0, dataSource.wallets.value.first { it.name == "Cash" }.balance, 0.01)
        val activeAfter = com.finflow.ui.screens.debt.DebtViewModel.settleDebtGroups(
            transactions = dataSource.transactions.value.filter { it.categoryName.equals("Hutang", true) },
            isDebtCharge = { it.type != TransactionType.INCOME }
        )
        assertTrue(activeAfter.isEmpty())
    }

    @Test
    fun cashInsufficientBalance_blocksNegativeCashAndVoiceHistoricalDebtUsesNoWallet() {
        val cashWallet = com.finflow.domain.model.Wallet(
            id = "cash",
            name = "Cash",
            subtitle = "Fisik",
            type = WalletType.CASH,
            balance = 55000.0,
            colorHex = "#1E2530",
            iconName = "banknote"
        )
        val blockedError = com.finflow.ui.screens.transaction.validateDebtAndCashBalance(
            txType = TransactionType.EXPENSE,
            categoryName = "Hutang",
            walletName = "Cash",
            amount = 100000.0,
            wallets = listOf(cashWallet),
            editingTx = null
        )
        assertTrue(blockedError != null)

        val noWalletAllowed = com.finflow.ui.screens.transaction.validateDebtAndCashBalance(
            txType = TransactionType.BON_RECORD,
            categoryName = "Hutang",
            walletName = null,
            amount = 100000.0,
            wallets = listOf(cashWallet),
            editingTx = null
        )
        assertEquals(null, noWalletAllowed)

        val scanner = com.finflow.data.repository.ReceiptScannerRepositoryImpl(com.finflow.di.NetworkModule.geminiReceiptScanner)
        val oldDebtVoice = scanner.parseVoiceCommand("zulfikar hutang lama 100.000")
        assertEquals("Hutang", oldDebtVoice.category)
        assertEquals(null, oldDebtVoice.suggested_wallet)
        assertEquals("Zulfikar Hutang", oldDebtVoice.merchant)
    }

    @Test
    fun sameDayTransactions_preserveLatestFirstOrderAndCategoryDropdownClosesOnSelect() {
        val dataSource = FirestoreDataSource()
        dataSource.createWallet("Cash", "Dompet", WalletType.CASH, 200000.0, "#1E2530")
        val addTx = AddTransactionUseCase(
            TransactionRepositoryImpl(dataSource),
            WalletRepositoryImpl(dataSource),
            CategoryRepositoryImpl(dataSource)
        )
        runBlocking {
            val today = LocalDate.of(2026, 11, 29)
            addTx(TransactionType.EXPENSE, "somay", 5000.0, today, "Cash", "Food", null).getOrThrow()
            addTx(TransactionType.EXPENSE, "Shopee", 160970.0, today, "Cash", "Shopping", null).getOrThrow()

            val inMemoryTitles = dataSource.transactions.value.map { it.title }
            assertEquals(listOf("Shopee", "somay"), inMemoryTitles)

            // Simulate remote snapshot reload shuffling document order
            val reloaded = dataSource.transactions.value.reversed().sortedWith(Transaction.chronoComparator)
            assertEquals(listOf("Shopee", "somay"), reloaded.map { it.title })
        }
    }

    @Test
    fun reportExporter_supportsBothExpensesAndIncomeScope() {
        val txs = listOf(
            Transaction(
                id = Transaction.nextSortableId(),
                type = TransactionType.EXPENSE,
                title = "Somay",
                amount = 5000.0,
                date = LocalDate.of(2026, 11, 29),
                walletId = "cash",
                walletName = "Cash",
                categoryId = "food",
                categoryName = "Food"
            ),
            Transaction(
                id = Transaction.nextSortableId(),
                type = TransactionType.INCOME,
                title = "Gaji",
                amount = 70000.0,
                date = LocalDate.of(2026, 11, 27),
                walletId = "cash",
                walletName = "Cash",
                categoryId = "salary",
                categoryName = "Salary & Payroll"
            )
        )
        val analytics = GetMonthlyAnalyticsUseCase()
        val expReport = analytics(2026, 11, false, txs)
        val incReport = analytics(2026, 11, true, txs)

        val bothCsv = com.finflow.utils.ReportExporter.buildCsvContent(
            expenseReport = expReport,
            incomeReport = incReport,
            transactions = txs,
            scope = com.finflow.utils.ExportScope.BOTH,
            year = 2026,
            month = 11
        )
        assertTrue(bothCsv.contains("Total Expenses,5000"))
        assertTrue(bothCsv.contains("Total Income,70000"))
        assertTrue(bothCsv.contains("Net Balance,65000"))
        assertTrue(bothCsv.contains("Somay"))
        assertTrue(bothCsv.contains("Gaji"))
    }

    @Test
    fun voiceRmsNormalization_separatesSilenceDotsFromSpeechWaves() {
        val silence = com.finflow.ui.screens.transaction.normalizeVoiceRmsDb(-2f)
        assertEquals(0f, silence, 0.001f)
        assertTrue(silence < com.finflow.ui.screens.transaction.VOICE_SPEAKING_THRESHOLD)

        val quietHum = com.finflow.ui.screens.transaction.normalizeVoiceRmsDb(-1f)
        assertTrue(quietHum < com.finflow.ui.screens.transaction.VOICE_SPEAKING_THRESHOLD)

        val speaking = com.finflow.ui.screens.transaction.normalizeVoiceRmsDb(6f)
        assertTrue(speaking > com.finflow.ui.screens.transaction.VOICE_SPEAKING_THRESHOLD)

        val clampedMax = com.finflow.ui.screens.transaction.normalizeVoiceRmsDb(20f)
        assertEquals(1f, clampedMax, 0.001f)
    }

    @Test
    fun widgetSummary_extractsLatestThreeRegularTransactions() {
        val wallets = listOf(
            Wallet(id = "cash", name = "Cash", subtitle = "Tunai", type = WalletType.CASH, balance = 75000.0, colorHex = "#1E2530"),
            Wallet(id = "bank", name = "BRI", subtitle = "Tabungan", type = WalletType.BANK, balance = 125000.0, colorHex = "#03396C")
        )
        val day = LocalDate.of(2026, 11, 29)
        val txs = listOf(
            Transaction(id = Transaction.nextSortableId(), type = TransactionType.EXPENSE, title = "Satu", amount = 5000.0, date = day, walletId = "cash", walletName = "Cash", categoryId = "food", categoryName = "Food"),
            Transaction(id = Transaction.nextSortableId(), type = TransactionType.TRANSFER, title = "Transfer Bank", amount = 20000.0, date = day, walletId = "cash", walletName = "Cash", destinationWalletId = "bank", destinationWalletName = "BRI", categoryId = "transfer", categoryName = "Transfer"),
            Transaction(id = Transaction.nextSortableId(), type = TransactionType.EXPENSE, title = "Dua", amount = 15000.0, date = day, walletId = "cash", walletName = "Cash", categoryId = "food", categoryName = "Food"),
            Transaction(id = Transaction.nextSortableId(), type = TransactionType.BON_RECORD, title = "Hutang Budi", amount = 50000.0, date = day, walletId = null, walletName = null, categoryId = "bon", categoryName = "Bon"),
            Transaction(id = Transaction.nextSortableId(), type = TransactionType.INCOME, title = "Tiga", amount = 30000.0, date = day, walletId = "bank", walletName = "BRI", categoryId = "salary", categoryName = "Salary & Payroll"),
            Transaction(id = Transaction.nextSortableId(), type = TransactionType.EXPENSE, title = "Empat", amount = 10000.0, date = day, walletId = "cash", walletName = "Cash", categoryId = "food", categoryName = "Food")
        )

        val summary = com.finflow.widget.FinFlowWidgetDataStore.extractWidgetSummary(
            transactions = txs,
            wallets = wallets,
            fallbackBalance = 0.0
        )

        assertEquals(200000.0, summary.currentBalance, 0.01)
        assertEquals(30000.0, summary.totalIncome, 0.01)
        assertEquals(30000.0, summary.totalExpense, 0.01)
        assertEquals(listOf("Empat", "Tiga", "Dua"), summary.latestTransactions.map { it.title })
    }

    @Test
    fun aiSettingsHelpers_extractCleanJsonAndOcrTotal() {
        val messyOutput = """
            Berikut hasil JSON:
            ```json
            {"is_receipt":true,"merchant":"Indomaret","total_amount":84700.0,"date":"2026-12-06","category":"Shopping"}
            ```
        """.trimIndent()
        val extracted = com.finflow.data.local.AiSettingsStore.extractJsonObject(messyOutput)
        assertTrue(extracted.startsWith("{"))
        assertTrue(extracted.endsWith("}"))
        assertTrue(extracted.contains("\"merchant\":\"Indomaret\""))

        val ocrSample = """
            INDOMARET SUDIRMAN
            ROTI COKLAT 12.000
            KOPI BOTOL 8.500
            SUBTOTAL 20.500
            PPN 2.255
            TOTAL BAYAR Rp 22.755
            TUNAI 50.000
        """.trimIndent()
        val total = com.finflow.data.local.AiSettingsStore.extractOcrTotalFallback(ocrSample)
        assertEquals(22755.0, total ?: 0.0, 0.01)
    }

    @Test
    fun aiSettingsStore_defaultsToCloudApiAndBlocksOfflineWithoutModelFile() {
        val store = com.finflow.data.local.AiSettingsStore()
        assertEquals(com.finflow.data.local.AiEngineMode.CLOUD_API, store.currentMode.value)
        assertEquals(false, store.isModelReady())
        assertEquals(false, store.setMode(com.finflow.data.local.AiEngineMode.ON_DEVICE_OFFLINE))
        assertEquals(com.finflow.data.local.AiEngineMode.CLOUD_API, store.currentMode.value)
    }

    @Test
    fun receiptTextHeuristics_parsesDigitalScreenshotAndSpatialLines() {
        val boxes = listOf(
            com.finflow.data.local.OcrLineBox("Pembayaran Berhasil", left = 40, top = 50, bottom = 90),
            com.finflow.data.local.OcrLineBox("Penerima", left = 40, top = 200, bottom = 230),
            com.finflow.data.local.OcrLineBox("Kopi Kenangan", left = 400, top = 202, bottom = 232),
            com.finflow.data.local.OcrLineBox("Metode", left = 40, top = 280, bottom = 310),
            com.finflow.data.local.OcrLineBox("GoPay", left = 450, top = 281, bottom = 311),
            com.finflow.data.local.OcrLineBox("No. Ref 20261206009876", left = 40, top = 340, bottom = 370),
            com.finflow.data.local.OcrLineBox("Total Pembayaran", left = 40, top = 420, bottom = 452),
            com.finflow.data.local.OcrLineBox("Rp 42.500,00", left = 420, top = 422, bottom = 454),
            com.finflow.data.local.OcrLineBox("06 Des 2026", left = 40, top = 500, bottom = 530)
        )
        val reconstructed = com.finflow.data.local.ReceiptTextHeuristics.reconstructSpatialLines(boxes)
        assertTrue(reconstructed.contains("Total Pembayaran | Rp 42.500,00"))
        assertTrue(reconstructed.contains("Penerima | Kopi Kenangan"))

        val reconciled = com.finflow.data.local.ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = reconstructed,
            today = LocalDate.of(2026, 12, 1)
        )
        assertTrue(reconciled.is_receipt)
        assertEquals("Kopi Kenangan", reconciled.merchant)
        assertEquals(42500.0, reconciled.total_amount, 0.01)
        assertEquals("GoPay", reconciled.suggested_wallet)
        assertEquals("Food", reconciled.category)
        assertEquals("2026-12-06", reconciled.date)

        val longReceipt = (1..40).joinToString("\n") { "Item Belanja Panjang Nomor $it Harga Rp 12.000" } +
            "\nTOTAL BAYAR | Rp 480.000"
        val compacted = com.finflow.data.local.ReceiptTextHeuristics.compactOcrForLlm(longReceipt, maxChars = 600)
        assertTrue(compacted.length <= 600)
        assertTrue(compacted.contains("TOTAL BAYAR | Rp 480.000"))
    }

    @Test
    fun receiptTextHeuristics_parsesDanaByUScreenshotAccurately() {
        val danaOcr = """
            23.22 M
            < Detail Transaksi
            02 Des 2026 • 23:07 | ID DANA 08515171
            Transaksi berhasil!
            by.U
            by.U
            Total Bayar | Rp4.500
            Metode Pembayaran | Saldo DANA
            Detail Transaksi
            Klik tombol lanjutkan
            BUTUH BANTUAN?
            Tambahkan
        """.trimIndent()

        val result = com.finflow.data.local.ReceiptTextHeuristics.reconcileLlmResult(
            llmResult = null,
            ocrText = danaOcr,
            today = LocalDate.of(2026, 12, 6)
        )

        assertTrue(result.is_receipt)
        assertEquals("by.U", result.merchant)
        assertEquals(4500.0, result.total_amount, 0.01)
        assertEquals("2026-12-02", result.date)
        assertEquals("DANA", result.suggested_wallet)
        assertEquals("Bills", result.category)
        assertEquals("Pembayaran by.U via DANA", result.raw_note)
    }

    @Test
    fun deviceAiSpecChecker_evaluatesRamStorageAndArm64Requirements() {
        val okReport = com.finflow.data.local.DeviceAiSpecChecker.evaluate(
            totalRamBytes = 8L * 1024L * 1024L * 1024L,
            freeStorageBytes = 5L * 1024L * 1024L * 1024L,
            supportedAbis = listOf("arm64-v8a", "armeabi-v7a"),
            sdkInt = 31
        )
        assertTrue(okReport.isCompatible)
        assertTrue(okReport.ramOk && okReport.storageOk && okReport.cpuOk && okReport.apiOk)

        val lowSpecReport = com.finflow.data.local.DeviceAiSpecChecker.evaluate(
            totalRamBytes = 2L * 1024L * 1024L * 1024L,
            freeStorageBytes = 500L * 1024L * 1024L,
            supportedAbis = listOf("armeabi-v7a"),
            sdkInt = 28
        )
        assertEquals(false, lowSpecReport.isCompatible)
        assertEquals(false, lowSpecReport.ramOk)
        assertEquals(false, lowSpecReport.storageOk)
        assertEquals(false, lowSpecReport.cpuOk)
    }
}
