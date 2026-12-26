package com.teacherrental.data.dto

/**
 * Firestore document DTO for `teachers/{uid}`.
 */
data class TeacherDto(
    val uid: String = "",
    val name: String = "",
    val bio: String = "",
    val subjects: List<String> = emptyList(),
    val classesTaught: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val location: String = "Remote",
    val hourlyRate: Double = 0.0,
    val rating: Double = 5.0,
    val reviewCount: Int = 0,
    val verified: Boolean = false,
    val isAvailable: Boolean = true,
    val qualifications: String = "",
    val availableDates: List<String> = listOf("Today", "Tomorrow", "Fri, Dec 12", "Sat, Dec 13"),
    val availableSlots: List<String> = listOf("09:00 AM", "11:00 AM", "03:00 PM", "05:30 PM", "07:00 PM"),
    val holidays: List<String> = emptyList()
)

/**
 * Firestore document DTO for `reviews/{reviewId}`.
 */
data class ReviewDto(
    val reviewId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val teacherId: String = "",
    val rating: Float = 5f,
    val comment: String = "",
    val createdAt: String = ""
)
