package com.teacherrental.domain.model

enum class BookingStatus {
    PENDING,
    CONFIRMED,
    COMPLETED,
    CANCELLED,
    REJECTED,
    DISPUTED
}

data class Booking(
    val bookingId: String,
    val studentId: String,
    val studentName: String,
    val teacherId: String,
    val teacherName: String,
    val subject: String,
    val date: String,
    val time: String,
    val durationHours: Double,
    val totalAmount: Double,
    val status: BookingStatus,
    val meetingLink: String? = null,
    val studentRated: Boolean = false
)
