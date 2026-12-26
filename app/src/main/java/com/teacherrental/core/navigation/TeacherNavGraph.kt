package com.teacherrental.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.teacherrental.feature.teacher.application.TeacherApplicationScreen
import com.teacherrental.feature.teacher.bookings.TeacherBookingsScreen
import com.teacherrental.feature.teacher.earnings.TeacherEarningsScreen
import com.teacherrental.feature.teacher.home.TeacherHomeScreen
import com.teacherrental.feature.teacher.profile.TeacherProfileScreen
import com.teacherrental.feature.teacher.schedule.TeacherScheduleScreen

fun NavGraphBuilder.teacherNavGraph(
    navController: NavHostController,
    onOpenSharedProfile: () -> Unit
) {
    composable(Routes.TEACHER_HOME) {
        TeacherHomeScreen(
            onOpenApplication = { navController.navigate(Routes.TEACHER_APPLICATION) },
            onOpenSchedule = { navController.navigate(Routes.TEACHER_SCHEDULE) },
            onOpenBookings = { navController.navigate(Routes.TEACHER_BOOKINGS) },
            onOpenEarnings = { navController.navigate(Routes.TEACHER_EARNINGS) },
            onOpenProfile = onOpenSharedProfile
        )
    }
    composable(Routes.TEACHER_APPLICATION) {
        TeacherApplicationScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.TEACHER_SCHEDULE) {
        TeacherScheduleScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.TEACHER_BOOKINGS) {
        TeacherBookingsScreen()
    }
    composable(Routes.TEACHER_EARNINGS) {
        TeacherEarningsScreen()
    }
    composable(Routes.TEACHER_PROFILE) {
        TeacherProfileScreen(onOpenAccountSettings = onOpenSharedProfile)
    }
}
