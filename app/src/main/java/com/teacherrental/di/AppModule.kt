package com.teacherrental.di

import com.teacherrental.domain.usecase.ApplyTeacherUseCase
import com.teacherrental.domain.usecase.BookSessionUseCase
import com.teacherrental.domain.usecase.LoginUseCase
import com.teacherrental.domain.usecase.RegisterUseCase
import com.teacherrental.domain.usecase.SearchTeachersUseCase
import com.teacherrental.domain.usecase.VerifyTeacherUseCase

/**
 * Lightweight dependency container so all ViewModels and screens work immediately
 * without requiring external DI plugins or database setup.
 */
object AppModule {
    val authRepository get() = RepositoryModule.authRepository
    val teacherRepository get() = RepositoryModule.teacherRepository
    val bookingRepository get() = RepositoryModule.bookingRepository
    val adminRepository get() = RepositoryModule.adminRepository
    val userRepository get() = RepositoryModule.userRepository
    val paymentRepository get() = RepositoryModule.paymentRepository

    val loginUseCase by lazy { LoginUseCase(authRepository) }
    val registerUseCase by lazy { RegisterUseCase(authRepository) }
    val applyTeacherUseCase by lazy { ApplyTeacherUseCase(teacherRepository) }
    val searchTeachersUseCase by lazy { SearchTeachersUseCase(teacherRepository) }
    val bookSessionUseCase by lazy { BookSessionUseCase(bookingRepository) }
    val verifyTeacherUseCase by lazy { VerifyTeacherUseCase(adminRepository) }
}
