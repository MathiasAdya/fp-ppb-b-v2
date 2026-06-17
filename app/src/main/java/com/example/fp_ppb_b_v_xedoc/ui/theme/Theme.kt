package com.example.fp_ppb_b_v_xedoc.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary              = GymPrimary,
    onPrimary            = GymOnPrimary,
    primaryContainer     = GymPrimaryContainer,
    onPrimaryContainer   = GymOnPrimaryContainer,
    secondary            = GymSecondary,
    onSecondary          = GymOnSecondary,
    secondaryContainer   = GymSecondaryContainer,
    onSecondaryContainer = GymOnSecondaryContainer,
    background           = GymBackground,
    surface              = GymSurfaceScheme,
    error                = GymError,
    onError              = GymOnError,
)

private val DarkColorScheme = darkColorScheme(
    primary              = GymDarkPrimary,
    onPrimary            = GymDarkOnPrimary,
    primaryContainer     = GymDarkPrimaryContainer,
    onPrimaryContainer   = GymDarkOnPrimaryContainer,
    background           = GymDarkBackground,
    surface              = GymDarkSurface,
)

@Composable
fun Fp_ppb_b_v_xedocTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
