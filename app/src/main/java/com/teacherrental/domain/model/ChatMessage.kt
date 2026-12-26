package com.teacherrental.domain.model

data class ChatMessage(
    val messageId: String,
    val bookingId: String,
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val text: String,
    val timestampMillis: Long,
    val timeLabel: String
)
