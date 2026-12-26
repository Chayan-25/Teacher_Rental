package com.teacherrental.domain.model

enum class ApplicationStatus {
    PENDING,
    APPROVED,
    REJECTED,
    SUSPENDED
}

data class TeacherApplication(
    val uid: String,
    val applicantName: String,
    val email: String,
    val qualifications: String,
    val subjects: List<String>,
    val classesTaught: List<String>,
    val languages: List<String>,
    val hourlyRate: Double,
    val documents: List<String>,
    val status: ApplicationStatus,
    val submittedAt: String
)
