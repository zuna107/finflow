package com.finflow.domain.model

import androidx.compose.runtime.Immutable

enum class CategoryType {
    EXPENSE,
    INCOME,
    DEBT
}

@Immutable
data class Category(
    val id: String,
    val name: String,
    val type: CategoryType = CategoryType.EXPENSE,
    val iconName: String = "grid",
    val colorHex: String = "#F1F2F6",
    val isCustom: Boolean = false
)
