package com.finflow.ui.screens.auth

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finflow.di.RepositoryModule
import com.finflow.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AuthUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val primaryCurrency: String = "IDR - Indonesian Rupiah (Rp)",
    val isPasswordVisible: Boolean = false,
    val showForgotPasswordSheet: Boolean = false,
    val resetEmail: String = "",
    val resetSuccessMessage: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository = RepositoryModule.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: StateFlow<Boolean> = authRepository.isLoggedIn

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onCurrencyChange(value: String) {
        _uiState.update { it.copy(primaryCurrency = value) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun openForgotPassword() {
        _uiState.update {
            it.copy(
                showForgotPasswordSheet = true,
                resetEmail = it.email,
                resetSuccessMessage = null,
                errorMessage = null
            )
        }
    }

    fun closeForgotPassword() {
        _uiState.update { it.copy(showForgotPasswordSheet = false, resetSuccessMessage = null) }
    }

    fun onResetEmailChange(value: String) {
        _uiState.update { it.copy(resetEmail = value, resetSuccessMessage = null) }
    }

    fun submitPasswordReset() {
        viewModelScope.launch {
            val result = authRepository.sendPasswordReset(_uiState.value.resetEmail)
            result.onSuccess {
                _uiState.update {
                    it.copy(resetSuccessMessage = "Tautan pemulihan sandi telah dikirim ke ${it.resetEmail}")
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun signIn(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value
            authRepository.signInWithEmail(state.email, state.password)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun register(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value
            authRepository.registerWithEmail(
                fullName = state.fullName,
                email = state.email,
                password = state.password,
                currency = state.primaryCurrency
            ).onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun onGoogleSignInSuccess(
        displayName: String,
        email: String,
        photoUrl: String?,
        idToken: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.signInWithGoogle(displayName, email, photoUrl, idToken)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun onGoogleSignInFailure(errorMessage: String) {
        _uiState.update { it.copy(errorMessage = errorMessage, isLoading = false) }
    }

    fun signOut() {
        authRepository.signOut()
    }
}
