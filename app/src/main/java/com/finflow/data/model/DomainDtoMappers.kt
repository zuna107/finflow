package com.finflow.data.model

import com.finflow.domain.model.Category
import com.finflow.domain.model.Transaction
import com.finflow.domain.model.UserProfile
import com.finflow.domain.model.Wallet
import com.finflow.utils.DateUtils
import com.google.firebase.firestore.DocumentSnapshot

fun UserProfile.toDto() = UserProfileDto(
    uid = uid,
    email = email,
    display_name = displayName,
    photo_url = photoUrl,
    current_balance = currentBalance,
    currency = currency
)

fun Wallet.toDto() = WalletDto(
    id = id,
    name = name,
    subtitle = subtitle.ifBlank { null },
    type = type.name,
    balance = balance,
    color_hex = colorHex,
    icon_name = iconName,
    is_default = isDefault
)

fun Category.toDto() = CategoryDto(
    id = id,
    name = name,
    type = type.name,
    icon_name = iconName,
    color_hex = colorHex,
    is_custom = isCustom
)

fun Transaction.toDto() = TransactionDto(
    id = id,
    type = type.name,
    title = title,
    amount = amount,
    date = DateUtils.toIsoString(date),
    wallet_id = walletId,
    wallet_name = walletName,
    destination_wallet_id = destinationWalletId,
    destination_wallet_name = destinationWalletName,
    category_id = categoryId,
    category_name = categoryName,
    category_icon = categoryIcon,
    note = note,
    source = source.name
)

fun UserProfileDto.toFirestoreMap(): Map<String, Any?> = mapOf(
    "uid" to uid,
    "email" to email,
    "display_name" to display_name,
    "photo_url" to photo_url,
    "current_balance" to current_balance,
    "currency" to currency
)

fun WalletDto.toFirestoreMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "name" to name,
    "subtitle" to subtitle,
    "type" to type,
    "balance" to balance,
    "color_hex" to color_hex,
    "icon_name" to icon_name,
    "is_default" to is_default
)

fun CategoryDto.toFirestoreMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "name" to name,
    "type" to type,
    "icon_name" to icon_name,
    "color_hex" to color_hex,
    "is_custom" to is_custom
)

fun TransactionDto.toFirestoreMap(): Map<String, Any?> = mapOf(
    "id" to id,
    "type" to type,
    "title" to title,
    "amount" to amount,
    "date" to date,
    "wallet_id" to wallet_id,
    "wallet_name" to wallet_name,
    "destination_wallet_id" to destination_wallet_id,
    "destination_wallet_name" to destination_wallet_name,
    "category_id" to category_id,
    "category_name" to category_name,
    "category_icon" to category_icon,
    "note" to note,
    "source" to source
)

fun DocumentSnapshot.toUserProfileDomain(): UserProfile? {
    if (!exists()) return null
    return UserProfileDto(
        uid = getString("uid") ?: id,
        email = getString("email") ?: "",
        display_name = getString("display_name") ?: "User",
        photo_url = getString("photo_url"),
        current_balance = getDouble("current_balance") ?: 0.0,
        currency = getString("currency") ?: "IDR"
    ).toDomain()
}

fun DocumentSnapshot.toWalletDomain(): Wallet = WalletDto(
    id = getString("id") ?: id,
    name = getString("name") ?: "",
    subtitle = getString("subtitle"),
    type = getString("type") ?: "E_WALLET",
    balance = getDouble("balance") ?: 0.0,
    color_hex = getString("color_hex") ?: "#1E2530",
    icon_name = getString("icon_name") ?: "wallet",
    is_default = getBoolean("is_default") ?: false
).toDomain()

fun DocumentSnapshot.toCategoryDomain(): Category = CategoryDto(
    id = getString("id") ?: id,
    name = getString("name") ?: "",
    type = getString("type") ?: "EXPENSE",
    icon_name = getString("icon_name") ?: "grid",
    color_hex = getString("color_hex") ?: "#F1F2F6",
    is_custom = getBoolean("is_custom") ?: false
).toDomain()

fun DocumentSnapshot.toTransactionDomain(): Transaction = TransactionDto(
    id = getString("id") ?: id,
    type = getString("type") ?: "EXPENSE",
    title = getString("title") ?: "",
    amount = getDouble("amount") ?: 0.0,
    date = getString("date") ?: "2026-03-15",
    wallet_id = getString("wallet_id"),
    wallet_name = getString("wallet_name"),
    destination_wallet_id = getString("destination_wallet_id"),
    destination_wallet_name = getString("destination_wallet_name"),
    category_id = getString("category_id") ?: "others",
    category_name = getString("category_name") ?: "Others",
    category_icon = getString("category_icon") ?: "grid",
    note = getString("note"),
    source = getString("source") ?: "MANUAL"
).toDomain()
