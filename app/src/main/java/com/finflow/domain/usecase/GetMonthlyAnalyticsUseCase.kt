package com.finflow.domain.usecase

import com.finflow.domain.model.CategoryBreakdownItem
import com.finflow.domain.model.MonthlyBarMetric
import com.finflow.domain.model.MonthlyReport
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.TransactionType
import com.finflow.utils.DateUtils
import kotlin.math.roundToInt

class GetMonthlyAnalyticsUseCase {

    operator fun invoke(
        year: Int,
        month: Int,
        isIncomeTab: Boolean,
        transactions: List<Transaction>
    ): MonthlyReport {
        val targetType = if (isIncomeTab) TransactionType.INCOME else TransactionType.EXPENSE
        val validTxs = transactions.filter {
            it.type == targetType &&
                it.date.year == year &&
                !it.categoryName.equals("Hutang", ignoreCase = true) &&
                !it.categoryName.equals("Bon", ignoreCase = true)
        }

        val bars = (1..12).map { m ->
            val monthTotal = validTxs.filter { it.date.monthValue == m }.sumOf { it.amount }
            MonthlyBarMetric(
                monthIndex = m,
                monthLabel = DateUtils.shortMonthName(m),
                amount = monthTotal
            )
        }

        val activeMonthTxs = validTxs.filter { it.date.monthValue == month }
        val activeMonthTotal = activeMonthTxs.sumOf { it.amount }

        val activeYearTotal = validTxs.sumOf { it.amount }
        val activeMonthsCount = bars.count { it.amount > 0 }
        val averageMonthlyAmount = if (activeMonthsCount > 0) activeYearTotal / activeMonthsCount else 0.0

        val categoryGroups = activeMonthTxs.groupBy { it.categoryName.trim() }
        val breakdown = categoryGroups.map { (catName, txList) ->
            val catTotal = txList.sumOf { it.amount }
            val pct = if (activeMonthTotal > 0) ((catTotal / activeMonthTotal) * 100).roundToInt() else 0
            val sample = txList.first()
            CategoryBreakdownItem(
                categoryId = sample.categoryId,
                categoryName = catName,
                iconName = sample.categoryIcon,
                colorHex = "#F1F2F6",
                barColorHex = if (isIncomeTab) "#00B894" else "#EA580C",
                amount = catTotal,
                percentage = pct
            )
        }.sortedByDescending { it.amount }

        return MonthlyReport(
            year = year,
            month = month,
            isIncomeTab = isIncomeTab,
            totalAmount = activeMonthTotal,
            averageMonthlyAmount = averageMonthlyAmount,
            monthlyBars = bars,
            categoryBreakdown = breakdown
        )
    }
}
