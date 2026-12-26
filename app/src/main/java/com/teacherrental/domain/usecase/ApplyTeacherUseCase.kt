package com.teacherrental.domain.usecase

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.TeacherApplication
import com.teacherrental.domain.repository.TeacherRepository

class ApplyTeacherUseCase(private val teacherRepository: TeacherRepository) {
    suspend operator fun invoke(application: TeacherApplication): AppResult<TeacherApplication> {
        if (application.qualifications.isBlank()) {
            return AppResult.Error("Please enter your academic qualifications.")
        }
        if (application.subjects.isEmpty()) {
            return AppResult.Error("Select at least one subject to teach.")
        }
        if (application.hourlyRate <= 0.0) {
            return AppResult.Error("Set a valid hourly rate.")
        }
        return teacherRepository.applyAsTeacher(application)
    }
}
