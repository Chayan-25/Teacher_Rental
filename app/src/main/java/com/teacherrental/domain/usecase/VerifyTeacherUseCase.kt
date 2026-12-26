package com.teacherrental.domain.usecase

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.repository.AdminRepository

class VerifyTeacherUseCase(private val adminRepository: AdminRepository) {
    suspend fun approve(uid: String): AppResult<Unit> = adminRepository.approveTeacher(uid)
    suspend fun reject(uid: String): AppResult<Unit> = adminRepository.rejectTeacher(uid)
    suspend fun suspend(uid: String): AppResult<Unit> = adminRepository.suspendTeacher(uid)
}
