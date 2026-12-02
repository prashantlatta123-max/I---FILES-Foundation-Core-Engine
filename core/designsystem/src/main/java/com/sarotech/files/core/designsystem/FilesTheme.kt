package com.sarotech.files.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Pearl = Color(0xFFF5F4F2)
private val Burgundy = Color(0xFF8F2348)
private val Ink = Color(0xFF242126)

@Composable
fun FilesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Burgundy,
            onPrimary = Color.White,
            background = Pearl,
            surface = Pearl,
            onSurface = Ink,
            secondary = Color(0xFFD78AA5)
        ),
        content = content
    )
}
