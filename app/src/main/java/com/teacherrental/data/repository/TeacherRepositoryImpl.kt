package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.ApplicationStatus
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.TeacherApplication
import com.teacherrental.domain.repository.TeacherRepository
import kotlinx.coroutines.flow.StateFlow

class TeacherRepositoryImpl : TeacherRepository {
    override val teachers: StateFlow<List<Teacher>> = InMemoryDataStore.teachers
    override val reviews: StateFlow<List<Review>> = InMemoryDataStore.reviews

    override fun searchTeachers(
        query: String,
        subject: String?,
        classLevel: String?,
        location: String?,
        maxHourlyRate: Double?
    ): List<Teacher> {
        val q = query.trim().lowercase()
        return InMemoryDataStore.teachers.value.filter { teacher ->
            val matchesQuery = q.isEmpty() ||
                teacher.name.lowercase().contains(q) ||
                teacher.subjects.any { it.lowercase().contains(q) } ||
                teacher.location.lowercase().contains(q)
            val matchesSubject = subject.isNullOrBlank() || subject == "All" ||
                teacher.subjects.any { it.equals(subject, ignoreCase = true) }
            val matchesClass = classLevel.isNullOrBlank() || classLevel == "All" ||
                teacher.classesTaught.any { it.equals(classLevel, ignoreCase = true) }
            val matchesLocation = location.isNullOrBlank() || location == "All" ||
                teacher.location.equals(location, ignoreCase = true)
            val matchesPrice = maxHourlyRate == null || teacher.hourlyRate <= maxHourlyRate
            matchesQuery && matchesSubject && matchesClass && matchesLocation && matchesPrice
        }
    }

    override fun getTeacherById(uid: String): Teacher? {
        return InMemoryDataStore.teachers.value.firstOrNull { it.uid == uid }
    }

    override fun getReviewsForTeacher(teacherId: String): List<Review> {
        return InMemoryDataStore.reviews.value.filter { it.teacherId == teacherId }
    }

    override suspend fun applyAsTeacher(application: TeacherApplication): AppResult<TeacherApplication> {
        val pendingApp = application.copy(status = ApplicationStatus.PENDING)
        InMemoryDataStore.applications.value = listOf(pendingApp) +
            InMemoryDataStore.applications.value.filterNot { it.uid == pendingApp.uid }
        return AppResult.Success(pendingApp)
    }

    override suspend fun updateTeacherAvailability(
        teacherId: String,
        slots: List<String>,
        holidays: List<String>,
        isAvailable: Boolean
    ): AppResult<Teacher> {
        var updatedTeacher: Teacher? = null
        InMemoryDataStore.teachers.value = InMemoryDataStore.teachers.value.map {
            if (it.uid == teacherId) {
                it.copy(availableSlots = slots, holidays = holidays, isAvailable = isAvailable)
                    .also { t -> updatedTeacher = t }
            } else it
        }
        return updatedTeacher?.let { AppResult.Success(it) }
            ?: AppResult.Error("Teacher profile not found.")
    }

    override suspend fun updateTeacherProfile(
        teacherId: String,
        bio: String,
        subjects: List<String>,
        classesTaught: List<String>,
        languages: List<String>,
        hourlyRate: Double,
        requiresReverification: Boolean,
        location: String?
    ): AppResult<Teacher> {
        var updatedTeacher: Teacher? = null
        val autoApprove = InMemoryDataStore.settings.value.autoApproveVerifiedUpdates
        InMemoryDataStore.teachers.value = InMemoryDataStore.teachers.value.map {
            if (it.uid == teacherId) {
                it.copy(
                    bio = bio,
                    subjects = subjects,
                    classesTaught = classesTaught,
                    languages = languages,
                    hourlyRate = hourlyRate,
                    location = location?.takeIf { loc -> loc.isNotBlank() } ?: it.location,
                    verified = if (requiresReverification && !autoApprove) false else it.verified
                ).also { t -> updatedTeacher = t }
            } else it
        }
        return updatedTeacher?.let { AppResult.Success(it) }
            ?: AppResult.Error("Teacher profile not found.")
    }
}
