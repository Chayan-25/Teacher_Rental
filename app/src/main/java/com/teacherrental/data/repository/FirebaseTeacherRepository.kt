package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.core.common.ErrorHandler
import com.teacherrental.data.dto.PlatformSettingsDto
import com.teacherrental.data.dto.ReviewDto
import com.teacherrental.data.dto.TeacherDto
import com.teacherrental.data.mapper.toDomain
import com.teacherrental.data.mapper.toDto
import com.teacherrental.data.remote.FirestoreDataSource
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.ApplicationStatus
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.TeacherApplication
import com.teacherrental.domain.model.User
import com.teacherrental.domain.repository.TeacherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseTeacherRepository(
    private val firestoreDataSource: FirestoreDataSource,
    private val currentUserFlow: StateFlow<User?>
) : TeacherRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _teachers = MutableStateFlow<List<Teacher>>(emptyList())
    override val teachers: StateFlow<List<Teacher>> = _teachers.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    override val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    init {
        scope.launch {
            currentUserFlow.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else firestoreDataSource.observeCollection(
                    FirebaseModule.Collections.TEACHERS,
                    TeacherDto::class.java
                )
            }.collect { list ->
                _teachers.value = list.map { it.toDomain() }
            }
        }
        scope.launch {
            currentUserFlow.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else firestoreDataSource.observeCollection(
                    FirebaseModule.Collections.REVIEWS,
                    ReviewDto::class.java
                )
            }.collect { list ->
                _reviews.value = list.map { it.toDomain() }
            }
        }
    }

    override fun searchTeachers(
        query: String,
        subject: String?,
        classLevel: String?,
        location: String?,
        maxHourlyRate: Double?
    ): List<Teacher> {
        val q = query.trim().lowercase()
        return _teachers.value.filter { teacher ->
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

    override fun getTeacherById(uid: String): Teacher? = _teachers.value.firstOrNull { it.uid == uid }

    override fun getReviewsForTeacher(teacherId: String): List<Review> =
        _reviews.value.filter { it.teacherId == teacherId }

    override suspend fun applyAsTeacher(application: TeacherApplication): AppResult<TeacherApplication> {
        return try {
            val pending = application.copy(status = ApplicationStatus.PENDING)
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.TEACHER_APPLICATIONS,
                pending.uid,
                pending.toDto()
            )
            AppResult.Success(pending)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to submit teacher application."), t)
        }
    }

    override suspend fun updateTeacherAvailability(
        teacherId: String,
        slots: List<String>,
        holidays: List<String>,
        isAvailable: Boolean
    ): AppResult<Teacher> {
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.TEACHERS,
                teacherId,
                mapOf(
                    "availableSlots" to slots,
                    "holidays" to holidays,
                    "isAvailable" to isAvailable
                )
            )
            val updated = _teachers.value.firstOrNull { it.uid == teacherId }?.copy(
                availableSlots = slots,
                holidays = holidays,
                isAvailable = isAvailable
            ) ?: firestoreDataSource.getDocument(
                FirebaseModule.Collections.TEACHERS,
                teacherId,
                TeacherDto::class.java
            )?.toDomain()
            updated?.let { AppResult.Success(it) } ?: AppResult.Error("Teacher profile not found.")
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update availability."), t)
        }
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
        return try {
            val settings = firestoreDataSource.getDocument(
                FirebaseModule.Collections.SETTINGS,
                FirebaseModule.Collections.PLATFORM_SETTINGS_DOC,
                PlatformSettingsDto::class.java
            )
            val autoApprove = settings?.autoApproveVerifiedUpdates ?: false
            val existing = _teachers.value.firstOrNull { it.uid == teacherId }
                ?: firestoreDataSource.getDocument(
                    FirebaseModule.Collections.TEACHERS,
                    teacherId,
                    TeacherDto::class.java
                )?.toDomain()
                ?: return AppResult.Error("Teacher profile not found.")

            val updated = existing.copy(
                bio = bio,
                subjects = subjects,
                classesTaught = classesTaught,
                languages = languages,
                hourlyRate = hourlyRate,
                location = location?.takeIf { it.isNotBlank() } ?: existing.location,
                verified = if (requiresReverification && !autoApprove) false else existing.verified
            )
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.TEACHERS,
                teacherId,
                updated.toDto(),
                merge = true
            )
            AppResult.Success(updated)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update teacher profile."), t)
        }
    }
}
