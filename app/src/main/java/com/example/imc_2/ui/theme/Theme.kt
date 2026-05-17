package com.example.imc_2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = VitaColors.Primary,
    onPrimary = VitaColors.TextInverse,
    secondary = VitaColors.Secondary,
    onSecondary = VitaColors.TextInverse,
    tertiary = VitaColors.Info,
    background = VitaColors.Background,
    onBackground = VitaColors.TextPrimary,
    surface = VitaColors.Surface,
    onSurface = VitaColors.TextPrimary,
    error = VitaColors.Error,
    onError = VitaColors.TextInverse,
    outline = VitaColors.Border,
)

@Composable
fun IMC_2Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
