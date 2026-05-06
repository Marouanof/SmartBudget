package com.example.smartbudget.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val DeepGreen = Color(0xFF16A34A)
val SoftGreen = Color(0xFF4ADE80)
val BackgroundWhite = Color(0xFFFFFFFF)
val SurfaceLightGray = Color(0xFFF8FAFC)
val TextDarkGray = Color(0xFF0F172A)
val TextGray = Color(0xFF64748B)

private val AppColorScheme = lightColorScheme(
    primary = DeepGreen,
    onPrimary = BackgroundWhite,
    primaryContainer = SoftGreen.copy(alpha = 0.2f),
    onPrimaryContainer = DeepGreen,
    secondary = SoftGreen,
    onSecondary = TextDarkGray,
    secondaryContainer = SoftGreen.copy(alpha = 0.2f),
    onSecondaryContainer = DeepGreen,
    background = SurfaceLightGray,
    onBackground = TextDarkGray,
    surface = BackgroundWhite,
    onSurface = TextDarkGray,
    surfaceVariant = SurfaceLightGray,
    onSurfaceVariant = TextGray,
    error = Color(0xFFEF4444),
    onError = BackgroundWhite,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFFB91C1C),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun SmartBudgetTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = SurfaceLightGray.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}
