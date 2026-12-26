package com.teacherrental.core.utils

/**
 * Lightweight date and currency (INR) formatting helpers with no external dependencies.
 */
object DateUtils {
    fun formatCurrency(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            "₹${amount.toInt()}"
        } else {
            "₹${"%.2f".format(amount)}"
        }
    }

    fun formatHourlyRate(rate: Double): String = "${formatCurrency(rate)}/hr"
}
