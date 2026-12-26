package com.teacherrental.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.teacherrental.feature.auth.presentation.AuthViewModel
import com.teacherrental.feature.auth.presentation.LoginScreen
import com.teacherrental.feature.auth.presentation.RegisterScreen

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    composable(Routes.LOGIN) {
        LoginScreen(
            viewModel = authViewModel,
            onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
        )
    }
    composable(Routes.REGISTER) {
        RegisterScreen(
            viewModel = authViewModel,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
