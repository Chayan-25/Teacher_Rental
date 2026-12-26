package com.teacherrental.domain.usecase

import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.repository.TeacherRepository

class SearchTeachersUseCase(private val teacherRepository: TeacherRepository) {
    operator fun invoke(
        query: String,
        subject: String? = null,
        classLevel: String? = null,
        location: String? = null,
        maxHourlyRate: Double? = null
    ): List<Teacher> {
        return teacherRepository.searchTeachers(
            query = query,
            subject = subject,
            classLevel = classLevel,
            location = location,
            maxHourlyRate = maxHourlyRate
        )
    }
}
