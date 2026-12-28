package com.zaitxcode.hyperfacepass.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightPrimary = Color(0xFF6200EE)
private val LightPrimaryVariant = Color(0xFF3700B3)
private val LightOnPrimary = Color(0xFFFFFFFF)
private val LightSecondary = Color(0xFF03DAC5)
private val LightOnSecondary = Color(0xFF000000)
private val LightBackground = Color(0xFFFFFFFF)
private val LightOnBackground = Color(0xFF000000)
private val LightSurface = Color(0xFFFFFFFF)
private val LightOnSurface = Color(0xFF000000)

private val DarkPrimary = Color(0xFFBB86FC)
private val DarkPrimaryVariant = Color(0xFF3700B3)
private val DarkOnPrimary = Color(0xFF000000)
private val DarkSecondary = Color(0xFF03DAC5)
private val DarkOnSecondary = Color(0xFF000000)
private val DarkBackground = Color(0xFF121212)
private val DarkOnBackground = Color(0xFFFFFFFF)
private val DarkSurface = Color(0xFF1C1C1C)
private val DarkOnSurface = Color(0xFFFFFFFF)

@Composable
fun FacePassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = DarkPrimary,
            onPrimary = DarkOnPrimary,
            primaryContainer = DarkPrimary.copy(alpha = 0.1f),
            onPrimaryContainer = DarkOnPrimary,
            secondary = DarkSecondary,
            onSecondary = DarkOnSecondary,
            background = DarkBackground,
            onBackground = DarkOnBackground,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurface.copy(alpha = 0.5f),
            onSurfaceVariant = DarkOnSurface.copy(alpha = 0.7f)
        )
    } else {
        lightColorScheme(
            primary = LightPrimary,
            onPrimary = LightOnPrimary,
            primaryContainer = LightPrimary.copy(alpha = 0.1f),
            onPrimaryContainer = LightOnPrimary,
            secondary = LightSecondary,
            onSecondary = LightOnSecondary,
            background = LightBackground,
            onBackground = LightOnBackground,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurface.copy(alpha = 0.5f),
            onSurfaceVariant = LightOnSurface.copy(alpha = 0.7f)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}