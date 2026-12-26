package com.teacherrental.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.teacherrental.feature.admin.bookings.ManageBookingsScreen
import com.teacherrental.feature.admin.dashboard.AdminDashboardScreen
import com.teacherrental.feature.admin.payments.ManagePaymentsScreen
import com.teacherrental.feature.admin.reports.ReportsScreen
import com.teacherrental.feature.admin.settings.AdminSettingsScreen
import com.teacherrental.feature.admin.users.ManageUsersScreen
import com.teacherrental.feature.admin.verification.PendingTeachersScreen
import com.teacherrental.feature.admin.verification.TeacherReviewScreen

fun NavGraphBuilder.adminNavGraph(
    navController: NavHostController,
    onOpenSharedProfile: () -> Unit
) {
    composable(Routes.ADMIN_DASHBOARD) {
        AdminDashboardScreen(
            onOpenVerifications = { navController.navigate(Routes.ADMIN_PENDING_TEACHERS) },
            onOpenUsers = { navController.navigate(Routes.ADMIN_USERS) },
            onOpenBookings = { navController.navigate(Routes.ADMIN_BOOKINGS) },
            onOpenPayments = { navController.navigate(Routes.ADMIN_PAYMENTS) },
            onOpenReports = { navController.navigate(Routes.ADMIN_REPORTS) },
            onOpenSettings = { navController.navigate(Routes.ADMIN_SETTINGS) },
            onOpenAccount = onOpenSharedProfile
        )
    }
    composable(Routes.ADMIN_PENDING_TEACHERS) {
        PendingTeachersScreen(
            onReviewApplication = { uid ->
                navController.navigate(Routes.teacherReviewRoute(uid))
            },
            onBack = { navController.popBackStack() }
        )
    }
    composable(
        route = Routes.ADMIN_TEACHER_REVIEW,
        arguments = listOf(navArgument("applicationUid") { type = NavType.StringType })
    ) { entry ->
        val uid = entry.arguments?.getString("applicationUid").orEmpty()
        TeacherReviewScreen(
            applicationUid = uid,
            onBack = { navController.popBackStack() }
        )
    }
    composable(Routes.ADMIN_USERS) {
        ManageUsersScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.ADMIN_BOOKINGS) {
        ManageBookingsScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.ADMIN_PAYMENTS) {
        ManagePaymentsScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.ADMIN_REPORTS) {
        ReportsScreen(onBack = { navController.popBackStack() })
    }
    composable(Routes.ADMIN_SETTINGS) {
        AdminSettingsScreen(onBack = { navController.popBackStack() })
    }
}
