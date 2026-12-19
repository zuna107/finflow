package com.finflow.ui.theme

import androidx.compose.ui.graphics.Color

val ColorBgApp = Color(0xFFF8F9FA)
val ColorSurface = Color(0xFFFFFFFF)
val ColorPrimary = Color(0xFF6C5CE7)
val ColorPrimaryLight = Color(0xFFEDE9FE)
val ColorSecondaryBg = Color(0xFFF1F2F6)
val ColorTextMain = Color(0xFF1E1E2D)
val ColorTextMuted = Color(0xFF8F92A1)
val ColorIncome = Color(0xFF00B894)
val ColorIncomeBg = Color(0xFFE6F8F3)
val ColorExpense = Color(0xFFFF7675)
val ColorExpenseBar = Color(0xFFEA580C)
val ColorExpenseBg = Color(0xFFFFEAEA)
val ColorBorder = Color(0xFFE2E8F0)

val WalletNavy = Color(0xFF03396C)
val WalletTeal = Color(0xFF0081A7)
val WalletBlue = Color(0xFF118AB2)
val WalletSlate = Color(0xFF1E2530)

val CategoryFoodBg = Color(0xFFFFF3E0)
val CategoryFoodIcon = Color(0xFFEA580C)
val CategoryTransportBg = Color(0xFFF1F2F6)
val CategoryShoppingBg = Color(0xFFE0F7FA)
val CategoryEntertainmentBg = Color(0xFFEDE9FE)
val CategoryHealthBg = Color(0xFFFFEAEA)
val CategoryEducationBg = Color(0xFFE3F2FD)
val CategoryBillsBg = Color(0xFFFFF8E1)
val CategoryInvestmentBg = Color(0xFFE6F8F3)
val CategoryHutangBg = Color(0xFFF3EFFE)
val CategoryBonBg = Color(0xFFF1F5F9)
val CategoryOthersBg = Color(0xFFE2E8F0)

fun parseHexColor(hex: String, fallback: Color = WalletSlate): Color {
    val clean = hex.trim().removePrefix("#")
    return try {
        when (clean.length) {
            6 -> Color(clean.toLong(16) or 0xFF000000L)
            8 -> Color(clean.toLong(16))
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
