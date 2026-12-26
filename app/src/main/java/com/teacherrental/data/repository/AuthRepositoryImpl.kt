package com.teacherrental.data.repository

import android.app.Activity
import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import com.teacherrental.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

class AuthRepositoryImpl : AuthRepository {
    override val currentUser: StateFlow<User?> = InMemoryDataStore.currentUser
    override val isFirebaseBacked: Boolean = false

    override suspend fun login(email: String, password: String): AppResult<User> {
        val existing = InMemoryDataStore.users.value.firstOrNull {
            it.email.equals(email, ignoreCase = true)
        }
        val resolved = existing ?: when {
            email.contains("admin", ignoreCase = true) -> InMemoryDataStore.adminUser
            email.contains("teacher", ignoreCase = true) -> InMemoryDataStore.teacherUser
            else -> InMemoryDataStore.studentUser.copy(email = email)
        }
        InMemoryDataStore.currentUser.value = resolved
        return AppResult.Success(resolved)
    }

    override suspend fun loginWithProvider(provider: String): AppResult<User> {
        val user = InMemoryDataStore.studentUser
        InMemoryDataStore.currentUser.value = user
        return AppResult.Success(user)
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): AppResult<User> {
        return loginWithProvider("Google")
    }

    override suspend fun startPhoneOtp(
        activity: Activity,
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (phoneNumber.filter { it.isDigit() }.length < 10) {
            onError("Enter a valid phone number with country code.")
            return
        }
        // Preview mode simulates OTP verification with code "123456".
        onCodeSent("preview_verification_id")
    }

    override suspend fun verifyPhoneOtp(
        verificationId: String,
        code: String,
        name: String
    ): AppResult<User> {
        if (code.trim().length < 6) {
            return AppResult.Error("Enter the 6-digit OTP code (use 123456 in preview mode).")
        }
        val user = InMemoryDataStore.studentUser.copy(
            name = name.ifBlank { InMemoryDataStore.studentUser.name }
        )
        InMemoryDataStore.currentUser.value = user
        return AppResult.Success(user)
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> {
        if (email.isBlank()) return AppResult.Error("Enter your email address.")
        return AppResult.Success(Unit)
    }

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole
    ): AppResult<User> {
        val created = User(
            uid = "usr_${System.currentTimeMillis()}",
            name = name,
            email = email,
            role = role,
            phone = phone
        )
        InMemoryDataStore.users.value = listOf(created) + InMemoryDataStore.users.value
        InMemoryDataStore.currentUser.value = created
        return AppResult.Success(created)
    }

    override suspend fun updateProfile(name: String, phone: String): AppResult<User> {
        val current = InMemoryDataStore.currentUser.value ?: return AppResult.Error("Not signed in.")
        val updated = current.copy(name = name.trim(), phone = phone.trim())
        InMemoryDataStore.currentUser.value = updated
        InMemoryDataStore.users.value = InMemoryDataStore.users.value.map {
            if (it.uid == updated.uid) updated else it
        }
        return AppResult.Success(updated)
    }

    override fun switchDemoRole(role: UserRole) {
        InMemoryDataStore.currentUser.value = when (role) {
            UserRole.STUDENT -> InMemoryDataStore.studentUser
            UserRole.TEACHER -> InMemoryDataStore.teacherUser
            UserRole.ADMIN -> InMemoryDataStore.adminUser
        }
    }

    override fun logout() {
        InMemoryDataStore.currentUser.value = null
    }
}
