package com.example.fitness.ui.theme

import android.app.Activity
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
    primary = White,         // White text/icons on dark
    onPrimary = Black,       // Black content on white buttons
    secondary = MediumGray,  // Mid-gray for accents
    onSecondary = Black,     // Black text/icons on gray
    background = Black,      // Black background
    onBackground = White,    // White text on black background
    surface = DarkGray,      // Dark gray surfaces (cards, bars)
    onSurface = White        // White text/icons on dark surface
)

private val LightColorScheme = lightColorScheme(
    primary = Black,         // Black text/icons
    onPrimary = White,       // White text/icons on black
    secondary = Gray,        // Gray accents
    onSecondary = White,     // White text/icons on gray
    background = White,      // White background
    onBackground = Black,    // Black text on white background
    surface = LightGray,     // Light gray surfaces
    onSurface = Black        // Black text/icons on light surface
)

@Composable
fun FitnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Dynamic color is available on Android 12+
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
