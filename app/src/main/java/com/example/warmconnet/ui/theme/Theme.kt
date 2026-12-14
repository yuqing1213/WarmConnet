package com.example.warmconnet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class CustomColors(
    val appBackground: Color,
    val cardBackground: Color,
    val primaryButton: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val highlightText: Color
)

val LocalCustomColors = staticCompositionLocalOf {
    CustomColors(
        appBackground = DarkBackground,
        cardBackground = DarkCard,
        primaryButton = DarkPrimaryButton,
        textPrimary = DarkText,
        textSecondary = DarkTextSecondary,
        highlightText = DarkHighlight
    )
}

val LocalFontSizeScale = staticCompositionLocalOf { 1.0f }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryButton,
    background = DarkBackground,
    surface = DarkCard,
    onBackground = DarkText,
    onSurface = DarkText
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryButton,
    background = LightBackground,
    surface = LightCard,
    onBackground = LightText,
    onSurface = LightText
)

@Composable
fun WarmConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontSizeScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val customColors = if (darkTheme) {
        CustomColors(
            appBackground = DarkBackground,
            cardBackground = DarkCard,
            primaryButton = DarkPrimaryButton,
            textPrimary = DarkText,
            textSecondary = DarkTextSecondary,
            highlightText = DarkHighlight
        )
    } else {
        CustomColors(
            appBackground = LightBackground,
            cardBackground = LightCard,
            primaryButton = LightPrimaryButton,
            textPrimary = LightText,
            textSecondary = LightTextSecondary,
            highlightText = LightHighlight
        )
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalCustomColors provides customColors,
        LocalFontSizeScale provides fontSizeScale
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}