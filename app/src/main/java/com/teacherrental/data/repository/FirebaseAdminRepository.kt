package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.core.common.ErrorHandler
import com.teacherrental.data.dto.ApplicationDto
import com.teacherrental.data.dto.AuditLogDto
import com.teacherrental.data.dto.NotificationDto
import com.teacherrental.data.dto.PlatformSettingsDto
import com.teacherrental.data.dto.ReportDto
import com.teacherrental.data.dto.SubjectDto
import com.teacherrental.data.dto.UserDto
import com.teacherrental.data.mapper.toDomain
import com.teacherrental.data.mapper.toDto
import com.teacherrental.data.remote.FirestoreDataSource
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.AccountStatus
import com.teacherrental.domain.model.ApplicationStatus
import com.teacherrental.domain.model.AuditLogEntry
import com.teacherrental.domain.model.NotificationItem
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.PayoutStatus
import com.teacherrental.domain.model.PlatformSettings
import com.teacherrental.domain.model.ReportItem
import com.teacherrental.domain.model.ReportStatus
import com.teacherrental.domain.model.SubjectItem
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.TeacherApplication
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import com.teacherrental.domain.repository.AdminRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseAdminRepository(
    private val firestoreDataSource: FirestoreDataSource,
    private val currentUserFlow: StateFlow<User?>
) : AdminRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _users = MutableStateFlow<List<User>>(emptyList())
    override val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _applications = MutableStateFlow<List<TeacherApplication>>(emptyList())
    override val applications: StateFlow<List<TeacherApplication>> = _applications.asStateFlow()

    private val _subjects = MutableStateFlow<List<SubjectItem>>(emptyList())
    override val subjects: StateFlow<List<SubjectItem>> = _subjects.asStateFlow()

    private val _reports = MutableStateFlow<List<ReportItem>>(emptyList())
    override val reports: StateFlow<List<ReportItem>> = _reports.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    override val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _settings = MutableStateFlow(PlatformSettings())
    override val settings: StateFlow<PlatformSettings> = _settings.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
    override val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    init {
        val scopedUser = currentUserFlow.distinctUntilChangedBy { it?.let { u -> "${u.uid}:${u.role.name}" } }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                if (user?.role == UserRole.ADMIN) {
                    firestoreDataSource.observeCollection(FirebaseModule.Collections.USERS, UserDto::class.java)
                } else {
                    flowOf(emptyList())
                }
            }.collect { list -> _users.value = list.map { it.toDomain() } }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                when (user?.role) {
                    UserRole.ADMIN -> firestoreDataSource.observeCollection(
                        FirebaseModule.Collections.TEACHER_APPLICATIONS,
                        ApplicationDto::class.java
                    )
                    UserRole.TEACHER, UserRole.STUDENT -> firestoreDataSource.observeDocument(
                        FirebaseModule.Collections.TEACHER_APPLICATIONS,
                        user.uid,
                        ApplicationDto::class.java
                    ).map { listOfNotNull(it) }
                    null -> flowOf(emptyList())
                }
            }.collect { list -> _applications.value = list.map { it.toDomain() } }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else firestoreDataSource.observeCollection(FirebaseModule.Collections.SUBJECTS, SubjectDto::class.java)
            }.collect { list -> _subjects.value = list.map { it.toDomain() } }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                if (user?.role == UserRole.ADMIN) {
                    firestoreDataSource.observeCollection(FirebaseModule.Collections.REPORTS, ReportDto::class.java)
                } else {
                    flowOf(emptyList())
                }
            }.collect { list -> _reports.value = list.map { it.toDomain() } }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                when {
                    user == null -> flowOf(emptyList())
                    user.role == UserRole.ADMIN -> firestoreDataSource.observeCollection(
                        FirebaseModule.Collections.NOTIFICATIONS,
                        NotificationDto::class.java
                    )
                    else -> firestoreDataSource.observeWhereIn(
                        FirebaseModule.Collections.NOTIFICATIONS,
                        "userId",
                        listOf("all", user.uid),
                        NotificationDto::class.java
                    )
                }
            }.collect { list -> _notifications.value = list.map { it.toDomain() } }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                if (user == null) flowOf(null)
                else firestoreDataSource.observeDocument(
                    FirebaseModule.Collections.SETTINGS,
                    FirebaseModule.Collections.PLATFORM_SETTINGS_DOC,
                    PlatformSettingsDto::class.java
                )
            }.collect { dto -> if (dto != null) _settings.value = dto.toDomain() }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                if (user?.role == UserRole.ADMIN) {
                    firestoreDataSource.observeCollection(FirebaseModule.Collections.AUDIT_LOGS, AuditLogDto::class.java)
                } else {
                    flowOf(emptyList())
                }
            }.collect { list -> _auditLogs.value = list.map { it.toDomain() } }
        }
    }

    private fun nowLabel(): String = SimpleDateFormat("MMM dd, HH:mm", Locale.US).format(Date())

    private suspend fun logAction(action: String, target: String) {
        val id = "log_${System.currentTimeMillis()}"
        val entry = AuditLogEntry(
            id = id,
            action = action,
            actor = FirebaseModule.auth.currentUser?.email ?: "admin",
            target = target,
            timestamp = nowLabel()
        )
        runCatching {
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.AUDIT_LOGS,
                id,
                entry.toDto()
            )
        }
    }

    override suspend fun approveTeacher(uid: String): AppResult<Unit> {
        return try {
            val app = _applications.value.firstOrNull { it.uid == uid }
                ?: firestoreDataSource.getDocument(
                    FirebaseModule.Collections.TEACHER_APPLICATIONS,
                    uid,
                    ApplicationDto::class.java
                )?.toDomain()
                ?: return AppResult.Error("Application not found.")

            firestoreDataSource.updateFields(
                FirebaseModule.Collections.TEACHER_APPLICATIONS,
                uid,
                mapOf("status" to ApplicationStatus.APPROVED.name)
            )
            val teacher = Teacher(
                uid = uid,
                name = app.applicantName,
                bio = app.qualifications,
                subjects = app.subjects,
                classesTaught = app.classesTaught,
                languages = app.languages,
                location = "Remote",
                hourlyRate = app.hourlyRate,
                rating = 5.0,
                reviewCount = 0,
                verified = true,
                isAvailable = true,
                qualifications = app.qualifications
            )
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.TEACHERS,
                uid,
                teacher.toDto(),
                merge = true
            )
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.USERS,
                uid,
                mapOf("role" to UserRole.TEACHER.name)
            )
            logAction("Approved teacher application", app.applicantName)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to approve teacher."), t)
        }
    }

    override suspend fun rejectTeacher(uid: String): AppResult<Unit> {
        return try {
            val name = _applications.value.firstOrNull { it.uid == uid }?.applicantName ?: uid
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.TEACHER_APPLICATIONS,
                uid,
                mapOf("status" to ApplicationStatus.REJECTED.name)
            )
            logAction("Rejected teacher application", name)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to reject application."), t)
        }
    }

    override suspend fun suspendTeacher(uid: String): AppResult<Unit> {
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.TEACHERS,
                uid,
                mapOf("verified" to false, "isAvailable" to false)
            )
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.TEACHER_APPLICATIONS,
                uid,
                mapOf("status" to ApplicationStatus.SUSPENDED.name)
            )
            logAction("Suspended teacher", uid)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to suspend teacher."), t)
        }
    }

    override suspend fun updateUserStatus(uid: String, status: AccountStatus): AppResult<Unit> {
        return try {
            val name = _users.value.firstOrNull { it.uid == uid }?.name ?: uid
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.USERS,
                uid,
                mapOf("status" to status.name)
            )
            logAction("Updated account status to ${status.name}", name)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update user status."), t)
        }
    }

    override suspend fun updateUserRole(uid: String, role: UserRole): AppResult<Unit> {
        return try {
            val name = _users.value.firstOrNull { it.uid == uid }?.name ?: uid
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.USERS,
                uid,
                mapOf("role" to role.name)
            )
            logAction("Updated user role to ${role.name}", name)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update user role."), t)
        }
    }

    override suspend fun updatePaymentStatus(paymentId: String, status: PaymentStatus): AppResult<Unit> {
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.PAYMENTS,
                paymentId,
                mapOf("status" to status.name)
            )
            logAction("Payment marked ${status.name}", paymentId)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update payment status."), t)
        }
    }

    override suspend fun updatePayoutStatus(payoutId: String, status: PayoutStatus): AppResult<Unit> {
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.PAYOUTS,
                payoutId,
                mapOf("status" to status.name)
            )
            logAction("Payout marked ${status.name}", payoutId)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update payout status."), t)
        }
    }

    override suspend fun submitReport(
        reporterName: String,
        targetName: String,
        reason: String,
        details: String
    ): AppResult<Unit> {
        return try {
            val id = "rep_${UUID.randomUUID().toString().take(8)}"
            val item = ReportItem(
                reportId = id,
                reporterName = reporterName,
                targetName = targetName,
                reason = reason,
                details = details,
                status = ReportStatus.OPEN,
                createdAt = nowLabel()
            )
            firestoreDataSource.setDocument(FirebaseModule.Collections.REPORTS, id, item.toDto())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to submit report."), t)
        }
    }

    override suspend fun updateReportStatus(reportId: String, status: ReportStatus): AppResult<Unit> {
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.REPORTS,
                reportId,
                mapOf("status" to status.name)
            )
            logAction("Report updated to ${status.name}", reportId)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update report."), t)
        }
    }

    override suspend fun addSubject(name: String, category: String): AppResult<Unit> {
        if (name.isBlank()) return AppResult.Error("Subject name is required.")
        return try {
            val id = "sub_${UUID.randomUUID().toString().take(8)}"
            val item = SubjectItem(id, name.trim(), category.trim().ifBlank { "General" })
            firestoreDataSource.setDocument(FirebaseModule.Collections.SUBJECTS, id, item.toDto())
            logAction("Added subject", name.trim())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to add subject."), t)
        }
    }

    override suspend fun removeSubject(subjectId: String): AppResult<Unit> {
        return try {
            firestoreDataSource.deleteDocument(FirebaseModule.Collections.SUBJECTS, subjectId)
            logAction("Removed subject", subjectId)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to remove subject."), t)
        }
    }

    override suspend fun updateSettings(settings: PlatformSettings): AppResult<Unit> {
        return try {
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.SETTINGS,
                FirebaseModule.Collections.PLATFORM_SETTINGS_DOC,
                settings.toDto()
            )
            logAction("Updated platform settings", "${settings.brokeragePercent}% brokerage")
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to save platform settings."), t)
        }
    }

    override suspend fun sendAnnouncement(title: String, message: String): AppResult<Unit> {
        if (title.isBlank() || message.isBlank()) {
            return AppResult.Error("Title and message cannot be empty.")
        }
        return try {
            val id = "not_${UUID.randomUUID().toString().take(8)}"
            val item = NotificationItem(id, "all", title.trim(), message.trim(), nowLabel())
            firestoreDataSource.setDocument(FirebaseModule.Collections.NOTIFICATIONS, id, item.toDto())
            logAction("Sent announcement", title.trim())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to send announcement."), t)
        }
    }

    override suspend fun markNotificationRead(notificationId: String): AppResult<Unit> {
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.NOTIFICATIONS,
                notificationId,
                mapOf("isRead" to true)
            )
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to mark notification read."), t)
        }
    }
}
