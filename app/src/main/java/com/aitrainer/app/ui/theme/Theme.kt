package com.aitrainer.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TrainerColors = lightColorScheme(
    primary = Color(0xFFFF6D4A),
    onPrimary = Color.White
)

@Composable
fun AiTrainerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TrainerColors,
        content = content
    )
}
