package com.finflow.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class CategoryBreakdownItem(
    val categoryId: String,
    val categoryName: String,
    val iconName: String,
    val colorHex: String,
    val barColorHex: String,
    val amount: Double,
    val percentage: Int
)

@Immutable
data class MonthlyBarMetric(
    val monthIndex: Int, // 1..12
    val monthLabel: String, // "Jan".."Dec"
    val amount: Double
)

@Immutable
data class MonthlyReport(
    val year: Int,
    val month: Int, // 1..12
    val isIncomeTab: Boolean,
    val totalAmount: Double,
    val averageMonthlyAmount: Double,
    val monthlyBars: List<MonthlyBarMetric>,
    val categoryBreakdown: List<CategoryBreakdownItem>
)
