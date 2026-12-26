package com.teacherrental.core.navigation

object Routes {
    // Auth
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/register"

    // Student
    const val STUDENT_HOME = "student/home"
    const val STUDENT_SEARCH = "student/search"
    const val STUDENT_BOOKINGS = "student/bookings"
    const val STUDENT_BOOK_TEACHER = "student/book/{teacherId}"
    const val STUDENT_PROFILE = "student/profile"

    fun bookTeacherRoute(teacherId: String) = "student/book/$teacherId"

    // Teacher
    const val TEACHER_HOME = "teacher/home"
    const val TEACHER_APPLICATION = "teacher/application"
    const val TEACHER_SCHEDULE = "teacher/schedule"
    const val TEACHER_BOOKINGS = "teacher/bookings"
    const val TEACHER_EARNINGS = "teacher/earnings"
    const val TEACHER_PROFILE = "teacher/profile"

    // Admin
    const val ADMIN_DASHBOARD = "admin/dashboard"
    const val ADMIN_PENDING_TEACHERS = "admin/verification"
    const val ADMIN_TEACHER_REVIEW = "admin/verification/{applicationUid}"
    const val ADMIN_USERS = "admin/users"
    const val ADMIN_BOOKINGS = "admin/bookings"
    const val ADMIN_PAYMENTS = "admin/payments"
    const val ADMIN_REPORTS = "admin/reports"
    const val ADMIN_SETTINGS = "admin/settings"

    fun teacherReviewRoute(applicationUid: String) = "admin/verification/$applicationUid"

    // Shared
    const val PROFILE = "shared/profile"
}
