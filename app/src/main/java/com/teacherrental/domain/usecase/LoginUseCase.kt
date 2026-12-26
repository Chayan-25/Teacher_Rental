package com.teacherrental.domain.usecase

import com.teacherrental.core.common.AppResult
import com.teacherrental.core.utils.ValidationUtils
import com.teacherrental.domain.model.User
import com.teacherrental.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AppResult<User> {
        if (!ValidationUtils.isValidEmail(email)) {
            return AppResult.Error("Please enter a valid email address.")
        }
        if (!ValidationUtils.isValidPassword(password)) {
            return AppResult.Error("Password must be at least 6 characters.")
        }
        return authRepository.login(email.trim(), password)
    }
}
