package com.teacherrental.data.dto

import com.teacherrental.domain.model.ChatMessage

/**
 * Firestore DTO stored at `bookings/{bookingId}/messages/{messageId}`.
 */
data class ChatMessageDto(
    val messageId: String = "",
    val bookingId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = "",
    val text: String = "",
    val timestampMillis: Long = 0L,
    val timeLabel: String = ""
)

fun ChatMessageDto.toDomain(): ChatMessage = ChatMessage(
    messageId = messageId,
    bookingId = bookingId,
    senderId = senderId,
    senderName = senderName,
    senderRole = senderRole,
    text = text,
    timestampMillis = timestampMillis,
    timeLabel = timeLabel
)

fun ChatMessage.toDto(): ChatMessageDto = ChatMessageDto(
    messageId = messageId,
    bookingId = bookingId,
    senderId = senderId,
    senderName = senderName,
    senderRole = senderRole,
    text = text,
    timestampMillis = timestampMillis,
    timeLabel = timeLabel
)
