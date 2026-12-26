package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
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
import com.teacherrental.domain.repository.AdminRepository
import kotlinx.coroutines.flow.StateFlow

class AdminRepositoryImpl : AdminRepository {
    override val users: StateFlow<List<User>> = InMemoryDataStore.users
    override val applications: StateFlow<List<TeacherApplication>> = InMemoryDataStore.applications
    override val subjects: StateFlow<List<SubjectItem>> = InMemoryDataStore.subjects
    override val reports: StateFlow<List<ReportItem>> = InMemoryDataStore.reports
    override val notifications: StateFlow<List<NotificationItem>> = InMemoryDataStore.notifications
    override val settings: StateFlow<PlatformSettings> = InMemoryDataStore.settings
    override val auditLogs: StateFlow<List<AuditLogEntry>> = InMemoryDataStore.auditLogs

    private fun logAction(action: String, target: String) {
        val entry = AuditLogEntry(
            id = "log_${System.currentTimeMillis()}",
            action = action,
            actor = InMemoryDataStore.currentUser.value?.email ?: "admin@teacherrental.com",
            target = target,
            timestamp = "Just now"
        )
        InMemoryDataStore.auditLogs.value = listOf(entry) + InMemoryDataStore.auditLogs.value
    }

    override suspend fun approveTeacher(uid: String): AppResult<Unit> {
        val targetApp = InMemoryDataStore.applications.value.firstOrNull { it.uid == uid }
        InMemoryDataStore.applications.value = InMemoryDataStore.applications.value.map {
            if (it.uid == uid) it.copy(status = ApplicationStatus.APPROVED) else it
        }
        if (targetApp != null && InMemoryDataStore.teachers.value.none { it.uid == uid }) {
            val newTeacher = Teacher(
                uid = uid,
                name = targetApp.applicantName,
                bio = targetApp.qualifications,
                subjects = targetApp.subjects,
                classesTaught = targetApp.classesTaught,
                languages = targetApp.languages,
                location = "Remote",
                hourlyRate = targetApp.hourlyRate,
                rating = 5.0,
                reviewCount = 0,
                verified = true,
                isAvailable = true,
                qualifications = targetApp.qualifications
            )
            InMemoryDataStore.teachers.value = listOf(newTeacher) + InMemoryDataStore.teachers.value
        }
        logAction("Approved teacher application", targetApp?.applicantName ?: uid)
        return AppResult.Success(Unit)
    }

    override suspend fun rejectTeacher(uid: String): AppResult<Unit> {
        val name = InMemoryDataStore.applications.value.firstOrNull { it.uid == uid }?.applicantName ?: uid
        InMemoryDataStore.applications.value = InMemoryDataStore.applications.value.map {
            if (it.uid == uid) it.copy(status = ApplicationStatus.REJECTED) else it
        }
        logAction("Rejected teacher application", name)
        return AppResult.Success(Unit)
    }

    override suspend fun suspendTeacher(uid: String): AppResult<Unit> {
        val name = InMemoryDataStore.teachers.value.firstOrNull { it.uid == uid }?.name ?: uid
        InMemoryDataStore.teachers.value = InMemoryDataStore.teachers.value.map {
            if (it.uid == uid) it.copy(verified = false, isAvailable = false) else it
        }
        logAction("Suspended teacher", name)
        return AppResult.Success(Unit)
    }

    override suspend fun updateUserStatus(uid: String, status: AccountStatus): AppResult<Unit> {
        val name = InMemoryDataStore.users.value.firstOrNull { it.uid == uid }?.name ?: uid
        InMemoryDataStore.users.value = InMemoryDataStore.users.value.map {
            if (it.uid == uid) it.copy(status = status) else it
        }
        logAction("Updated account status to ${status.name}", name)
        return AppResult.Success(Unit)
    }

