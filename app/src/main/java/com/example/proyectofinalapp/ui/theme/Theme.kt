package com.example.proyectofinalapp.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

val VerdeMexico = Color(0xFF006341)
val RojoMexico = Color(0xFFCE1126)
val Dorado = Color(0xFFFFD700)
val Blanco = Color(0xFFFFFFFF)
val Negro = Color(0xFF1A1A1A)
val GrisClaro = Color(0xFFF5F5F5)
val GrisOscuro = Color(0xFF333333)

val TopBarGradient = Brush.horizontalGradient(
    colors = listOf(VerdeMexico, Dorado, RojoMexico)
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeMexico,
    onPrimary = Blanco,
    secondary = RojoMexico,
    onSecondary = Blanco,
    error = Color(0xFFD93025),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1A1A1A),
    surface = Blanco,
    onSurface = Negro,
    primaryContainer = Color(0xFFE6F0EA),
    onPrimaryContainer = VerdeMexico,
    secondaryContainer = Color(0xFFFFE5E5),
    onSecondaryContainer = RojoMexico,
    surfaceVariant = Color(0xFFF0F0F0),
    tertiary = Dorado,
    onTertiary = Negro
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4CAF50),
    onPrimary = Blanco,
    secondary = Color(0xFFEF5350),
    onSecondary = Blanco,
    error = Color(0xFFF28B82),
    onError = Blanco,
    background = Color(0xFF1A1A1A),
    onBackground = Color(0xFFE8EAED),
    surface = Color(0xFF2C2C2C),
    onSurface = Color(0xFFE8EAED),
    primaryContainer = Color(0xFF1E3A2A),
    onPrimaryContainer = Color(0xFFA5D6A7),
    secondaryContainer = Color(0xFF4A1A1A),
    onSecondaryContainer = Color(0xFFFFCDD2),
    surfaceVariant = Color(0xFF3C4043),
    tertiary = Color(0xFFFFD740),
    onTertiary = Negro
)

val AppTypography = Typography(
    displayLarge = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold),
    displayMedium = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold),
    displaySmall = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    headlineLarge = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun ProyectoFinalAPPTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}