package com.diary.biolog13.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HighContrastLightScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryWhite,
    secondary = SecondaryTeal,
    onSecondary = OnPrimaryWhite,
    error = AlertRed,
    onError = OnPrimaryWhite,
    errorContainer = AlertRedContainer,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = OutlineGray
)

@Composable
fun BioLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HighContrastLightScheme,
        typography = AppTypography,
        content = content
    )
}
