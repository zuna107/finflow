package com.finflow.data.remote

import com.finflow.domain.model.Category
import com.finflow.domain.model.CategoryType
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionSource
import com.finflow.domain.model.TransactionType
import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import java.time.LocalDate

internal object FirestoreSeedData {
    fun seedWallets(): List<Wallet> = listOf(
        Wallet(
            id = "bca",
            name = "Bank BCA",
            subtitle = "Paspor Platinum Debit",
            type = WalletType.BANK,
            balance = 1500000.0,
            colorHex = "#03396C",
            iconName = "building_bank",
            isDefault = false
        ),
        Wallet(
            id = "gopay",
            name = "GoPay",
            subtitle = "E-Wallet Utama",
            type = WalletType.E_WALLET,
            balance = 250000.0,
            colorHex = "#0081A7",
            iconName = "wallet",
            isDefault = false
        ),
        Wallet(
            id = "dana",
            name = "DANA",
            subtitle = "E-Wallet",
            type = WalletType.E_WALLET,
            balance = 10000.0,
            colorHex = "#118AB2",
            iconName = "credit_card",
            isDefault = false
        ),
        Wallet(
            id = "cash",
            name = "Cash",
            subtitle = "Fisik di Dompet",
            type = WalletType.CASH,
            balance = 50000.0,
            colorHex = "#1E2530",
            iconName = "banknote",
            isDefault = true
        )
    )

    fun seedCategories(): List<Category> = listOf(
        Category("food", "Food", CategoryType.EXPENSE, "utensils", "#FFF3E0"),
        Category("transport", "Transport", CategoryType.EXPENSE, "car", "#F1F2F6"),
        Category("shopping", "Shopping", CategoryType.EXPENSE, "shopping_bag", "#E0F7FA"),
        Category("entertainment", "Entertainment", CategoryType.EXPENSE, "gamepad", "#EDE9FE"),
        Category("health", "Health", CategoryType.EXPENSE, "heart_pulse", "#FFEAEA"),
        Category("education", "Education", CategoryType.EXPENSE, "book_open", "#E3F2FD"),
        Category("bills", "Bills", CategoryType.EXPENSE, "zap", "#FFF8E1"),
        Category("investment", "Investment", CategoryType.EXPENSE, "trending_up", "#E6F8F3"),
        Category("others", "Others", CategoryType.EXPENSE, "grid", "#E2E8F0"),
        Category("salary_payroll", "Salary & Payroll", CategoryType.INCOME, "banknote", "#E6F8F3"),
        Category("investment_return", "Investment Return", CategoryType.INCOME, "trending_up", "#EDE9FE"),
        Category("hutang", "Hutang", CategoryType.DEBT, "book_open", "#F3EFFE"),
        Category("bon", "Bon", CategoryType.DEBT, "book_open", "#F1F5F9")
    )

    fun seedTransactions(): List<Transaction> = listOf(
        Transaction(
            id = "tx_pawoon",
            type = TransactionType.EXPENSE,
            title = "Pawoon Resto",
            amount = 84700.0,
            date = LocalDate.of(2026, 3, 15),
            walletId = "dana",
            walletName = "DANA",
            categoryId = "food",
            categoryName = "Food",
            categoryIcon = "utensils",
            note = "Beli martabak manis dan telur"
        ),
        Transaction(
            id = "tx_crispy",
            type = TransactionType.EXPENSE,
            title = "Crispy Chicken",
            amount = 21000.0,
            date = LocalDate.of(2026, 3, 15),
            walletId = "cash",
            walletName = "Cash",
            categoryId = "food",
            categoryName = "Food",
            categoryIcon = "utensils",
            note = "Pembelian Crispy Chicken"
        ),
        Transaction(
            id = "tx_gorengan",
            type = TransactionType.EXPENSE,
            title = "Gorengan",
            amount = 5000.0,
            date = LocalDate.of(2026, 3, 15),
            walletId = "gopay",
            walletName = "GoPay",
            categoryId = "food",
            categoryName = "Food",
            categoryIcon = "utensils",
            note = null
        ),
        Transaction(
            id = "tx_hutang_out",
            type = TransactionType.EXPENSE,
            title = "Hutang",
            amount = 100000.0,
            date = LocalDate.of(2026, 11, 8),
            walletId = "cash",
            walletName = "Cash",
            categoryId = "hutang",
            categoryName = "Hutang",
            categoryIcon = "book_open",
            note = "A hutang 100.000 dari cash",
            source = TransactionSource.VOICE_COMMAND
        ),
        Transaction(
            id = "tx_hutang_in",
            type = TransactionType.INCOME,
            title = "Hutang",
            amount = 100000.0,
            date = LocalDate.of(2026, 11, 8),
            walletId = "dana",
            walletName = "DANA",
            categoryId = "hutang",
            categoryName = "Hutang",
            categoryIcon = "book_open",
            note = "A bayar hutang 100.000",
            source = TransactionSource.VOICE_COMMAND
        ),
        Transaction(
            id = "tx_bon_record",
            type = TransactionType.BON_RECORD,
            title = "Bon",
            amount = 10000.0,
            date = LocalDate.of(2026, 11, 8),
            walletId = null,
            walletName = null,
            categoryId = "bon",
            categoryName = "Bon",
            categoryIcon = "book_open",
            note = "Aku bon ke Toko C 10.000",
            source = TransactionSource.VOICE_COMMAND
        ),
        Transaction(
            id = "tx_bon_pay",
            type = TransactionType.EXPENSE,
            title = "Bon",
            amount = 10000.0,
            date = LocalDate.of(2026, 11, 8),
            walletId = "cash",
            walletName = "Cash",
            categoryId = "bon",
            categoryName = "Bon",
            categoryIcon = "book_open",
            note = "Aku bayar bon ke Toko C cash",
            source = TransactionSource.VOICE_COMMAND
        )
    )
}
