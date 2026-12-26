package com.teacherrental.domain.repository

import android.app.Activity
import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<User?>
    val isFirebaseBacked: Boolean get() = false

    suspend fun login(email: String, password: String): AppResult<User>
    suspend fun loginWithProvider(provider: String): AppResult<User>
    suspend fun signInWithGoogleIdToken(idToken: String): AppResult<User>
    suspend fun startPhoneOtp(
        activity: Activity,
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onError: (String) -> Unit
    )
    suspend fun verifyPhoneOtp(verificationId: String, code: String, name: String = ""): AppResult<User>
    suspend fun sendPasswordReset(email: String): AppResult<Unit>
    suspend fun register(name: String, email: String, phone: String, password: String, role: UserRole): AppResult<User>
    suspend fun updateProfile(name: String, phone: String): AppResult<User>
    fun switchDemoRole(role: UserRole)
    fun logout()
}
