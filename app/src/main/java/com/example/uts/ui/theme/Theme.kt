package com.example.uts.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val PrimaryBlue = Color(0xFF138AEC)
    val LightBlue   = Color(0xFFE3F2FD)
    val Background  = Color(0xFFF5F5F5)
    val CardWhite   = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF212121)
    val TextSecondary = Color(0xFF757575)
}

@Composable
fun BirthdayReminderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AppColors.PrimaryBlue,
            onPrimary = Color.White,
            primaryContainer = AppColors.LightBlue,
            secondary = AppColors.PrimaryBlue,
            background = AppColors.Background,
            surface = AppColors.CardWhite,
            onSurface = AppColors.TextPrimary
        ),
        content = content
    )
}
