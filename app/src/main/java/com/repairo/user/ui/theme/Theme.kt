package com.repairo.user.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = RepairPrimary,
    onPrimary = RepairOnPrimary,
    secondary = RepairSecondary,
    background = RepairBackground,
    surface = RepairSurface,
    error = RepairError,
    onBackground = RepairOnBackground,
    onSurface = RepairOnSurface,
)

@Composable
fun RepairTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = RepairTypography,
        content = content
    )
}
