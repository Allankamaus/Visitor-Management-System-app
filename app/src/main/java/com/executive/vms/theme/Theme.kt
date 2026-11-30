package com.executive.vms.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryButtonBg,
    onPrimary = Color.White,
    background = SurfaceBackground,
    surface = CardBackground,
    onBackground = PrimaryText,
    onSurface = PrimaryText
)

@Composable
fun ExecutiveVmsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
