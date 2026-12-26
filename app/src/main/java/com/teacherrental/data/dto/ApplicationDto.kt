package com.teacherrental.data.dto

/**
 * Firestore document DTO for `teacherApplications/{uid}`.
 */
data class ApplicationDto(
    val uid: String = "",
    val applicantName: String = "",
    val email: String = "",
    val qualifications: String = "",
    val subjects: List<String> = emptyList(),
    val classesTaught: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val hourlyRate: Double = 0.0,
    val documents: List<String> = emptyList(),
    val status: String = "PENDING",
    val submittedAt: String = ""
)
