package com.finflow.data.repository

import com.finflow.data.remote.FirebaseAuthDataSource
import com.finflow.domain.model.UserProfile
import com.finflow.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val authDataSource: FirebaseAuthDataSource
) : AuthRepository {

    override val currentUser: StateFlow<UserProfile?> = authDataSource.currentUser
    override val isLoggedIn: StateFlow<Boolean> = authDataSource.isLoggedIn

    override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> =
        withContext(Dispatchers.IO) {
            authDataSource.signInWithEmail(email, password)
        }

    override suspend fun registerWithEmail(
        fullName: String,
        email: String,
        password: String,
        currency: String
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        authDataSource.registerWithEmail(fullName, email, password, currency)
    }

    override suspend fun signInWithGoogle(
        displayName: String,
        email: String,
        photoUrl: String?,
        idToken: String?
    ): Result<UserProfile> = withContext(Dispatchers.IO) {
        authDataSource.signInWithGoogle(displayName, email, photoUrl, idToken)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            authDataSource.sendPasswordReset(email)
        }

    override fun signOut() {
        authDataSource.signOut()
    }
}
