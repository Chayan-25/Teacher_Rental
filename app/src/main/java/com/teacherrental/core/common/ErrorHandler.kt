package com.teacherrental.core.common

/**
 * Maps exceptions into user-friendly error messages.
 */
object ErrorHandler {
    fun toMessage(throwable: Throwable?, fallback: String = "Something went wrong. Please try again."): String {
        val raw = throwable?.message?.trim()
        return if (!raw.isNullOrEmpty()) raw else fallback
    }
}
