package com.teacherrental.feature.auth.presentation

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teacherrental.core.common.AppResult
import com.teacherrental.di.AppModule
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val selectedRole: UserRole = UserRole.STUDENT,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val phoneVerificationId: String? = null,
    val isFirebaseConnected: Boolean = FirebaseModule.isConfigured.value
)

class AuthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onNameChanged(value: String) = _uiState.update { it.copy(name = value, errorMessage = null, infoMessage = null) }
    fun onEmailChanged(value: String) = _uiState.update { it.copy(email = value, errorMessage = null, infoMessage = null) }
    fun onPhoneChanged(value: String) = _uiState.update { it.copy(phone = value, errorMessage = null, infoMessage = null) }
    fun onPasswordChanged(value: String) = _uiState.update { it.copy(password = value, errorMessage = null, infoMessage = null) }
    fun onConfirmPasswordChanged(value: String) = _uiState.update { it.copy(confirmPassword = value, errorMessage = null, infoMessage = null) }
    fun onRoleSelected(role: UserRole) = _uiState.update { it.copy(selectedRole = role) }
    fun clearMessages() = _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    fun clearPhoneVerification() = _uiState.update { it.copy(phoneVerificationId = null) }

    fun login() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = AppModule.loginUseCase(state.email, state.password)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun loginWithGoogleIdToken(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = AppModule.authRepository.signInWithGoogleIdToken(idToken)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun loginWithProvider(provider: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = AppModule.authRepository.loginWithProvider(provider)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun startPhoneOtp(activity: Activity, phoneNumber: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            AppModule.authRepository.startPhoneOtp(
                activity = activity,
                phoneNumber = phoneNumber.trim(),
                onCodeSent = { verificationId ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            phoneVerificationId = verificationId,
                            infoMessage = if (AppModule.authRepository.isFirebaseBacked) {
                                "Verification code sent to $phoneNumber"
                            } else {
                                "Preview mode: enter any 6-digit OTP (e.g. 123456)."
                            }
                        )
                    }
                },
                onError = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err) }
                }
            )
        }
    }

    fun verifyPhoneOtp(code: String) {
        val verificationId = _uiState.value.phoneVerificationId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = AppModule.authRepository.verifyPhoneOtp(verificationId, code)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false, phoneVerificationId = null) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = AppModule.authRepository.sendPasswordReset(email)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, infoMessage = "Password reset link sent to $email.")
                }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun register() {
        val state = _uiState.value
        if (state.confirmPassword.isNotEmpty() && state.password != state.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            when (val res = AppModule.registerUseCase(
                name = state.name,
                email = state.email,
                phone = state.phone,
                password = state.password,
                role = state.selectedRole
            )) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false) }
                is AppResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message, isLoading = false) }
    }

    fun enterDemoMode(role: UserRole) {
        AppModule.authRepository.switchDemoRole(role)
    }
}
