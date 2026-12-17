package com.morsecode.translator.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val WarmEditorialColorScheme = lightColorScheme(
    primary = MutedTerracotta,
    onPrimary = InputCream,
    primaryContainer = WarmSand,
    onPrimaryContainer = DeepEspresso,
    secondary = TerracottaDark,
    onSecondary = InputCream,
    background = WarmIvory,
    onBackground = DeepEspresso,
    surface = CardCream,
    onSurface = DeepEspresso,
    surfaceVariant = InputCream,
    onSurfaceVariant = MutedEspresso,
    outline = WarmBorder,
    error = TerracottaDark,
    onError = InputCream,
    errorContainer = ErrorSurface,
    onErrorContainer = DeepEspresso
)

@Composable
fun MorseCodeTranslatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmEditorialColorScheme,
        typography = EditorialTypography,
        content = content
    )
}
