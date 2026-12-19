package com.finflow.domain.repository

import com.finflow.domain.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<UserProfile?>
    val isLoggedIn: StateFlow<Boolean>

    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile>
    suspend fun registerWithEmail(fullName: String, email: String, password: String, currency: String): Result<UserProfile>
    suspend fun signInWithGoogle(
        displayName: String = "",
        email: String = "",
        photoUrl: String? = null,
        idToken: String? = null
    ): Result<UserProfile>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    fun signOut()
}
