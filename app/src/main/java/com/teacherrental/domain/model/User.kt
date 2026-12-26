package com.teacherrental.domain.model

enum class UserRole {
    STUDENT,
    TEACHER,
    ADMIN
}

enum class AccountStatus {
    ACTIVE,
    SUSPENDED
}

data class User(
    val uid: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val phone: String = "",
    val status: AccountStatus = AccountStatus.ACTIVE,
    val createdAt: String = "Nov 2026"
) {
    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "U" }
}
