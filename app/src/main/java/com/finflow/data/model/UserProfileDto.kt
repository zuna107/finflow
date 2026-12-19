package com.finflow.data.model

import com.finflow.domain.model.UserProfile
import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val uid: String = "",
    val email: String = "",
    val display_name: String = "User",
    val photo_url: String? = null,
    val current_balance: Double = 0.0,
    val currency: String = "IDR"
) {
    fun toDomain() = UserProfile(
        uid = uid,
        email = email,
        displayName = display_name,
        photoUrl = photo_url,
        currentBalance = current_balance,
        currency = currency
    )
}
