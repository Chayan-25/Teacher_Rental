package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.ChatMessage
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.PayoutRequest
import com.teacherrental.domain.model.PayoutStatus
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.repository.BookingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingRepositoryImpl : BookingRepository {
    override val bookings: StateFlow<List<Booking>> = InMemoryDataStore.bookings
    override val payments: StateFlow<List<Payment>> = InMemoryDataStore.payments
    override val payoutRequests: StateFlow<List<PayoutRequest>> = InMemoryDataStore.payoutRequests

    override suspend fun bookSession(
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
        val total = hourlyRate * durationHours
        val commissionRate = InMemoryDataStore.settings.value.brokeragePercent / 100.0
        val commission = total * commissionRate
        val id = "bk_${(100..999).random()}"

        val booking = Booking(
            bookingId = id,
            studentId = studentId,
            studentName = studentName,
            teacherId = teacherId,
            teacherName = teacherName,
            subject = subject,
            date = date,
            time = time,
            durationHours = durationHours,
            totalAmount = total,
            status = BookingStatus.PENDING
        )
        InMemoryDataStore.bookings.value = listOf(booking) + InMemoryDataStore.bookings.value

        val payment = Payment(
            paymentId = "pay_${(100..999).random()}",
            bookingId = id,
            studentName = studentName,
            teacherName = teacherName,
            amount = total,
            commission = commission,
            teacherNet = total - commission,
            status = PaymentStatus.PAID,
            createdAt = "Just now",
            teacherId = teacherId,
            studentId = studentId,
            gatewayOrderId = "demo_order_$id",
            gatewayPaymentId = "demo_pay_${(100000..999999).random()}"
        )
        InMemoryDataStore.payments.value = listOf(payment) + InMemoryDataStore.payments.value
        return AppResult.Success(booking)
    }

    override suspend fun updateBookingStatus(bookingId: String, status: BookingStatus): AppResult<Booking> {
        var result: Booking? = null
        InMemoryDataStore.bookings.value = InMemoryDataStore.bookings.value.map {
            if (it.bookingId == bookingId) {
                val link = if (status == BookingStatus.CONFIRMED && it.meetingLink == null) {
                    "https://meet.jit.si/TeacherRental-$bookingId"
                } else it.meetingLink
                it.copy(status = status, meetingLink = link).also { updated -> result = updated }
            } else it
        }
        return result?.let { AppResult.Success(it) } ?: AppResult.Error("Booking not found.")
    }

    override suspend fun rescheduleBooking(
        bookingId: String,
        newDate: String,
        newTime: String
    ): AppResult<Booking> {
        var result: Booking? = null
        InMemoryDataStore.bookings.value = InMemoryDataStore.bookings.value.map {
            if (it.bookingId == bookingId) {
                it.copy(date = newDate, time = newTime, status = BookingStatus.PENDING)
                    .also { updated -> result = updated }
            } else it
        }
        return result?.let { AppResult.Success(it) } ?: AppResult.Error("Booking not found.")
    }

    override suspend fun generateMeetingLink(bookingId: String): AppResult<String> {
        val link = "https://meet.jit.si/TeacherRental-$bookingId-${(100..999).random()}"
        InMemoryDataStore.bookings.value = InMemoryDataStore.bookings.value.map {
            if (it.bookingId == bookingId) it.copy(meetingLink = link) else it
        }
        return AppResult.Success(link)
    }

    override suspend fun setMeetingLink(bookingId: String, link: String): AppResult<String> {
        val trimmed = link.trim()
        InMemoryDataStore.bookings.value = InMemoryDataStore.bookings.value.map {
            if (it.bookingId == bookingId) it.copy(meetingLink = trimmed) else it
        }
        return AppResult.Success(trimmed)
    }

    override fun observeMessages(bookingId: String): Flow<List<ChatMessage>> =
        InMemoryDataStore.chatMessages.map { list ->
            list.filter { it.bookingId == bookingId }.sortedBy { it.timestampMillis }
        }

    override suspend fun sendMessage(
        bookingId: String,
        senderId: String,
        senderName: String,
        senderRole: String,
        text: String
    ): AppResult<Unit> {
        val timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val msg = ChatMessage(
            messageId = "msg_${System.currentTimeMillis()}",
            bookingId = bookingId,
            senderId = senderId,
            senderName = senderName,
            senderRole = senderRole,
            text = text.trim(),
            timestampMillis = System.currentTimeMillis(),
            timeLabel = timeLabel
        )
        InMemoryDataStore.chatMessages.value = InMemoryDataStore.chatMessages.value + msg
        return AppResult.Success(Unit)
    }

    override suspend fun rateTeacher(bookingId: String, review: Review): AppResult<Unit> {
        InMemoryDataStore.reviews.value = listOf(review) + InMemoryDataStore.reviews.value
        InMemoryDataStore.bookings.value = InMemoryDataStore.bookings.value.map {
            if (it.bookingId == bookingId) it.copy(studentRated = true) else it
        }
        val teacherReviews = InMemoryDataStore.reviews.value.filter { it.teacherId == review.teacherId }
        val avg = teacherReviews.map { it.rating }.average()
        InMemoryDataStore.teachers.value = InMemoryDataStore.teachers.value.map {
            if (it.uid == review.teacherId) {
                it.copy(rating = ((avg * 10).toInt() / 10.0), reviewCount = teacherReviews.size)
            } else it
        }
        return AppResult.Success(Unit)
    }

    override suspend fun requestPayout(
        teacherId: String,
        teacherName: String,
        amount: Double
    ): AppResult<PayoutRequest> {
        val payout = PayoutRequest(
            payoutId = "po_${(100..999).random()}",
            teacherId = teacherId,
            teacherName = teacherName,
            amount = amount,
            status = PayoutStatus.REQUESTED,
            requestedAt = "Just now"
        )
        InMemoryDataStore.payoutRequests.value = listOf(payout) + InMemoryDataStore.payoutRequests.value
        return AppResult.Success(payout)
    }
}
