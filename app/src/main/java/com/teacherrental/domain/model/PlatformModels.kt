package com.teacherrental.domain.model

data class SubjectItem(
    val subjectId: String,
    val name: String,
    val category: String
)

data class NotificationItem(
    val notificationId: String,
    val userId: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isRead: Boolean = false
)

enum class ReportStatus {
    OPEN,
    INVESTIGATING,
    RESOLVED
}

data class ReportItem(
    val reportId: String,
    val reporterName: String,
    val targetName: String,
    val reason: String,
    val details: String,
    val status: ReportStatus,
    val createdAt: String
)

data class PlatformSettings(
    val brokeragePercent: Double = 15.0,
    val cancellationPolicyHours: Int = 12,
    val autoApproveVerifiedUpdates: Boolean = false
)

data class AuditLogEntry(
    val id: String,
    val action: String,
    val actor: String,
    val target: String,
    val timestamp: String
)
