package com.example.androidapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AppColorScheme = lightColorScheme(
    primary              = Blue600,
    onPrimary            = White,
    primaryContainer     = Blue100,
    onPrimaryContainer   = Blue700,
    secondary            = Emerald600,
    onSecondary          = White,
    secondaryContainer   = Emerald50,
    onSecondaryContainer = Emerald800,
    tertiary             = Amber500,
    onTertiary           = White,
    tertiaryContainer    = Amber50,
    onTertiaryContainer  = Amber800,
    background           = Slate50,
    onBackground         = Slate900,
    surface              = White,
    onSurface            = Slate900,
    surfaceVariant       = Blue50,
    onSurfaceVariant     = Slate500,
    error                = Red500,
    onError              = White,
    errorContainer       = Red50,
    onErrorContainer     = Red800,
    outline              = Blue600,
    outlineVariant       = Slate200,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small      = RoundedCornerShape(8.dp),
    medium     = RoundedCornerShape(12.dp),
    large      = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AndroidAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography  = Typography,
        shapes      = AppShapes,
        content     = content,
    )
}
