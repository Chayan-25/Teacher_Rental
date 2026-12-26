package com.teacherrental.domain.usecase

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.repository.BookingRepository

class BookSessionUseCase(private val bookingRepository: BookingRepository) {
    suspend operator fun invoke(
        studentId: String,
        studentName: String,
        teacherId: String,
        teacherName: String,
        subject: String,
        date: String,
        time: String,
        durationHours: Double,
        hourlyRate: Double
    ): AppResult<Booking> {
        if (date.isBlank() || time.isBlank()) {
            return AppResult.Error("Please choose a date and time slot.")
        }
        if (durationHours <= 0.0) {
            return AppResult.Error("Duration must be greater than 0.")
        }
        return bookingRepository.bookSession(
            studentId = studentId,
            studentName = studentName,
            teacherId = teacherId,
            teacherName = teacherName,
            subject = subject,
            date = date,
            time = time,
            durationHours = durationHours,
            hourlyRate = hourlyRate
        )
    }
}
