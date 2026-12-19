package com.finflow.domain.model

import androidx.compose.runtime.Immutable

enum class WalletType(val label: String) {
    E_WALLET("E-Wallet"),
    BANK("Bank"),
    CASH("Cash")
}

@Immutable
data class Wallet(
    val id: String,
    val name: String,
    val subtitle: String = "",
    val type: WalletType = WalletType.E_WALLET,
    val balance: Double = 0.0,
    val colorHex: String = "#1E2530",
    val iconName: String = "wallet",
    val isDefault: Boolean = false
) {
    companion object {
        val COLOR_TOKENS = listOf(
            "#1E2530", // Dark Slate
            "#03396C", // Navy
            "#0F766E", // Emerald
            "#BE123C", // Crimson
            "#B45309", // Amber
            "#4338CA"  // Indigo
        )
    }
}
