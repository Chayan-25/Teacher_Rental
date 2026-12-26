package com.teacherrental.data.repository

import com.teacherrental.core.common.AppResult
import com.teacherrental.core.common.ErrorHandler
import com.teacherrental.data.dto.BookingDto
import com.teacherrental.data.dto.ChatMessageDto
import com.teacherrental.data.dto.PaymentDto
import com.teacherrental.data.dto.PayoutRequestDto
import com.teacherrental.data.dto.PlatformSettingsDto
import com.teacherrental.data.dto.ReviewDto
import com.teacherrental.data.dto.toDomain
import com.teacherrental.data.dto.toDto
import com.teacherrental.data.mapper.toDomain
import com.teacherrental.data.mapper.toDto
import com.teacherrental.data.remote.FirestoreDataSource
import com.teacherrental.data.remote.RazorpayOrderResponse
import com.teacherrental.data.remote.RazorpayPaymentClient
import com.teacherrental.data.remote.RazorpaySuccessPayload
import com.teacherrental.di.FirebaseModule
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.ChatMessage
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.PaymentStatus
import com.teacherrental.domain.model.PayoutRequest
import com.teacherrental.domain.model.PayoutStatus
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.model.User
import com.teacherrental.domain.model.UserRole
import com.teacherrental.domain.repository.BookingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class FirebaseBookingRepository(
    private val firestoreDataSource: FirestoreDataSource,
    private val currentUserFlow: StateFlow<User?>
) : BookingRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    override val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _payments = MutableStateFlow<List<Payment>>(emptyList())
    override val payments: StateFlow<List<Payment>> = _payments.asStateFlow()

    private val _payoutRequests = MutableStateFlow<List<PayoutRequest>>(emptyList())
    override val payoutRequests: StateFlow<List<PayoutRequest>> = _payoutRequests.asStateFlow()

    init {
        val scopedUser = currentUserFlow.distinctUntilChangedBy { it?.let { u -> "${u.uid}:${u.role.name}" } }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                when (user?.role) {
                    UserRole.ADMIN -> firestoreDataSource.observeCollection(
                        FirebaseModule.Collections.BOOKINGS,
                        BookingDto::class.java
                    )
                    UserRole.TEACHER -> firestoreDataSource.observeWhereEqualTo(
                        FirebaseModule.Collections.BOOKINGS,
                        "teacherId",
                        user.uid,
                        BookingDto::class.java
                    )
                    UserRole.STUDENT -> firestoreDataSource.observeWhereEqualTo(
                        FirebaseModule.Collections.BOOKINGS,
                        "studentId",
                        user.uid,
                        BookingDto::class.java
                    )
                    null -> flowOf(emptyList())
                }
            }.collect { list ->
                _bookings.value = list.map { it.toDomain() }
            }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                when (user?.role) {
                    UserRole.ADMIN -> firestoreDataSource.observeCollection(
                        FirebaseModule.Collections.PAYMENTS,
                        PaymentDto::class.java
                    )
                    UserRole.TEACHER -> firestoreDataSource.observeWhereEqualTo(
                        FirebaseModule.Collections.PAYMENTS,
                        "teacherId",
                        user.uid,
                        PaymentDto::class.java
                    )
                    UserRole.STUDENT -> firestoreDataSource.observeWhereEqualTo(
                        FirebaseModule.Collections.PAYMENTS,
                        "studentId",
                        user.uid,
                        PaymentDto::class.java
                    )
                    null -> flowOf(emptyList())
                }
            }.collect { list ->
                _payments.value = list.map { it.toDomain() }
            }
        }
        scope.launch {
            scopedUser.flatMapLatest { user ->
                when (user?.role) {
                    UserRole.ADMIN -> firestoreDataSource.observeCollection(
                        FirebaseModule.Collections.PAYOUTS,
                        PayoutRequestDto::class.java
                    )
                    UserRole.TEACHER -> firestoreDataSource.observeWhereEqualTo(
                        FirebaseModule.Collections.PAYOUTS,
                        "teacherId",
                        user.uid,
                        PayoutRequestDto::class.java
                    )
                    else -> flowOf(emptyList())
                }
            }.collect { list ->
                _payoutRequests.value = list.map { it.toDomain() }
            }
        }
    }

    private fun todayLabel(): String =
        SimpleDateFormat("MMM dd, HH:mm", Locale.US).format(Date())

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
        // Free Spark-tier demo checkout: creates the booking + clearly labeled demo payment record in Firestore.
        // When PAYMENT_BACKEND_URL is configured, BookingViewModel routes through real Razorpay Checkout instead.
        return try {
            val settings = firestoreDataSource.getDocument(
                FirebaseModule.Collections.SETTINGS,
                FirebaseModule.Collections.PLATFORM_SETTINGS_DOC,
                PlatformSettingsDto::class.java
            )
            val commissionPercent = settings?.brokeragePercent ?: 15.0
            val total = Math.round(hourlyRate * durationHours * 100.0) / 100.0
            val commission = Math.round(total * (commissionPercent / 100.0) * 100.0) / 100.0
            val bookingId = "bk_${UUID.randomUUID().toString().take(8)}"
            val paymentId = "pay_${UUID.randomUUID().toString().take(8)}"
            val demoRef = "demo_pay_${UUID.randomUUID().toString().take(8)}"

            val booking = Booking(
                bookingId = bookingId,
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
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.BOOKINGS,
                bookingId,
                booking.toDto()
            )

            val payment = Payment(
                paymentId = paymentId,
                bookingId = bookingId,
                studentName = studentName,
                teacherName = teacherName,
                amount = total,
                commission = commission,
                teacherNet = Math.round((total - commission) * 100.0) / 100.0,
                status = PaymentStatus.PAID,
                createdAt = todayLabel(),
                teacherId = teacherId,
                studentId = studentId,
                gatewayOrderId = "demo_order_$bookingId",
                gatewayPaymentId = demoRef
            )
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.PAYMENTS,
                paymentId,
                payment.toDto()
            )
            AppResult.Success(booking)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Booking failed. Please try again."), t)
        }
    }

    suspend fun createRazorpayOrder(
        teacherId: String,
        subject: String,
        date: String,
        time: String,
        durationHours: Double
    ): AppResult<RazorpayOrderResponse> {
        val fbUser = FirebaseModule.auth.currentUser
            ?: return AppResult.Error("Please sign in to book a session.")
        return try {
            val idToken = fbUser.getIdToken(false).await().token
                ?: return AppResult.Error("Authentication token unavailable. Please sign in again.")
            RazorpayPaymentClient.createOrder(
                idToken = idToken,
                teacherId = teacherId,
                subject = subject,
                date = date,
                time = time,
                durationHours = durationHours
            )
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Unable to initiate Razorpay payment."), t)
        }
    }

    suspend fun verifyRazorpayPayment(
        bookingId: String,
        paymentId: String,
        payload: RazorpaySuccessPayload
    ): AppResult<Unit> {
        val fbUser = FirebaseModule.auth.currentUser
            ?: return AppResult.Error("Please sign in to verify payment.")
        return try {
            val idToken = fbUser.getIdToken(false).await().token
                ?: return AppResult.Error("Authentication token unavailable.")
            RazorpayPaymentClient.verifyPayment(
                idToken = idToken,
                bookingId = bookingId,
                paymentId = paymentId,
                payload = payload
            )
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Payment verification failed."), t)
        }
    }

    override suspend fun updateBookingStatus(bookingId: String, status: BookingStatus): AppResult<Booking> {
        return try {
            val existing = _bookings.value.firstOrNull { it.bookingId == bookingId }
                ?: firestoreDataSource.getDocument(
                    FirebaseModule.Collections.BOOKINGS,
                    bookingId,
                    BookingDto::class.java
                )?.toDomain()
                ?: return AppResult.Error("Booking not found.")

            val meetingLink = if (status == BookingStatus.CONFIRMED && existing.meetingLink.isNullOrBlank()) {
                "https://meet.jit.si/TeacherRental-$bookingId"
            } else existing.meetingLink

            val updated = existing.copy(status = status, meetingLink = meetingLink)
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.BOOKINGS,
                bookingId,
                updated.toDto(),
                merge = true
            )
            AppResult.Success(updated)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to update booking."), t)
        }
    }

    override suspend fun rescheduleBooking(
        bookingId: String,
        newDate: String,
        newTime: String
    ): AppResult<Booking> {
        return try {
            val existing = _bookings.value.firstOrNull { it.bookingId == bookingId }
                ?: return AppResult.Error("Booking not found.")
            val updated = existing.copy(date = newDate, time = newTime, status = BookingStatus.PENDING)
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.BOOKINGS,
                bookingId,
                updated.toDto(),
                merge = true
            )
            AppResult.Success(updated)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to reschedule booking."), t)
        }
    }

    override suspend fun generateMeetingLink(bookingId: String): AppResult<String> {
        return try {
            val link = "https://meet.jit.si/TeacherRental-$bookingId-${(100..999).random()}"
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.BOOKINGS,
                bookingId,
                mapOf("meetingLink" to link)
            )
            AppResult.Success(link)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to generate meeting link."), t)
        }
    }

    override suspend fun setMeetingLink(bookingId: String, link: String): AppResult<String> {
        val trimmed = link.trim()
        return try {
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.BOOKINGS,
                bookingId,
                mapOf("meetingLink" to trimmed)
            )
            AppResult.Success(trimmed)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to save meeting link."), t)
        }
    }

    override fun observeMessages(bookingId: String): Flow<List<ChatMessage>> {
        return firestoreDataSource.observeSubcollection(
            parentCollection = FirebaseModule.Collections.BOOKINGS,
            parentDocId = bookingId,
            subcollection = FirebaseModule.Collections.MESSAGES,
            clazz = ChatMessageDto::class.java,
            orderByField = "timestampMillis"
        ).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun sendMessage(
        bookingId: String,
        senderId: String,
        senderName: String,
        senderRole: String,
        text: String
    ): AppResult<Unit> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return AppResult.Error("Message cannot be empty.")
        return try {
            val messageId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}"
            val msg = ChatMessage(
                messageId = messageId,
                bookingId = bookingId,
                senderId = senderId,
                senderName = senderName,
                senderRole = senderRole,
                text = trimmed,
                timestampMillis = System.currentTimeMillis(),
                timeLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
            )
            firestoreDataSource.setSubdocument(
                parentCollection = FirebaseModule.Collections.BOOKINGS,
                parentDocId = bookingId,
                subcollection = FirebaseModule.Collections.MESSAGES,
                documentId = messageId,
                data = msg.toDto()
            )
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to send message."), t)
        }
    }

    override suspend fun rateTeacher(bookingId: String, review: Review): AppResult<Unit> {
        return try {
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.REVIEWS,
                review.reviewId,
                review.toDto()
            )
            firestoreDataSource.updateFields(
                FirebaseModule.Collections.BOOKINGS,
                bookingId,
                mapOf("studentRated" to true)
            )
            // Update teacher's aggregate rating
            val allReviews = firestoreCollectionReviews(review.teacherId)
            if (allReviews.isNotEmpty()) {
                val avg = allReviews.map { it.rating }.average()
                firestoreDataSource.updateFields(
                    FirebaseModule.Collections.TEACHERS,
                    review.teacherId,
                    mapOf(
                        "rating" to ((avg * 10).toInt() / 10.0),
                        "reviewCount" to allReviews.size
                    )
                )
            }
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Failed to submit review."), t)
        }
    }

    private suspend fun firestoreCollectionReviews(teacherId: String): List<Review> {
        return runCatching {
            val snapshot = FirebaseModule.firestore
                .collection(FirebaseModule.Collections.REVIEWS)
                .whereEqualTo("teacherId", teacherId)
                .get()
                .await()
            snapshot.documents.mapNotNull { it.toObject(ReviewDto::class.java)?.toDomain() }
        }.getOrDefault(emptyList())
    }

    override suspend fun requestPayout(
        teacherId: String,
        teacherName: String,
        amount: Double
    ): AppResult<PayoutRequest> {
        return try {
            val payoutId = "po_${UUID.randomUUID().toString().take(8)}"
            val payout = PayoutRequest(
                payoutId = payoutId,
                teacherId = teacherId,
                teacherName = teacherName,
                amount = amount,
                status = PayoutStatus.REQUESTED,
                requestedAt = todayLabel()
            )
            firestoreDataSource.setDocument(
                FirebaseModule.Collections.PAYOUTS,
                payoutId,
                payout.toDto()
            )
            AppResult.Success(payout)
        } catch (t: Throwable) {
            AppResult.Error(ErrorHandler.toMessage(t, "Payout request failed."), t)
        }
    }
}
