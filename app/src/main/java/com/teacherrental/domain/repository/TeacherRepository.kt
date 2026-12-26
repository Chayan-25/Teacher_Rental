package com.teacherrental.domain.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.TeacherApplication
import kotlinx.coroutines.flow.StateFlow

interface TeacherRepository {
    val teachers: StateFlow<List<Teacher>>
    val reviews: StateFlow<List<Review>>

    fun searchTeachers(
        query: String,
        subject: String? = null,
        classLevel: String? = null,
        location: String? = null,
        maxHourlyRate: Double? = null
    ): List<Teacher>

    fun getTeacherById(uid: String): Teacher?
    fun getReviewsForTeacher(teacherId: String): List<Review>

    suspend fun applyAsTeacher(application: TeacherApplication): AppResult<TeacherApplication>
    suspend fun updateTeacherAvailability(
        teacherId: String,
        slots: List<String>,
        holidays: List<String>,
        isAvailable: Boolean
    ): AppResult<Teacher>

    suspend fun updateTeacherProfile(
        teacherId: String,
        bio: String,
        subjects: List<String>,
        classesTaught: List<String>,
        languages: List<String>,
        hourlyRate: Double,
        requiresReverification: Boolean,
        location: String? = null
    ): AppResult<Teacher>
}
