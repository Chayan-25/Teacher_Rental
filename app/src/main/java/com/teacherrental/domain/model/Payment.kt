package com.teacherrental.domain.model

enum class PaymentStatus {
    PAID,
    PENDING,
    REFUNDED
}

enum class PayoutStatus {
    REQUESTED,
    PROCESSING,
    PAID
}

data class Payment(
    val paymentId: String,
    val bookingId: String,
    val studentName: String,
    val teacherName: String,
    val amount: Double,
    val commission: Double,
    val teacherNet: Double,
    val status: PaymentStatus,
    val createdAt: String,
    val teacherId: String = "",
    val studentId: String = "",
    val gatewayOrderId: String = "",
    val gatewayPaymentId: String = ""
)

data class PayoutRequest(
    val payoutId: String,
    val teacherId: String,
    val teacherName: String,
    val amount: Double,
    val status: PayoutStatus,
    val requestedAt: String
)
