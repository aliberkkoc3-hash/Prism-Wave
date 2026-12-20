package me.prismWave.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val PrismPurple = Color(0xFF9D4EDD)
val PrismBlue = Color(0xFF3A86FF)
val PrismGradient = Brush.horizontalGradient(listOf(PrismPurple, PrismBlue))

val PrismDarkColors = darkColorScheme(
    primary = PrismPurple,
    secondary = PrismBlue,
    background = Color(0xFF0D0D12),
    surface = Color(0xFF171721),
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)
