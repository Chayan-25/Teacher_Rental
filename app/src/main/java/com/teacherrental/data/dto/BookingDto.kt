package com.teacherrental.data.dto

/**
 * Firestore document DTO for `bookings/{bookingId}`.
 */
data class BookingDto(
    val bookingId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val subject: String = "",
    val date: String = "",
    val time: String = "",
    val durationHours: Double = 1.0,
    val totalAmount: Double = 0.0,
    val status: String = "PENDING",
    val meetingLink: String? = null,
    val studentRated: Boolean = false
)
