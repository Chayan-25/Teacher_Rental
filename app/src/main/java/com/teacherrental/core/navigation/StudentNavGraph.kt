package com.teacherrental.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.teacherrental.feature.student.booking.BookingScreen
import com.teacherrental.feature.student.home.StudentHomeScreen
import com.teacherrental.feature.student.profile.StudentProfileScreen
import com.teacherrental.feature.student.search.SearchTeacherScreen

fun NavGraphBuilder.studentNavGraph(
    navController: NavHostController,
    onOpenSharedProfile: () -> Unit
) {
    composable(Routes.STUDENT_HOME) {
        StudentHomeScreen(
            onNavigateToSearch = { navController.navigate(Routes.STUDENT_SEARCH) },
            onNavigateToBookings = { navController.navigate(Routes.STUDENT_BOOKINGS) },
            onNavigateToProfile = onOpenSharedProfile
        )
    }
    composable(Routes.STUDENT_SEARCH) {
        SearchTeacherScreen(
            onSelectTeacher = { teacherId ->
                navController.navigate(Routes.bookTeacherRoute(teacherId))
            }
        )
    }
    composable(Routes.STUDENT_BOOKINGS) {
        BookingScreen(initialTeacherId = null, onBack = null)
    }
    composable(
        route = Routes.STUDENT_BOOK_TEACHER,
        arguments = listOf(navArgument("teacherId") { type = NavType.StringType })
    ) { backStackEntry ->
        val teacherId = backStackEntry.arguments?.getString("teacherId")
        BookingScreen(
            initialTeacherId = teacherId,
            onBack = { navController.popBackStack() }
        )
    }
    composable(Routes.STUDENT_PROFILE) {
        StudentProfileScreen(onOpenFullProfile = onOpenSharedProfile)
    }
}
