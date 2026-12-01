package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = TextbookLavender,
    onPrimary = Color(0xFF1E0E4B),
    primaryContainer = Color(0xFF331B73),
    onPrimaryContainer = Color(0xFFEDE6FA),
    secondary = StreakGold,
    onSecondary = Color(0xFF281800),
    secondaryContainer = Color(0xFF472F00),
    onSecondaryContainer = Color(0xFFFFDEA8),
    tertiary = CorrectEmerald,
    onTertiary = Color(0xFF00291A),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    error = WrongCrimson,
    onError = Color.White,
    outline = Color(0xFF513E82)
)

private val LightColorScheme = lightColorScheme(
    primary = TextbookIndigo,
    onPrimary = Color.White,
    primaryContainer = TextbookLavenderSoft,
    onPrimaryContainer = TextbookIndigo,
    secondary = TextbookCrimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE8E8),
    onSecondaryContainer = TextbookCrimson,
    tertiary = CorrectEmerald,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    error = WrongCrimson,
    onError = Color.White,
    outline = Color(0xFFCBBEE5)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TrietQuizTheme(
    themeMode: Int = 1, // 0 = System, 1 = Light (default), 2 = Dark
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
