package com.teacherrental.domain.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.AccountStatus
import com.teacherrental.domain.model.AuditLogEntry
import com.teacherrental.domain.model.NotificationItem
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.PayoutStatus
import com.teacherrental.domain.model.PlatformSettings
import com.teacherrental.domain.model.ReportItem
import com.teacherrental.domain.model.ReportStatus
import com.teacherrental.domain.model.SubjectItem
import com.teacherrental.domain.model.TeacherApplication
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

interface AdminRepository {
    val users: StateFlow<List<User>>
    val applications: StateFlow<List<TeacherApplication>>
    val subjects: StateFlow<List<SubjectItem>>
    val reports: StateFlow<List<ReportItem>>
    val notifications: StateFlow<List<NotificationItem>>
    val settings: StateFlow<PlatformSettings>
    val auditLogs: StateFlow<List<AuditLogEntry>>

    suspend fun approveTeacher(uid: String): AppResult<Unit>
    suspend fun rejectTeacher(uid: String): AppResult<Unit>
    suspend fun suspendTeacher(uid: String): AppResult<Unit>
    suspend fun updateUserStatus(uid: String, status: AccountStatus): AppResult<Unit>
    suspend fun updateUserRole(uid: String, role: UserRole): AppResult<Unit>
    suspend fun updatePaymentStatus(paymentId: String, status: PaymentStatus): AppResult<Unit>
    suspend fun updatePayoutStatus(payoutId: String, status: PayoutStatus): AppResult<Unit>
    suspend fun submitReport(reporterName: String, targetName: String, reason: String, details: String): AppResult<Unit>
    suspend fun updateReportStatus(reportId: String, status: ReportStatus): AppResult<Unit>
    suspend fun addSubject(name: String, category: String): AppResult<Unit>
    suspend fun removeSubject(subjectId: String): AppResult<Unit>
    suspend fun updateSettings(settings: PlatformSettings): AppResult<Unit>
    suspend fun sendAnnouncement(title: String, message: String): AppResult<Unit>
    suspend fun markNotificationRead(notificationId: String): AppResult<Unit>
}
