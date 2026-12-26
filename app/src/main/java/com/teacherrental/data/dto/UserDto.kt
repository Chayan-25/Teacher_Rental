package com.teacherrental.data.dto

/**
 * Firestore document DTO for `users/{uid}`.
 */
data class UserDto(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "STUDENT",
    val phone: String = "",
    val status: String = "ACTIVE",
    val createdAt: String = "",
    val fcmToken: String = ""
)
