package com.maletych.expensetracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Emerald80,
    onPrimary = EmeraldContainerDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldContainerLight,
    secondary = Mint80,
    tertiary = Gold80,
    error = ExpenseRed,
    background = SurfaceDark,
    surface = SurfaceDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerDark
)

private val LightColorScheme = lightColorScheme(
    primary = Emerald40,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldContainerDark,
    secondary = Mint40,
    tertiary = Gold40,
    error = ExpenseRed,
    background = SurfaceLight,
    surface = SurfaceLight
)

/**
 * Тема застосунку. За замовчуванням — темна (фінансові застосунки часто
 * використовують темну тему для зменшення навантаження на очі).
 */
@Composable
fun ExpenseTrackerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