    override suspend fun updateUserRole(uid: String, role: com.teacherrental.domain.model.UserRole): AppResult<Unit> {
        val name = InMemoryDataStore.users.value.firstOrNull { it.uid == uid }?.name ?: uid
        InMemoryDataStore.users.value = InMemoryDataStore.users.value.map {
            if (it.uid == uid) it.copy(role = role) else it
        }
        logAction("Updated user role to ${role.name}", name)
        return AppResult.Success(Unit)
    }

    override suspend fun updatePaymentStatus(paymentId: String, status: PaymentStatus): AppResult<Unit> {
        InMemoryDataStore.payments.value = InMemoryDataStore.payments.value.map {
            if (it.paymentId == paymentId) it.copy(status = status) else it
        }
        logAction("Payment marked ${status.name}", paymentId)
        return AppResult.Success(Unit)
    }

    override suspend fun updatePayoutStatus(payoutId: String, status: PayoutStatus): AppResult<Unit> {
        InMemoryDataStore.payoutRequests.value = InMemoryDataStore.payoutRequests.value.map {
            if (it.payoutId == payoutId) it.copy(status = status) else it
        }
        logAction("Payout marked ${status.name}", payoutId)
        return AppResult.Success(Unit)
    }

    override suspend fun submitReport(
        reporterName: String,
        targetName: String,
        reason: String,
        details: String
    ): AppResult<Unit> {
        val item = ReportItem(
            reportId = "rep_${(100..999).random()}",
            reporterName = reporterName,
            targetName = targetName,
            reason = reason,
            details = details,
            status = ReportStatus.OPEN,
            createdAt = "Just now"
        )
        InMemoryDataStore.reports.value = listOf(item) + InMemoryDataStore.reports.value
        return AppResult.Success(Unit)
    }

    override suspend fun updateReportStatus(reportId: String, status: ReportStatus): AppResult<Unit> {
        InMemoryDataStore.reports.value = InMemoryDataStore.reports.value.map {
            if (it.reportId == reportId) it.copy(status = status) else it
        }
        logAction("Report updated to ${status.name}", reportId)
        return AppResult.Success(Unit)
    }

    override suspend fun addSubject(name: String, category: String): AppResult<Unit> {
        if (name.isBlank()) return AppResult.Error("Subject name is required.")
        val item = SubjectItem("sub_${System.currentTimeMillis()}", name.trim(), category.trim().ifBlank { "General" })
        InMemoryDataStore.subjects.value = InMemoryDataStore.subjects.value + item
        logAction("Added subject", name.trim())
        return AppResult.Success(Unit)
    }

    override suspend fun removeSubject(subjectId: String): AppResult<Unit> {
        InMemoryDataStore.subjects.value = InMemoryDataStore.subjects.value.filterNot { it.subjectId == subjectId }
        logAction("Removed subject", subjectId)
        return AppResult.Success(Unit)
    }

    override suspend fun updateSettings(settings: PlatformSettings): AppResult<Unit> {
        InMemoryDataStore.settings.value = settings
        logAction("Updated platform settings", "${settings.brokeragePercent}% brokerage")
        return AppResult.Success(Unit)
    }

    override suspend fun sendAnnouncement(title: String, message: String): AppResult<Unit> {
        if (title.isBlank() || message.isBlank()) {
            return AppResult.Error("Title and message cannot be empty.")
        }
        val item = NotificationItem(
            notificationId = "not_${System.currentTimeMillis()}",
            userId = "all",
            title = title.trim(),
            message = message.trim(),
            timeAgo = "Just now"
        )
        InMemoryDataStore.notifications.value = listOf(item) + InMemoryDataStore.notifications.value
        logAction("Sent announcement", title.trim())
        return AppResult.Success(Unit)
    }

    override suspend fun markNotificationRead(notificationId: String): AppResult<Unit> {
        InMemoryDataStore.notifications.value = InMemoryDataStore.notifications.value.map {
            if (it.notificationId == notificationId) it.copy(isRead = true) else it
        }
        return AppResult.Success(Unit)
    }
}
