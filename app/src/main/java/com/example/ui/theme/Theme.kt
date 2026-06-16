package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PizzaTomato,
    secondary = PizzaCheddar,
    tertiary = AccentGreen,
    background = BaseDark,
    surface = SurfaceDark,
    onPrimary = TextWarmWhite,
    onSecondary = BaseDark,
    onTertiary = TextWarmWhite,
    onBackground = TextWarmWhite,
    onSurface = TextWarmWhite,
    outline = BorderSlate
)

private val LightColorScheme = lightColorScheme(
    primary = PizzaTomatoLight,
    secondary = PizzaCheddarLight,
    tertiary = AccentGreen,
    background = BaseLight,
    surface = SurfaceLight,
    onPrimary = TextWarmWhite,
    onSecondary = TextDark,
    onTertiary = TextWarmWhite,
    onBackground = TextDark,
    onSurface = TextDark,
    outline = TextMutedLight.copy(alpha = 0.3f)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark theme for cozy Pizzeria Crave aesthetic
    dynamicColor: Boolean = false, // Disable dynamic colors to stick with our premium custom styling
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
