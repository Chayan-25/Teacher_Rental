package com.teacherrental.feature.admin.dashboard

import androidx.lifecycle.ViewModel
import com.teacherrental.core.ui.components.DualSeriesPoint
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.AuditLogEntry
import com.teacherrental.domain.model.Booking
import com.teacherrental.domain.model.Payment
import com.teacherrental.domain.model.ReportItem
import com.teacherrental.domain.model.Teacher
import com.teacherrental.domain.model.TeacherApplication
import com.teacherrental.domain.model.User
import kotlinx.coroutines.flow.StateFlow

class AdminViewModel : ViewModel() {
    val users: StateFlow<List<User>> = AppModule.adminRepository.users
    val teachers: StateFlow<List<Teacher>> = AppModule.teacherRepository.teachers
    val bookings: StateFlow<List<Booking>> = AppModule.bookingRepository.bookings
    val payments: StateFlow<List<Payment>> = AppModule.bookingRepository.payments
    val applications: StateFlow<List<TeacherApplication>> = AppModule.adminRepository.applications
    val reports: StateFlow<List<ReportItem>> = AppModule.adminRepository.reports
    val auditLogs: StateFlow<List<AuditLogEntry>> = AppModule.adminRepository.auditLogs

    val weeklyActivity = listOf(
        DualSeriesPoint("Mon", 420f, 240f),
        DualSeriesPoint("Tue", 380f, 280f),
        DualSeriesPoint("Wed", 455f, 320f),
        DualSeriesPoint("Thu", 495f, 385f),
        DualSeriesPoint("Fri", 530f, 425f),
        DualSeriesPoint("Sat", 380f, 285f),
        DualSeriesPoint("Sun", 320f, 225f)
    )
}
