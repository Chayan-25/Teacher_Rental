package com.teacherrental.data.mapper

import com.teacherrental.data.dto.AuditLogDto
import com.teacherrental.data.dto.NotificationDto
import com.teacherrental.data.dto.PlatformSettingsDto
import com.teacherrental.data.dto.ReportDto
import com.teacherrental.data.dto.SubjectDto
import com.teacherrental.data.dto.UserDto
import com.teacherrental.domain.model.AccountStatus
import com.teacherrental.domain.model.AuditLogEntry
import com.teacherrental.domain.model.NotificationItem
import com.teacherrental.domain.model.PlatformSettings
import com.teacherrental.domain.model.ReportItem
import com.teacherrental.domain.model.ReportStatus
import com.teacherrental.domain.model.SubjectItem
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole

fun UserDto.toDomain(): User = User(
    uid = uid,
    name = name,
    email = email,
    role = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.STUDENT),
    phone = phone,
    status = runCatching { AccountStatus.valueOf(status) }.getOrDefault(AccountStatus.ACTIVE),
    createdAt = createdAt.ifBlank { "Recently" }
)

fun User.toDto(fcmToken: String = ""): UserDto = UserDto(
    uid = uid,
    name = name,
    email = email,
    role = role.name,
    phone = phone,
    status = status.name,
    createdAt = createdAt,
    fcmToken = fcmToken
)

fun SubjectDto.toDomain(): SubjectItem = SubjectItem(
    subjectId = subjectId,
    name = name,
    category = category
)

fun SubjectItem.toDto(): SubjectDto = SubjectDto(
    subjectId = subjectId,
    name = name,
    category = category
)

fun NotificationDto.toDomain(): NotificationItem = NotificationItem(
    notificationId = notificationId,
    userId = userId,
    title = title,
    message = message,
    timeAgo = timeAgo,
    isRead = isRead
)

fun NotificationItem.toDto(): NotificationDto = NotificationDto(
    notificationId = notificationId,
    userId = userId,
    title = title,
    message = message,
    timeAgo = timeAgo,
    isRead = isRead
)

fun ReportDto.toDomain(): ReportItem = ReportItem(
    reportId = reportId,
    reporterName = reporterName,
    targetName = targetName,
    reason = reason,
    details = details,
    status = runCatching { ReportStatus.valueOf(status) }.getOrDefault(ReportStatus.OPEN),
    createdAt = createdAt
)

fun ReportItem.toDto(): ReportDto = ReportDto(
    reportId = reportId,
    reporterName = reporterName,
    targetName = targetName,
    reason = reason,
    details = details,
    status = status.name,
    createdAt = createdAt
)

fun PlatformSettingsDto.toDomain(): PlatformSettings = PlatformSettings(
    brokeragePercent = brokeragePercent,
    cancellationPolicyHours = cancellationPolicyHours,
    autoApproveVerifiedUpdates = autoApproveVerifiedUpdates
)

fun PlatformSettings.toDto(): PlatformSettingsDto = PlatformSettingsDto(
    brokeragePercent = brokeragePercent,
    cancellationPolicyHours = cancellationPolicyHours,
    autoApproveVerifiedUpdates = autoApproveVerifiedUpdates
)

fun AuditLogDto.toDomain(): AuditLogEntry = AuditLogEntry(
    id = id,
    action = action,
    actor = actor,
    target = target,
    timestamp = timestamp
)

fun AuditLogEntry.toDto(): AuditLogDto = AuditLogDto(
    id = id,
    action = action,
    actor = actor,
    target = target,
    timestamp = timestamp
)
