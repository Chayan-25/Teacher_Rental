package com.teacherrental.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.teacherrental.core.ui.theme.AdminPalette
import com.teacherrental.core.ui.theme.TeacherRentalTheme
import com.teacherrental.di.AppModule
import com.teacherrental.domain.model.UserRole
import com.teacherrental.feature.auth.presentation.AuthViewModel
import com.teacherrental.feature.profile.ProfileScreen

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val currentUser by AppModule.authRepository.currentUser.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Automatically route user to their role home when logged-in state changes
    LaunchedEffect(currentUser?.uid, currentUser?.role) {
        val target = when (currentUser?.role) {
            UserRole.STUDENT -> Routes.STUDENT_HOME
            UserRole.TEACHER -> Routes.TEACHER_HOME
            UserRole.ADMIN -> Routes.ADMIN_DASHBOARD
            null -> Routes.LOGIN
        }
        if (currentRoute != target) {
            navController.navigate(target) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val isAdminTheme = currentUser?.role == UserRole.ADMIN && currentRoute != Routes.LOGIN && currentRoute != Routes.REGISTER

    val bottomItems = when (currentUser?.role) {
        UserRole.STUDENT -> listOf(
            BottomNavItem(Routes.STUDENT_HOME, "Dashboard", Icons.Outlined.Home),
            BottomNavItem(Routes.STUDENT_SEARCH, "Find Tutor", Icons.Outlined.Search),
            BottomNavItem(Routes.STUDENT_BOOKINGS, "Classes", Icons.Outlined.CalendarMonth),
            BottomNavItem(Routes.STUDENT_PROFILE, "Profile", Icons.Outlined.Person)
        )
        UserRole.TEACHER -> listOf(
            BottomNavItem(Routes.TEACHER_HOME, "Home", Icons.Outlined.Home),
            BottomNavItem(Routes.TEACHER_BOOKINGS, "Bookings", Icons.Outlined.CalendarMonth),
            BottomNavItem(Routes.TEACHER_EARNINGS, "Earnings", Icons.Outlined.AttachMoney),
            BottomNavItem(Routes.TEACHER_PROFILE, "Profile", Icons.Outlined.Person)
        )
        UserRole.ADMIN -> listOf(
            BottomNavItem(Routes.ADMIN_DASHBOARD, "Overview", Icons.Outlined.Dashboard),
            BottomNavItem(Routes.ADMIN_PENDING_TEACHERS, "Verify", Icons.Outlined.VerifiedUser),
            BottomNavItem(Routes.ADMIN_USERS, "Users", Icons.Outlined.People),
            BottomNavItem(Routes.ADMIN_SETTINGS, "Settings", Icons.Outlined.Settings)
        )
        null -> emptyList()
    }

    val showBottomBar = currentUser != null && bottomItems.any { it.route == currentRoute }

    TeacherRentalTheme(darkTheme = isAdminTheme) {
        Scaffold(
            containerColor = if (isAdminTheme) AdminPalette.Background else MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = if (isAdminTheme) AdminPalette.Sidebar else MaterialTheme.colorScheme.surface,
                        tonalElevation = if (isAdminTheme) 0.dp else 4.dp
                    ) {
                        bottomItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.LOGIN,
                modifier = Modifier.padding(innerPadding)
            ) {
                authNavGraph(navController = navController, authViewModel = authViewModel)
                studentNavGraph(
                    navController = navController,
                    onOpenSharedProfile = { navController.navigate(Routes.PROFILE) }
                )
                teacherNavGraph(
                    navController = navController,
                    onOpenSharedProfile = { navController.navigate(Routes.PROFILE) }
                )
                adminNavGraph(
                    navController = navController,
                    onOpenSharedProfile = { navController.navigate(Routes.PROFILE) }
                )
                composable(Routes.PROFILE) {
                    ProfileScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
