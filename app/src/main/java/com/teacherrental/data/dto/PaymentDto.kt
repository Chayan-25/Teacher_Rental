package com.teacherrental.data.dto

/**
 * Firestore document DTO for `payments/{paymentId}`.
 */
data class PaymentDto(
    val paymentId: String = "",
    val bookingId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val amount: Double = 0.0,
    val commission: Double = 0.0,
    val teacherNet: Double = 0.0,
    val status: String = "PENDING",
    val createdAt: String = "",
    val gatewayOrderId: String = "",
    val gatewayPaymentId: String = ""
)

/**
 * Firestore document DTO for `payouts/{payoutId}`.
 */
data class PayoutRequestDto(
    val payoutId: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val amount: Double = 0.0,
    val status: String = "REQUESTED",
    val requestedAt: String = ""
)
