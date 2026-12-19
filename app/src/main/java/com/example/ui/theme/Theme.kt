package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ModernCartoonColorScheme = lightColorScheme(
    primary = VintageCrimson,
    onPrimary = ParchmentCream,
    primaryContainer = MustardGold,
    onPrimaryContainer = InkEspresso,
    secondary = RetroTeal,
    onSecondary = ParchmentCream,
    secondaryContainer = SageMint,
    onSecondaryContainer = InkEspresso,
    tertiary = ParryPink,
    onTertiary = ParchmentCream,
    background = ParchmentCream,
    onBackground = InkEspresso,
    surface = ParchmentWarm,
    onSurface = InkEspresso,
    surfaceVariant = ParchmentDark,
    onSurfaceVariant = InkSoft,
    outline = InkEspresso
)

@Composable
fun TocinoPinguinoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ModernCartoonColorScheme,
        typography = Typography,
        content = content
    )
}
