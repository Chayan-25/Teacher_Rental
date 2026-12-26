package com.teacherrental.core.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = SurfaceWhite,
    secondary = PrimaryIndigo,
    onSecondary = SurfaceWhite,
    tertiary = SecondaryCyan,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceCardLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    error = ErrorRose,
    onError = SurfaceWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = AdminPalette.AccentBlue,
    onPrimary = AdminPalette.TextPrimary,
    secondary = PrimaryIndigo,
    onSecondary = AdminPalette.TextPrimary,
    tertiary = SecondaryCyan,
    background = AdminPalette.Background,
    onBackground = AdminPalette.TextPrimary,
    surface = AdminPalette.Card,
    onSurface = AdminPalette.TextPrimary,
    surfaceVariant = AdminPalette.CardElevated,
    onSurfaceVariant = AdminPalette.TextSecondary,
    outline = AdminPalette.Border,
    error = ErrorRose,
    onError = AdminPalette.TextPrimary
)

@Composable
fun TeacherRentalTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TeacherRentalTypography,
        content = content
    )
}
