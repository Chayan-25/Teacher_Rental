package com.teacherrental.data.dto

data class SubjectDto(
    val subjectId: String = "",
    val name: String = "",
    val category: String = "General"
)

data class NotificationDto(
    val notificationId: String = "",
    val userId: String = "all",
    val title: String = "",
    val message: String = "",
    val timeAgo: String = "",
    val isRead: Boolean = false
)

data class ReportDto(
    val reportId: String = "",
    val reporterName: String = "",
    val targetName: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val createdAt: String = ""
)

data class PlatformSettingsDto(
    val brokeragePercent: Double = 15.0,
    val cancellationPolicyHours: Int = 12,
    val autoApproveVerifiedUpdates: Boolean = false
)

data class AuditLogDto(
    val id: String = "",
    val action: String = "",
    val actor: String = "",
    val target: String = "",
    val timestamp: String = ""
)
