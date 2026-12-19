package com.finflow.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.finflow.domain.model.MonthlyReport
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import java.io.File
import java.util.Locale

enum class ExportScope(val label: String) {
    EXPENSES("Pengeluaran"),
    INCOME("Pemasukan"),
    BOTH("Keduanya (Pengeluaran & Pemasukan)")
}

object ReportExporter {

    fun buildFileName(year: Int, month: Int, scope: ExportScope): String {
        val tag = when (scope) {
            ExportScope.EXPENSES -> "Expenses"
            ExportScope.INCOME -> "Income"
            ExportScope.BOTH -> "All"
        }
        return String.format(Locale.US, "FinFlow_%s_%04d-%02d.csv", tag, year, month)
    }

    fun buildCsvContent(
        report: MonthlyReport,
        transactions: List<Transaction>,
        isIncomeTab: Boolean,
        year: Int,
        month: Int
    ): String {
        val scope = if (isIncomeTab) ExportScope.INCOME else ExportScope.EXPENSES
        return buildCsvContent(
            expenseReport = if (isIncomeTab) null else report,
            incomeReport = if (isIncomeTab) report else null,
            transactions = transactions,
            scope = scope,
            year = year,
            month = month
        )
    }

    fun buildCsvContent(
        expenseReport: MonthlyReport?,
        incomeReport: MonthlyReport?,
        transactions: List<Transaction>,
        scope: ExportScope,
        year: Int,
        month: Int
    ): String {
        val period = String.format(Locale.US, "%04d-%02d", year, month)
        val sb = StringBuilder()

        sb.appendLine("FinFlow Monthly Report")
        sb.appendLine("Period,$period")
        sb.appendLine("Type,${escapeCsv(scope.label)}")
        if (scope == ExportScope.EXPENSES || scope == ExportScope.BOTH) {
            sb.appendLine("Total Expenses,${(expenseReport?.totalAmount ?: 0.0).toLong()}")
        }
        if (scope == ExportScope.INCOME || scope == ExportScope.BOTH) {
            sb.appendLine("Total Income,${(incomeReport?.totalAmount ?: 0.0).toLong()}")
        }
        if (scope == ExportScope.BOTH) {
            val net = (incomeReport?.totalAmount ?: 0.0) - (expenseReport?.totalAmount ?: 0.0)
            sb.appendLine("Net Balance,${net.toLong()}")
        }
        sb.appendLine()

        if ((scope == ExportScope.EXPENSES || scope == ExportScope.BOTH) && expenseReport != null) {
            appendBreakdownSection(sb, "Expenses Category Breakdown", expenseReport)
        }
        if ((scope == ExportScope.INCOME || scope == ExportScope.BOTH) && incomeReport != null) {
            appendBreakdownSection(sb, "Income Category Breakdown", incomeReport)
        }

        val allowedTypes = when (scope) {
            ExportScope.EXPENSES -> setOf(TransactionType.EXPENSE)
            ExportScope.INCOME -> setOf(TransactionType.INCOME)
            ExportScope.BOTH -> setOf(TransactionType.EXPENSE, TransactionType.INCOME)
        }
        val matchingTxs = transactions
            .filter { tx ->
                tx.date.year == year &&
                    tx.date.monthValue == month &&
                    tx.type in allowedTypes &&
                    !tx.categoryName.equals("Hutang", ignoreCase = true) &&
                    !tx.categoryName.equals("Bon", ignoreCase = true)
            }
            .sortedWith(Transaction.chronoComparator)

        sb.appendLine("Transactions")
        sb.appendLine("Date,Type,Title,Category,Wallet,Amount,Note")
        matchingTxs.forEach { tx ->
            sb.appendLine(
                listOf(
                    tx.date.toString(),
                    tx.type.name,
                    escapeCsv(tx.title),
                    escapeCsv(tx.categoryName),
                    escapeCsv(tx.walletName ?: "Tanpa Wallet"),
                    tx.amount.toLong().toString(),
                    escapeCsv(tx.note.orEmpty())
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun appendBreakdownSection(sb: StringBuilder, heading: String, report: MonthlyReport) {
        sb.appendLine(heading)
        sb.appendLine("Category,Percentage,Amount")
        report.categoryBreakdown.forEach { cat ->
            sb.appendLine("${escapeCsv(cat.categoryName)},${cat.percentage}%,${cat.amount.toLong()}")
        }
        sb.appendLine()
    }

    fun exportAndShareCsv(
        context: Context,
        expenseReport: MonthlyReport,
        incomeReport: MonthlyReport,
        transactions: List<Transaction>,
        scope: ExportScope,
        year: Int,
        month: Int
    ): Result<String> = runCatching {
        val fileName = buildFileName(year, month, scope)
        val csv = buildCsvContent(expenseReport, incomeReport, transactions, scope, year, month)

        val savedToDownloads = saveToDownloadsIfSupported(context, fileName, csv)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val shareFile = File(exportDir, fileName)
        shareFile.writeText(csv, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", shareFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "FinFlow Report $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Bagikan Laporan CSV").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)

        if (savedToDownloads) {
            "Tersimpan ke Downloads & dibagikan: $fileName"
        } else {
            "File CSV siap dibagikan: $fileName"
        }
    }

    private fun saveToDownloadsIfSupported(context: Context, fileName: String, csv: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(itemUri)?.use { out ->
                out.write(csv.toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun escapeCsv(raw: String): String {
        val clean = raw.replace("\r", " ").replace("\n", " ")
        return if (clean.contains(",") || clean.contains("\"")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else clean
    }
}
