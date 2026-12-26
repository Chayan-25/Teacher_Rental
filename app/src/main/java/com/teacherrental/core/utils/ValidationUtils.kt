package com.teacherrental.core.utils

/**
 * Form input validators used across authentication, booking, and application screens.
 */
object ValidationUtils {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim())

    fun isValidPassword(password: String): Boolean = password.length >= 6

    fun isValidPhone(phone: String): Boolean = phone.filter { it.isDigit() }.length >= 10

    fun isValidDocumentLink(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }
}
