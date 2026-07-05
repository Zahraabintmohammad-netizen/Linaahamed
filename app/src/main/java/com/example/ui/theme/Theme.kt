package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Secure Dark Scheme
private val DarkColorScheme = darkColorScheme(
    primary = YemeniTealSecure,
    secondary = YemeniSandGold,
    tertiary = YemeniRedPrimary,
    background = YemeniSurfaceDark,
    surface = YemeniCharcoal,
    onPrimary = Color.White,
    onSecondary = YemeniSurfaceDark,
    onTertiary = Color.White,
    onBackground = YemeniOnSurfaceDark,
    onSurface = YemeniOnSurfaceDark
)

// Premium Light Scheme
private val LightColorScheme = lightColorScheme(
    primary = YemeniTealSecure,
    secondary = YemeniSandGold,
    tertiary = YemeniRedPrimary,
    background = YemeniOffWhite,
    surface = YemeniSurfaceLight,
    onPrimary = Color.White,
    onSecondary = YemeniTextPrimaryLight,
    onTertiary = Color.White,
    onBackground = YemeniTextPrimaryLight,
    onSurface = YemeniTextPrimaryLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We force dynamicColor to false to maintain our gorgeous official Yemeni theme!
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
