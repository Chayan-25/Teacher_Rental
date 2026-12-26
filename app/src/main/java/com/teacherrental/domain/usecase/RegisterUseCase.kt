package com.teacherrental.domain.usecase

import com.teacherrental.core.common.AppResult
import com.teacherrental.core.utils.ValidationUtils
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import com.teacherrental.domain.repository.AuthRepository

class RegisterUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(
        name: String,
        email: String,
        phone: String,
        password: String,
        role: UserRole
    ): AppResult<User> {
        if (name.trim().length < 2) return AppResult.Error("Please enter your full name.")
        if (!ValidationUtils.isValidEmail(email)) return AppResult.Error("Please enter a valid email address.")
        if (phone.isNotBlank() && !ValidationUtils.isValidPhone(phone)) {
            return AppResult.Error("Please enter a valid phone number.")
        }
        if (!ValidationUtils.isValidPassword(password)) {
            return AppResult.Error("Password must be at least 6 characters.")
        }
        return authRepository.register(name.trim(), email.trim(), phone.trim(), password, role)
    }
}
