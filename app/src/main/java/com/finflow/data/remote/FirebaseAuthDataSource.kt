package com.finflow.data.remote

import com.finflow.domain.model.UserProfile
import com.finflow.utils.awaitResult
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FirebaseAuthDataSource(
    private val firestoreDataSource: FirestoreDataSource
) {
    private val firebaseAuth: FirebaseAuth?
        get() = runCatching { FirebaseAuth.getInstance() }.getOrNull()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    val currentUser: StateFlow<UserProfile?> = firestoreDataSource.userProfile

    @Volatile
    private var initialized = false

    fun initialize() {
        if (initialized) return
        initialized = true
        val auth = firebaseAuth ?: return
        val existingUser = auth.currentUser
        if (existingUser != null) {
            _isLoggedIn.value = true
            firestoreDataSource.bindUserSession(existingUser.uid, existingUser.toFallbackProfile())
        }
        auth.addAuthStateListener { instance ->
            val user = instance.currentUser
            if (user != null) {
                _isLoggedIn.value = true
                firestoreDataSource.bindUserSession(user.uid, user.toFallbackProfile())
            } else {
                _isLoggedIn.value = false
                firestoreDataSource.clearSession()
            }
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Format email tidak valid"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password minimal 6 karakter"))
        }
        val auth = firebaseAuth
            ?: return Result.failure(IllegalStateException("Firebase Auth belum siap"))
        return runCatching {
            val result = auth.signInWithEmailAndPassword(cleanEmail, password).awaitResult()
            val user = result.user ?: error("Akun tidak ditemukan setelah login")
            val profile = user.toFallbackProfile()
            _isLoggedIn.value = true
            firestoreDataSource.bindUserSession(user.uid, profile)
            firestoreDataSource.userProfile.value ?: profile
        }.recoverCatching { throw mapAuthException(it) }
    }

    suspend fun registerWithEmail(
        fullName: String,
        email: String,
        password: String,
        currency: String
    ): Result<UserProfile> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama lengkap wajib diisi"))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Format email tidak valid"))
        }
        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Password minimal 8 karakter"))
        }
        val auth = firebaseAuth
            ?: return Result.failure(IllegalStateException("Firebase Auth belum siap"))
        return runCatching {
            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).awaitResult()
            val user = result.user ?: error("Gagal membuat akun")
            val updateReq = UserProfileChangeRequest.Builder()
                .setDisplayName(cleanName)
                .build()
            runCatching { user.updateProfile(updateReq).awaitResult() }
            val profile = UserProfile(
                uid = user.uid,
                email = cleanEmail,
                displayName = cleanName,
                photoUrl = user.photoUrl?.toString(),
                currentBalance = 0.0,
                currency = currency.substringBefore(" ").ifBlank { "IDR" }
            )
            _isLoggedIn.value = true
            firestoreDataSource.bindUserSession(user.uid, profile)
            profile
        }.recoverCatching { throw mapAuthException(it) }
    }

    suspend fun signInWithGoogle(
        displayName: String = "",
        email: String = "",
        photoUrl: String? = null,
        idToken: String? = null
    ): Result<UserProfile> {
        if (idToken.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Token Google Sign-In tidak ditemukan. Periksa SHA-1 & konfigurasi Google Auth di Firebase Console."))
        }
        val auth = firebaseAuth
            ?: return Result.failure(IllegalStateException("Firebase Auth belum siap"))
        return runCatching {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).awaitResult()
            val user = result.user ?: error("Gagal memverifikasi akun Google")
            val profile = UserProfile(
                uid = user.uid,
                email = (user.email ?: email).trim(),
                displayName = (user.displayName ?: displayName).trim().ifEmpty { "Google User" },
                photoUrl = user.photoUrl?.toString() ?: photoUrl,
                currentBalance = 0.0,
                currency = "IDR"
            )
            _isLoggedIn.value = true
            firestoreDataSource.bindUserSession(user.uid, profile)
            firestoreDataSource.userProfile.value ?: profile
        }.recoverCatching { throw mapAuthException(it) }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Masukkan email terdaftar yang valid"))
        }
        val auth = firebaseAuth
            ?: return Result.failure(IllegalStateException("Firebase Auth belum siap"))
        return runCatching {
            auth.sendPasswordResetEmail(cleanEmail).awaitResult()
            Unit
        }.recoverCatching { throw mapAuthException(it) }
    }

    fun signOut() {
        firebaseAuth?.signOut()
        _isLoggedIn.value = false
        firestoreDataSource.clearSession()
    }

    private fun FirebaseUser.toFallbackProfile(): UserProfile {
        val rawEmail = email.orEmpty()
        val fallbackName = rawEmail.substringBefore("@")
            .replace(".", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
            .ifBlank { "User" }
        return UserProfile(
            uid = uid,
            email = rawEmail,
            displayName = displayName?.takeIf { it.isNotBlank() } ?: fallbackName,
            photoUrl = photoUrl?.toString(),
            currentBalance = 0.0,
            currency = "IDR"
        )
    }

    private fun mapAuthException(err: Throwable): Throwable = when (err) {
        is FirebaseAuthInvalidUserException ->
            IllegalArgumentException("Akun tidak ditemukan atau telah dinonaktifkan")
        is FirebaseAuthInvalidCredentialsException ->
            IllegalArgumentException("Email atau password salah")
        is FirebaseAuthUserCollisionException ->
            IllegalArgumentException("Email sudah terdaftar. Silakan masuk dengan akun tersebut")
        is FirebaseNetworkException ->
            IllegalStateException("Tidak ada koneksi internet. Periksa jaringan Anda")
        else -> IllegalStateException(err.localizedMessage ?: "Autentikasi gagal")
    }
}
