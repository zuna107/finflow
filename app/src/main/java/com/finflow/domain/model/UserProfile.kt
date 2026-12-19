package com.finflow.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val currentBalance: Double = 0.0,
    val currency: String = "IDR"
)
