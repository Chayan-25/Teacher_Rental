package com.teacherrental.feature.teacher.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.BookingStatus
import com.teacherrental.domain.model.NotificationItem
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.User
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TeacherHomeViewModel : ViewModel() {
    val currentUser: StateFlow<User?> = AppModule.authRepository.currentUser
    val teachers: StateFlow<List<Teacher>> = AppModule.teacherRepository.teachers
    val bookings: StateFlow<List<Booking>> = AppModule.bookingRepository.bookings
    val payments: StateFlow<List<Payment>> = AppModule.bookingRepository.payments
    val notifications: StateFlow<List<NotificationItem>> = AppModule.adminRepository.notifications

    fun acceptBooking(bookingId: String) {
        viewModelScope.launch {
            AppModule.bookingRepository.updateBookingStatus(bookingId, BookingStatus.CONFIRMED)
        }
    }

    fun rejectBooking(bookingId: String) {
        viewModelScope.launch {
            AppModule.bookingRepository.updateBookingStatus(bookingId, BookingStatus.REJECTED)
        }
    }

    fun generateMeetingLink(bookingId: String) {
        viewModelScope.launch {
            AppModule.bookingRepository.generateMeetingLink(bookingId)
        }
    }
}
