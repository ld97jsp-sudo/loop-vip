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

private val CustomColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = TextWhite,
    secondary = Secondary,
    onSecondary = TextWhite,
    background = BgBase,
    onBackground = TextMain,
    surface = BgSurface,
    onSurface = TextMain,
    surfaceVariant = CardAdminBg,
    onSurfaceVariant = TextGrayLight,
    error = Danger,
    onError = TextWhite,
    primaryContainer = PrimaryDark,
    onPrimaryContainer = PrimaryLight,
    secondaryContainer = CardAdminBgAlt,
    onSecondaryContainer = TextGrayWarm
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force cinematic dark
    dynamicColor: Boolean = false, // Force custom theme colors
    content: @Composable () -> Unit,
) {
    val colorScheme = CustomColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
