package com.teacherrental.domain.model

data class Review(
    val reviewId: String,
    val studentId: String,
    val studentName: String,
    val teacherId: String,
    val rating: Float,
    val comment: String,
    val createdAt: String
)

data class Teacher(
    val uid: String,
    val name: String,
    val bio: String,
    val subjects: List<String>,
    val classesTaught: List<String>,
    val languages: List<String>,
    val location: String,
    val hourlyRate: Double,
    val rating: Double,
    val reviewCount: Int,
    val verified: Boolean,
    val isAvailable: Boolean,
    val qualifications: String,
    val availableDates: List<String> = listOf("Today", "Tomorrow", "Fri, Dec 12", "Sat, Dec 13"),
    val availableSlots: List<String> = listOf("09:00 AM", "11:00 AM", "03:00 PM", "05:30 PM", "07:00 PM"),
    val holidays: List<String> = emptyList()
) {
    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "T" }
}
