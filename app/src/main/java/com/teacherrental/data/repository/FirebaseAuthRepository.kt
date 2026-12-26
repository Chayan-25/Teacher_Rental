package com.teacherrental.data.repository

import android.app.Activity
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.messaging.FirebaseMessaging
import com.teacherrental.core.common.AppResult
import com.teacherrental.core.common.ErrorHandler
import com.teacherrental.data.dto.UserDto
import com.teacherrental.data.mapper.toDomain
import com.teacherrental.data.mapper.toDto
import com.teacherrental.data.remote.FirebaseAuthDataSource
import com.teacherrental.data.remote.FirestoreDataSource
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.AccountStatus
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import com.teacherrental.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirebaseAuthRepository(
    private val authDataSource: FirebaseAuthDataSource,
    private val firestoreDataSource: FirestoreDataSource
) : AuthRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    override val isFirebaseBacked: Boolean = true

    init {
        authDataSource.currentFirebaseUser?.let { fbUser ->
            scope.launch {
                runCatching { loadAndCacheUser(fbUser) }
            }
        }
    }

    private fun formattedDate(): String =
        SimpleDateFormat("MMM yyyy", Locale.US).format(Date())

    private suspend fun loadAndCacheUser(
        fbUser: FirebaseUser,
        fallbackRole: UserRole = UserRole.STUDENT,
        fallbackName: String = "",
        fallbackPhone: String = ""
    ): User {
        val isAdminClaim = authDataSource.isAdminClaimPresent(fbUser)
        val existingDto = firestoreDataSource.getDocument(
            FirebaseModule.Collections.USERS,
            fbUser.uid,
            UserDto::class.java
        )

        val resolvedRole = when {
            isAdminClaim -> UserRole.ADMIN
            existingDto != null -> runCatching { UserRole.valueOf(existingDto.role) }.getOrDefault(fallbackRole)
            else -> fallbackRole
        }

        val fcmToken = runCatching { FirebaseMessaging.getInstance().token.await() }.getOrDefault("")

        val user = if (existingDto != null) {
            existingDto.toDomain().copy(role = resolvedRole)
        } else {
            User(
                uid = fbUser.uid,
                name = fallbackName.ifBlank { fbUser.displayName ?: fbUser.email?.substringBefore("@") ?: "User" },
                email = fbUser.email.orEmpty(),
                role = resolvedRole,
                phone = fallbackPhone.ifBlank { fbUser.phoneNumber.orEmpty() },
                status = AccountStatus.ACTIVE,
                createdAt = formattedDate()
            )
        }

        // Keep profile and FCM token synced in Firestore
        firestoreDataSource.setDocument(
            FirebaseModule.Collections.USERS,
            user.uid,
            user.toDto(fcmToken = fcmToken),
            merge = true
        )

        _currentUser.value = user
        return user
    }

    override suspend fun login(email: String, password: String): AppResult<User> {
        return try {
            val fbUser = authDataSource.signInWithEmail(email, password)
            val user = loadAndCacheUser(fbUser)
            if (user.status == AccountStatus.SUSPENDED) {
                authDataSource.signOut()
                _currentUser.value = null
                return AppResult.Error("Your account has been suspended. Please contact support.")
            }
            AppResult.Success(user)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Sign in failed. Check your email and password."), t)
        }
    }

    override suspend fun loginWithProvider(provider: String): AppResult<User> {
        return AppResult.Error("Use the $provider sign-in flow to authenticate with Firebase.")
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): AppResult<User> {
        return try {
            val fbUser = authDataSource.signInWithGoogleIdToken(idToken)
            val user = loadAndCacheUser(fbUser)
            if (user.status == AccountStatus.SUSPENDED) {
                authDataSource.signOut()
                _currentUser.value = null
                return AppResult.Error("Your account has been suspended. Please contact support.")
            }
            AppResult.Success(user)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Google sign-in failed."), t)
        }
    }

    override suspend fun startPhoneOtp(
        activity: Activity,
        phoneNumber: String,
        onCodeSent: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        authDataSource.startPhoneVerification(
            activity = activity,
            phoneNumber = phoneNumber,
            onCodeSent = onCodeSent,
            onVerificationCompleted = { credential ->
                scope.launch {
                    runCatching {
                        val fbUser = authDataSource.signInWithCredential(credential)
                        loadAndCacheUser(fbUser, fallbackPhone = phoneNumber)
                    }.onFailure { onError(ErrorHandler.toMessage(it)) }
                }
            },
            onVerificationFailed = onError
        )
    }

    override suspend fun verifyPhoneOtp(
        verificationId: String,
        code: String,
        name: String
    ): AppResult<User> {
        return try {
            val fbUser = authDataSource.signInWithPhoneCredential(verificationId, code)
            val user = loadAndCacheUser(fbUser, fallbackName = name)
            AppResult.Success(user)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Invalid verification code."), t)
        }
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> {
        return try {
            authDataSource.sendPasswordResetEmail(email.trim())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Could not send password reset email."), t)
        }
    }

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole
    ): AppResult<User> {
        return try {
            // Self-registration cannot grant ADMIN; admin privileges require custom claims.
            val safeRole = if (role == UserRole.ADMIN) UserRole.STUDENT else role
            val fbUser = authDataSource.registerWithEmail(email, password)
            val user = loadAndCacheUser(
                fbUser = fbUser,
                fallbackRole = safeRole,
                fallbackName = name,
                fallbackPhone = phone
            )
            AppResult.Success(user)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Registration failed."), t)
        }
    }

    override suspend fun updateProfile(name: String, phone: String): AppResult<User> {
        val current = _currentUser.value ?: return AppResult.Error("Not signed in.")
        val updated = current.copy(name = name.trim(), phone = phone.trim())
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.USERS,
                updated.uid,
                mapOf("name" to updated.name, "phone" to updated.phone)
            )
            _currentUser.value = updated
            AppResult.Success(updated)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update profile."), t)
        }
    }

    override fun switchDemoRole(role: UserRole) {
        // Role switching is disabled when backed by real Firebase Authentication + Custom Claims.
    }

    override fun logout() {
        authDataSource.signOut()
        _currentUser.value = null
    }
}
