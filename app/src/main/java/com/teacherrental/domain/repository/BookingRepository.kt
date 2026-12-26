package com.teacherrental.domain.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.ChatMessage
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.PayoutRequest
import com.teacherrental.domain.model.Review
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BookingRepository {
    val bookings: StateFlow<List<Booking>>
    val payments: StateFlow<List<Payment>>
    val payoutRequests: StateFlow<List<PayoutRequest>>

    suspend fun bookSession(
        studentId: String,
        studentName: String,
        teacherId: String,
        teacherName: String,
        subject: String,
        date: String,
        time: String,
        durationHours: Double,
        hourlyRate: Double
    ): AppResult<Booking>

    suspend fun updateBookingStatus(bookingId: String, status: BookingStatus): AppResult<Booking>
    suspend fun rescheduleBooking(bookingId: String, newDate: String, newTime: String): AppResult<Booking>
    suspend fun generateMeetingLink(bookingId: String): AppResult<String>
    suspend fun setMeetingLink(bookingId: String, link: String): AppResult<String>
    fun observeMessages(bookingId: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(
        bookingId: String,
        senderId: String,
        senderName: String,
        senderRole: String,
        text: String
    ): AppResult<Unit>
    suspend fun rateTeacher(bookingId: String, review: Review): AppResult<Unit>
    suspend fun requestPayout(teacherId: String, teacherName: String, amount: Double): AppResult<PayoutRequest>
}
