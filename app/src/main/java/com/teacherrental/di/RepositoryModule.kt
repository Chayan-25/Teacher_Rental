package com.teacherrental.di

import com.teacherrental.data.remote.FirebaseAuthDataSource
import com.teacherrental.data.remote.FirestoreDataSource
import com.teacherrental.data.repository.AdminRepositoryImpl
import com.teacherrental.data.repository.AuthRepositoryImpl
import com.teacherrental.data.repository.BookingRepositoryImpl
import com.teacherrental.data.repository.FirebaseAdminRepository
import com.teacherrental.data.repository.FirebaseAuthRepository
import com.teacherrental.data.repository.FirebaseBookingRepository
import com.teacherrental.data.repository.FirebaseTeacherRepository
import com.teacherrental.data.repository.PaymentRepositoryImpl
import com.teacherrental.data.repository.TeacherRepositoryImpl
import com.teacherrental.data.repository.UserRepositoryImpl
import com.teacherrental.domain.repository.AdminRepository
import com.teacherrental.domain.repository.AuthRepository
import com.teacherrental.domain.repository.BookingRepository
import com.teacherrental.domain.repository.TeacherRepository

/**
 * Selects real Firebase repositories when Firebase is configured via google-services.json,
 * or falls back cleanly to in-memory preview repositories when running without credentials.
 */
object RepositoryModule {
    private val firestoreDataSource by lazy { FirestoreDataSource(FirebaseModule.firestore) }
    private val authDataSource by lazy { FirebaseAuthDataSource(FirebaseModule.auth) }

    val authRepository: AuthRepository by lazy {
        if (FirebaseModule.isConfigured.value) {
            FirebaseAuthRepository(authDataSource, firestoreDataSource)
        } else {
            AuthRepositoryImpl()
        }
    }

    val teacherRepository: TeacherRepository by lazy {
        if (FirebaseModule.isConfigured.value) {
            FirebaseTeacherRepository(firestoreDataSource, authRepository.currentUser)
        } else {
            TeacherRepositoryImpl()
        }
    }

    val bookingRepository: BookingRepository by lazy {
        if (FirebaseModule.isConfigured.value) {
            FirebaseBookingRepository(firestoreDataSource, authRepository.currentUser)
        } else {
            BookingRepositoryImpl()
        }
    }

    val adminRepository: AdminRepository by lazy {
        if (FirebaseModule.isConfigured.value) {
            FirebaseAdminRepository(firestoreDataSource, authRepository.currentUser)
        } else {
            AdminRepositoryImpl()
        }
    }

    val userRepository: UserRepositoryImpl by lazy {
        UserRepositoryImpl(if (FirebaseModule.isConfigured.value) firestoreDataSource else null)
    }

    val paymentRepository: PaymentRepositoryImpl by lazy {
        PaymentRepositoryImpl(if (FirebaseModule.isConfigured.value) firestoreDataSource else null)
    }
}
