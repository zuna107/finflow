package com.finflow.data.model

import com.finflow.domain.model.Wallet
import com.finflow.domain.model.WalletType
import kotlinx.serialization.Serializable

@Serializable
data class WalletDto(
    val id: String = "",
    val name: String = "",
    val subtitle: String? = null,
    val type: String = "E_WALLET",
    val balance: Double = 0.0,
    val color_hex: String = "#1E2530",
    val icon_name: String = "wallet",
    val is_default: Boolean = false
) {
    fun toDomain() = Wallet(
        id = id,
        name = name,
        subtitle = subtitle ?: "",
        type = runCatching { WalletType.valueOf(type) }.getOrDefault(WalletType.E_WALLET),
        balance = balance,
        colorHex = color_hex,
        iconName = icon_name,
        isDefault = is_default
    )
}
