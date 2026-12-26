package com.teacherrental.feature.student.booking

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teacherrental.core.common.AppResult
import com.teacherrental.data.remote.RazorpayBridge
import com.teacherrental.data.remote.RazorpayPaymentClient
import com.teacherrental.data.repository.FirebaseBookingRepository
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.PlatformSettings
import com.teacherrental.domain.model.Review
import com.teacherrental.domain.model.Teacher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingUiState(
    val selectedDate: String = "",
    val selectedTime: String = "",
    val selectedDuration: Double = 1.0,
    val selectedSubject: String = "",
    val feedbackMessage: String? = null,
    val isFeedbackError: Boolean = false,
    val isSubmitting: Boolean = false,
    val checkoutTeacher: Teacher? = null
)

class BookingViewModel : ViewModel() {
    val currentUser = AppModule.authRepository.currentUser
    val settings: StateFlow<PlatformSettings> = AppModule.adminRepository.settings

    val bookings: StateFlow<List<Booking>> = combine(
        AppModule.bookingRepository.bookings,
        currentUser
    ) { all, user ->
        if (user == null) emptyList() else all.filter { it.studentId == user.uid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun getTeacher(teacherId: String): Teacher? = AppModule.teacherRepository.getTeacherById(teacherId)
    fun getReviews(teacherId: String): List<Review> = AppModule.teacherRepository.getReviewsForTeacher(teacherId)

    fun selectDate(date: String) = _uiState.update { it.copy(selectedDate = date, feedbackMessage = null, isFeedbackError = false) }
    fun selectTime(time: String) = _uiState.update { it.copy(selectedTime = time, feedbackMessage = null, isFeedbackError = false) }
    fun selectDuration(hours: Double) = _uiState.update { it.copy(selectedDuration = hours) }
    fun selectSubject(subject: String) = _uiState.update { it.copy(selectedSubject = subject) }
    fun clearFeedback() = _uiState.update { it.copy(feedbackMessage = null, isFeedbackError = false) }
    fun dismissCheckout() = _uiState.update { it.copy(checkoutTeacher = null) }

    fun bookTeacher(activity: Activity?, teacher: Teacher) {
        val state = _uiState.value
        val student = currentUser.value
        if (student == null) {
            _uiState.update { it.copy(feedbackMessage = "Please sign in to book a session.", isFeedbackError = true) }
            return
        }
        val subject = state.selectedSubject.ifBlank { teacher.subjects.firstOrNull() ?: "General" }
        val date = state.selectedDate.ifBlank { teacher.availableDates.firstOrNull() ?: "Today" }
        val time = state.selectedTime.ifBlank { teacher.availableSlots.firstOrNull() ?: "05:30 PM" }

        val firebaseRepo = AppModule.bookingRepository as? FirebaseBookingRepository
        if (firebaseRepo != null && RazorpayPaymentClient.isConfigured()) {
            if (activity == null) {
                _uiState.update {
                    it.copy(feedbackMessage = "Unable to launch Razorpay checkout right now.", isFeedbackError = true)
                }
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, isFeedbackError = false) }
                when (
                    val orderRes = firebaseRepo.createRazorpayOrder(
                        teacherId = teacher.uid,
                        subject = subject,
                        date = date,
                        time = time,
                        durationHours = state.selectedDuration
                    )
                ) {
                    is AppResult.Success -> {
                        val order = orderRes.data
                        RazorpayBridge.setCallbacks(
                            onSuccess = { payload ->
                                viewModelScope.launch {
                                    when (
                                        val verifyRes = firebaseRepo.verifyRazorpayPayment(
                                            bookingId = order.bookingId,
                                            paymentId = order.paymentId,
                                            payload = payload
                                        )
                                    ) {
                                        is AppResult.Success -> _uiState.update {
                                            it.copy(
                                                isSubmitting = false,
                                                feedbackMessage = "Payment verified! Booked $subject with ${teacher.name} ($date at $time).",
                                                isFeedbackError = false
                                            )
                                        }
                                        is AppResult.Error -> _uiState.update {
                                            it.copy(
                                                isSubmitting = false,
                                                feedbackMessage = "Payment received (${payload.razorpayPaymentId}), awaiting server verification: ${verifyRes.message}",
                                                isFeedbackError = true
                                            )
                                        }
                                        AppResult.Loading -> Unit
                                    }
                                }
                            },
                            onError = { _, message ->
                                _uiState.update {
                                    it.copy(
                                        isSubmitting = false,
                                        feedbackMessage = "Payment not completed: $message",
                                        isFeedbackError = true
                                    )
                                }
                            }
                        )
                        try {
                            RazorpayPaymentClient.openCheckout(
                                activity = activity,
                                order = order,
                                customerName = student.name,
                                customerEmail = student.email,
                                customerPhone = student.phone
                            )
                        } catch (t: Throwable) {
                            RazorpayBridge.clearCallbacks()
                            _uiState.update {
                                it.copy(
                                    isSubmitting = false,
                                    feedbackMessage = t.message ?: "Could not open Razorpay checkout.",
                                    isFeedbackError = true
                                )
                            }
                        }
                    }
                    is AppResult.Error -> _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = orderRes.message, isFeedbackError = true)
                    }
                    AppResult.Loading -> Unit
                }
            }
            return
        }

        // Free Spark / Preview mode: open the polished in-app demo checkout modal (no real money charged).
        _uiState.update { it.copy(checkoutTeacher = teacher, feedbackMessage = null, isFeedbackError = false) }
    }

    fun confirmDemoCheckout(teacher: Teacher, paymentMethod: String) {
        val state = _uiState.value
        val student = currentUser.value ?: return
        val subject = state.selectedSubject.ifBlank { teacher.subjects.firstOrNull() ?: "General" }
        val date = state.selectedDate.ifBlank { teacher.availableDates.firstOrNull() ?: "Today" }
        val time = state.selectedTime.ifBlank { teacher.availableSlots.firstOrNull() ?: "05:30 PM" }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            delay(900)
            val result = AppModule.bookSessionUseCase(
                studentId = student.uid,
                studentName = student.name,
                teacherId = teacher.uid,
                teacherName = teacher.name,
                subject = subject,
                date = date,
                time = time,
                durationHours = state.selectedDuration,
                hourlyRate = teacher.hourlyRate
            )
            _uiState.update {
                when (result) {
                    is AppResult.Success -> it.copy(
                        isSubmitting = false,
                        checkoutTeacher = null,
                        feedbackMessage = "Demo payment ($paymentMethod) recorded! Booked ${result.data.subject} with ${teacher.name} ($date at $time).",
                        isFeedbackError = false
                    )
                    is AppResult.Error -> it.copy(
                        isSubmitting = false,
                        checkoutTeacher = null,
                        feedbackMessage = result.message,
                        isFeedbackError = true
                    )
                    AppResult.Loading -> it
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        RazorpayBridge.clearCallbacks()
    }

    fun cancelBooking(bookingId: String) {
        val hours = settings.value.cancellationPolicyHours
        viewModelScope.launch {
            AppModule.bookingRepository.updateBookingStatus(bookingId, BookingStatus.CANCELLED)
            _uiState.update {
                it.copy(feedbackMessage = "Class cancelled (free cancellation window: ${hours}h before start).")
            }
        }
    }

    fun rescheduleBooking(bookingId: String, newDate: String, newTime: String) {
        viewModelScope.launch {
            AppModule.bookingRepository.rescheduleBooking(bookingId, newDate, newTime)
            _uiState.update { it.copy(feedbackMessage = "Rescheduled to $newDate at $newTime.") }
        }
    }

    fun rateTeacher(booking: Booking, rating: Float, comment: String) {
        val student = currentUser.value
        viewModelScope.launch {
            AppModule.bookingRepository.rateTeacher(
                bookingId = booking.bookingId,
                review = Review(
                    reviewId = "rev_${System.currentTimeMillis()}",
                    studentId = student?.uid ?: booking.studentId,
                    studentName = student?.name ?: booking.studentName,
                    teacherId = booking.teacherId,
                    rating = rating,
                    comment = comment.ifBlank { "Great session!" },
                    createdAt = "Just now"
                )
            )
            _uiState.update { it.copy(feedbackMessage = "Thanks for rating ${booking.teacherName}!") }
        }
    }

    fun reportTeacher(teacherName: String, reason: String, details: String) {
        val student = currentUser.value
        viewModelScope.launch {
            AppModule.adminRepository.submitReport(
                reporterName = student?.name ?: "Student",
                targetName = teacherName,
                reason = reason,
                details = details
            )
            _uiState.update { it.copy(feedbackMessage = "Report submitted for admin review.") }
        }
    }
}
