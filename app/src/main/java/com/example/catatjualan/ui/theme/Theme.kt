package com.example.catatjualan.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palet gaya "My Wisdom": hijau tenang, kartu putih, tombol utama hitam.
val GreenDark = Color(0xFF14412A)
val GreenPrimary = Color(0xFF2A7F4F)
val GreenSoft = Color(0xFFE2F1E8)
val GreenMuted = Color(0xFFBBDAC7)
val Ink = Color(0xFF111418)
val ScreenBg = Color(0xFFF3F5F7)
val CardBorder = Color(0xFFE5E8EC)
val ButtonBorder = Color(0xFFD3D8DE)
val TextSecondary = Color(0xFF6B7280)
val Danger = Color(0xFFE0243A)
val DangerSoft = Color(0xFFFDECEE)
val Neutral = Color(0xFF9AA3AD)

@Composable
fun CatatJualanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = GreenPrimary,
            onPrimary = Color.White,
            primaryContainer = GreenSoft,
            onPrimaryContainer = GreenDark,
            secondary = GreenPrimary,
            onSecondary = Color.White,
            secondaryContainer = GreenSoft,
            onSecondaryContainer = GreenDark,
            background = ScreenBg,
            onBackground = Ink,
            surface = Color.White,
            onSurface = Ink,
            surfaceVariant = ScreenBg,
            onSurfaceVariant = TextSecondary,
            surfaceTint = Color.White,
            outline = ButtonBorder,
            outlineVariant = CardBorder,
            error = Danger,
            onError = Color.White,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = ScreenBg,
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color.White,
            surfaceContainerHighest = Color(0xFFE9ECEF)
        ),
        content = content
    )
}
